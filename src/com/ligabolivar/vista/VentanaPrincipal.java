package com.ligabolivar.vista;

import com.ligabolivar.modelo.Actuacion;
import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.FaseGrupos;
import com.ligabolivar.modelo.Grupo;
import com.ligabolivar.modelo.Jugador;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.Posicion;
import com.ligabolivar.modelo.Torneo;
import com.ligabolivar.persistencia.GeneradorPdf;
import com.ligabolivar.persistencia.GestorArchivos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Ventana principal de la aplicación Swing de la Liga de Fútbol de Bolívar.
 */
public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String RUTA_DEFECTO = "data/torneo.dat";

    private Torneo torneo;
    private transient GestorArchivos gestorArchivos;
    private transient GeneradorPdf generadorPdf;

    private final JLabel lblEstado = new JLabel();
    private final PanelEquiposJugadores panelEquipos;
    private final PanelFaseGrupos panelGrupos;
    private final PanelPartidos panelPartidos;
    private final PanelEliminatoria panelEliminatoria;
    private final PanelConsultas panelConsultas;

    public VentanaPrincipal() {
        super("Liga de Fútbol de Bolívar - Administración de Torneos");
        this.gestorArchivos = new GestorArchivos(RUTA_DEFECTO);
        this.generadorPdf = new GeneradorPdf();
        this.torneo = cargarInicialONuevo();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarAplicacion();
            }
        });
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(crearMenuBar());
        add(crearEncabezado(), BorderLayout.NORTH);

        panelEquipos = new PanelEquiposJugadores(this);
        panelGrupos = new PanelFaseGrupos(this);
        panelPartidos = new PanelPartidos(this);
        panelEliminatoria = new PanelEliminatoria(this);
        panelConsultas = new PanelConsultas(this);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Equipos y Jugadores", panelEquipos);
        pestanas.addTab("Fase de Grupos", panelGrupos);
        pestanas.addTab("Partidos y Actuaciones", panelPartidos);
        pestanas.addTab("Fase Eliminatoria", panelEliminatoria);
        pestanas.addTab("Consultas y Estadísticas", panelConsultas);
        add(pestanas, BorderLayout.CENTER);

        actualizarVistas();
    }

    private Torneo cargarInicialONuevo() {
        if (gestorArchivos.existeArchivo()) {
            try {
                return gestorArchivos.cargarTorneo();
            } catch (Exception ex) {
                VistaUtils.mostrarError(this, "No se pudo abrir el archivo previo (" + ex.getMessage()
                        + "). Se iniciará un torneo nuevo.");
            }
        }
        return new Torneo("Torneo Liga de Bolívar");
    }

    private JMenuBar crearMenuBar() {
        JMenuBar barra = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");

        JMenuItem itemNuevo = new JMenuItem("Nuevo Torneo");
        itemNuevo.addActionListener(e -> nuevoTorneo());

        JMenuItem itemGuardar = new JMenuItem("Guardar");
        itemGuardar.addActionListener(e -> guardarTorneo());

        JMenuItem itemGuardarComo = new JMenuItem("Guardar Como...");
        itemGuardarComo.addActionListener(e -> guardarTorneoComo());

        JMenuItem itemCargar = new JMenuItem("Cargar Archivo...");
        itemCargar.addActionListener(e -> cargarTorneoDesdeDialogo());

        JMenuItem itemDemo = new JMenuItem("Cargar Torneo de Demostración (32 equipos)");
        itemDemo.addActionListener(e -> cargarDemo32Equipos());

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> cerrarAplicacion());

        menuArchivo.add(itemNuevo);
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);
        menuArchivo.add(itemCargar);
        menuArchivo.addSeparator();
        menuArchivo.add(itemDemo);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);
        barra.add(menuArchivo);
        return barra;
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 58, 95));
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        lblEstado.setForeground(Color.WHITE);
        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.BOLD, 14f));
        header.add(lblEstado, BorderLayout.WEST);
        return header;
    }

    public void iniciar() {
        setVisible(true);
    }

    /**
     * Sincroniza la barra de estado y todas las pestañas con el estado actual del torneo.
     */
    public void actualizarVistas() {
        String campeon = torneo.getCampeon() != null ? " | Campeón: " + torneo.getCampeon().getNombre() : "";
        lblEstado.setText(torneo.getNombre()
                + " | Equipos: " + torneo.getEquiposRegistrados().size()
                + " | Fases: " + torneo.getFases().size()
                + campeon);

        panelEquipos.refrescar();
        panelGrupos.refrescar();
        panelPartidos.refrescar();
        panelEliminatoria.refrescar();
        panelConsultas.refrescar();
    }

    private void nuevoTorneo() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del nuevo torneo:", "Torneo Liga de Bolívar");
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        this.torneo = new Torneo(nombre.trim());
        actualizarVistas();
    }

    private void guardarTorneo() {
        try {
            gestorArchivos.guardarTorneo(torneo);
            VistaUtils.mostrarInfo(this, "Torneo guardado en " + gestorArchivos.getRutaArchivo());
        } catch (Exception ex) {
            VistaUtils.mostrarError(this, "Error al guardar: " + ex.getMessage());
        }
    }

    private void guardarTorneoComo() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            gestorArchivos.setRutaArchivo(f.getAbsolutePath());
            guardarTorneo();
        }
    }

    private void cargarTorneoDesdeDialogo() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            gestorArchivos.setRutaArchivo(f.getAbsolutePath());
            try {
                this.torneo = gestorArchivos.cargarTorneo();
                actualizarVistas();
                VistaUtils.mostrarInfo(this, "Torneo cargado correctamente.");
            } catch (Exception ex) {
                VistaUtils.mostrarError(this, "Error al cargar archivo: " + ex.getMessage());
            }
        }
    }

    private void cargarDemo32Equipos() {
        String[] municipios = {
                "Cartagena FC", "Turbaco", "Arjona", "Magangué",
                "El Carmen", "Mompox", "Turbana", "Villanueva",
                "María La Baja", "San Juan", "Clemencia", "Santa Rosa",
                "Mahates", "San Jacinto", "Zambrano", "Pinillos",
                "Achí", "Simití", "Santa Catalina", "Calamar",
                "Córdoba", "Cicuco", "Talaigua", "San Estanislao",
                "Soplaviento", "Regidor", "Río Viejo", "Morales",
                "Arenal", "Cantagallo", "San Pablo", "Montecristo"
        };
        String[] letras = {"A", "B", "C", "D", "E", "F", "G", "H"};

        Torneo demo = new Torneo("Copa Bolívar Demostración");
        FaseGrupos fg = new FaseGrupos("Fase de Grupos");
        int cedula = 100100;

        for (int gIdx = 0; gIdx < 8; gIdx++) {
            Grupo grupo = new Grupo(letras[gIdx]);
            for (int eqIdx = 0; eqIdx < 4; eqIdx++) {
                String nombreEq = municipios[gIdx * 4 + eqIdx];
                Equipo eq = new Equipo(nombreEq);
                eq.agregarJugador(new Jugador("Delantero " + nombreEq, String.valueOf(cedula++),
                        LocalDate.of(2001, 4, 12), Posicion.DELANTERO, 9));
                eq.agregarJugador(new Jugador("Volante " + nombreEq, String.valueOf(cedula++),
                        LocalDate.of(2002, 7, 20), Posicion.MEDIOCAMPISTA, 10));
                eq.agregarJugador(new Jugador("Portero " + nombreEq, String.valueOf(cedula++),
                        LocalDate.of(1999, 11, 3), Posicion.PORTERO, 1));
                demo.registrarEquipo(eq);
                grupo.agregarEquipo(eq);
            }
            fg.agregarGrupo(grupo);
        }

        demo.agregarFase(fg);
        fg.generarFixture();

        // Se juegan 47 de 48 partidos para dejar uno listo para editar o cerrar fase desde la UI
        int idx = 0;
        for (Partido p : fg.getPartidos()) {
            if (idx == fg.getPartidos().size() - 1) {
                break;
            }
            int gl = (idx % 3) + 1;
            int gv = idx % 2;
            fg.registrarResultado(p, gl, gv);
            p.agregarActuacion(new Actuacion(p.getEquipoLocal().getJugadores().get(0), gl, 1, idx % 2, 0));
            if (gv > 0) {
                p.agregarActuacion(new Actuacion(p.getEquipoVisitante().getJugadores().get(1), gv, 0, 1, 0));
            }
            idx++;
        }

        this.torneo = demo;
        actualizarVistas();
        VistaUtils.mostrarInfo(this, "Cargados 32 equipos en 8 grupos (47 de 48 partidos jugados).");
    }

    private void cerrarAplicacion() {
        try {
            gestorArchivos.guardarTorneo(torneo);
        } catch (Exception ex) {
            int op = JOptionPane.showConfirmDialog(this,
                    "No se pudo guardar automáticamente (" + ex.getMessage() + "). ¿Salir sin guardar?",
                    "Confirmar salida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (op != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }

    public Torneo getTorneo() {
        return torneo;
    }

    public GestorArchivos getGestorArchivos() {
        return gestorArchivos;
    }

    public GeneradorPdf getGeneradorPdf() {
        return generadorPdf;
    }
}
