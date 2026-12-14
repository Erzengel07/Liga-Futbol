package com.ligabolivar.vista;

import com.ligabolivar.modelo.SimuladorTorneo;
import com.ligabolivar.modelo.Torneo;
import com.ligabolivar.persistencia.GeneradorPdf;
import com.ligabolivar.persistencia.GestorArchivos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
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
    private static final String RUTA_DEFECTO = "data/torneo.lfb";

    private Torneo torneo;
    private transient GestorArchivos gestorArchivos;
    private transient GeneradorPdf generadorPdf;
    private transient SimuladorTorneo simulador;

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
        this.simulador = new SimuladorTorneo();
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

        JMenuItem itemCargar = new JMenuItem("Cargar Archivo (.lfb)...");
        itemCargar.addActionListener(e -> cargarTorneoDesdeDialogo());

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> cerrarAplicacion());

        menuArchivo.add(itemNuevo);
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);
        menuArchivo.add(itemCargar);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        JMenu menuSimulacion = new JMenu("Simulación");
        JMenuItem itemCargarBase = new JMenuItem("Cargar 32 Equipos x 11 Jugadores (sin jugar)");
        itemCargarBase.addActionListener(e -> cargarBase32Equipos());

        JMenuItem itemSimFase = new JMenuItem("Simular Fase Actual");
        itemSimFase.addActionListener(e -> simularFaseActual());

        JMenuItem itemSimTodo = new JMenuItem("Simular Torneo Completo");
        itemSimTodo.addActionListener(e -> simularTorneoCompleto());

        menuSimulacion.add(itemCargarBase);
        menuSimulacion.addSeparator();
        menuSimulacion.add(itemSimFase);
        menuSimulacion.add(itemSimTodo);

        barra.add(menuArchivo);
        barra.add(menuSimulacion);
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
        String ruta = VistaUtils.elegirRutaTorneo(this, true, "torneo_bolivar.lfb");
        if (ruta == null) {
            return;
        }
        gestorArchivos.setRutaArchivo(ruta);
        guardarTorneo();
    }

    private void cargarTorneoDesdeDialogo() {
        String ruta = VistaUtils.elegirRutaTorneo(this, false, "");
        if (ruta == null) {
            return;
        }
        gestorArchivos.setRutaArchivo(ruta);
        try {
            this.torneo = gestorArchivos.cargarTorneo();
            actualizarVistas();
            VistaUtils.mostrarInfo(this, "Torneo cargado correctamente.");
        } catch (Exception ex) {
            VistaUtils.mostrarError(this, "Error al cargar archivo: " + ex.getMessage());
        }
    }

    private boolean confirmarReemplazoSiHayDatos() {
        if (torneo.getEquiposRegistrados().isEmpty() && torneo.getFases().isEmpty()) {
            return true;
        }
        int op = JOptionPane.showConfirmDialog(this,
                "Esto reemplazará el torneo actual en pantalla. ¿Deseas continuar?",
                "Confirmar acción", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return op == JOptionPane.YES_OPTION;
    }

    private void cargarBase32Equipos() {
        if (!confirmarReemplazoSiHayDatos()) {
            return;
        }
        this.torneo = simulador.crearTorneoBase32Equipos("Copa Bolívar");
        actualizarVistas();
        VistaUtils.mostrarInfo(this,
                "Cargados 32 equipos (11 jugadores cada uno) en 8 grupos con 48 partidos pendientes.");
    }

    private void simularFaseActual() {
        try {
            int jugados = simulador.simularFaseActual(torneo);
            actualizarVistas();
            VistaUtils.mostrarInfo(this, "Se simularon " + jugados + " partidos pendientes de la fase actual.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void simularTorneoCompleto() {
        try {
            if (!torneo.getFases().isEmpty() && torneo.getCampeon() != null) {
                if (!confirmarReemplazoSiHayDatos()) {
                    return;
                }
                this.torneo = simulador.simularTorneoCompleto(null);
            } else {
                this.torneo = simulador.simularTorneoCompleto(torneo);
            }
            actualizarVistas();
            VistaUtils.mostrarInfo(this, "Torneo simulado por completo. Campeón: "
                    + torneo.getCampeon().getNombre());
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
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
