package com.ligabolivar.vista;

import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.FaseGrupos;
import com.ligabolivar.modelo.Grupo;
import com.ligabolivar.modelo.RegistroPosicion;
import com.ligabolivar.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Administración de los 8 grupos iniciales, sorteo, fixture y tablas de posiciones.
 */
public final class PanelFaseGrupos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] LETRAS_GRUPOS = {"A", "B", "C", "D", "E", "F", "G", "H"};

    private final VentanaPrincipal ventana;
    private final JComboBox<String> cmbLetraGrupo = new JComboBox<String>(LETRAS_GRUPOS);
    private final JComboBox<Equipo> cmbEquipoDisponible = new JComboBox<Equipo>();
    private final JComboBox<Grupo> cmbGrupoTabla = new JComboBox<Grupo>();

    private final DefaultTableModel modeloResumenGrupos;
    private final JTable tablaResumenGrupos;
    private final DefaultTableModel modeloPosiciones;
    private final JTable tablaPosiciones;

    public PanelFaseGrupos(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloResumenGrupos = VistaUtils.crearModeloSoloLectura(new String[]{"Grupo", "Equipos", "Detalle"});
        tablaResumenGrupos = VistaUtils.crearTabla(modeloResumenGrupos);

        modeloPosiciones = VistaUtils.crearModeloSoloLectura(
                new String[]{"Pos", "Equipo", "PJ", "PG", "PE", "PP", "GF", "GC", "DG", "Pts"});
        tablaPosiciones = VistaUtils.crearTabla(modeloPosiciones);

        add(crearBarraControles(), BorderLayout.NORTH);

        JPanel panelIzq = new JPanel(new BorderLayout(6, 6));
        panelIzq.setBorder(BorderFactory.createTitledBorder("Distribución de los 8 Grupos"));
        panelIzq.add(new JScrollPane(tablaResumenGrupos), BorderLayout.CENTER);

        JPanel panelDer = new JPanel(new BorderLayout(6, 6));
        panelDer.setBorder(BorderFactory.createTitledBorder("Tabla de Posiciones por Grupo"));
        JPanel selectorGrupo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        selectorGrupo.add(new JLabel("Ver grupo:"));
        selectorGrupo.add(cmbGrupoTabla);
        JButton btnExportarPdf = new JButton("Exportar Tabla PDF...");
        btnExportarPdf.addActionListener(e -> exportarTablaGrupoPdf());
        selectorGrupo.add(btnExportarPdf);
        cmbGrupoTabla.addActionListener(e -> actualizarTablaPosiciones());
        panelDer.add(selectorGrupo, BorderLayout.NORTH);
        panelDer.add(new JScrollPane(tablaPosiciones), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzq, panelDer);
        split.setResizeWeight(0.42);
        add(split, BorderLayout.CENTER);

        tablaResumenGrupos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaResumenGrupos.getSelectedRow();
                if (fila >= 0 && fila < cmbGrupoTabla.getItemCount()) {
                    cmbGrupoTabla.setSelectedIndex(fila);
                }
            }
        });
    }

    private JPanel crearBarraControles() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barra.setBorder(BorderFactory.createTitledBorder("Configuración de Fase de Grupos"));

        JButton btnAsignar = new JButton("Asignar Equipo al Grupo");
        btnAsignar.addActionListener(e -> asignarEquipoManual());

        JButton btnDistribuir = new JButton("Distribuir Equipos en 8 Grupos");
        btnDistribuir.addActionListener(e -> distribuirAutomaticamente());

        JButton btnFixture = new JButton("Generar Fixture");
        btnFixture.addActionListener(e -> generarFixture());

        JButton btnClasificar = new JButton("Cerrar Fase y Generar Octavos (16)");
        btnClasificar.addActionListener(e -> cerrarFaseGrupos());

        barra.add(new JLabel("Grupo:"));
        barra.add(cmbLetraGrupo);
        barra.add(new JLabel("Equipo:"));
        barra.add(cmbEquipoDisponible);
        barra.add(btnAsignar);
        barra.add(btnDistribuir);
        barra.add(btnFixture);
        barra.add(btnClasificar);
        return barra;
    }

    private FaseGrupos obtenerOCrearFaseGrupos() {
        Torneo torneo = ventana.getTorneo();
        FaseGrupos fg = torneo.getFaseGrupos();
        if (fg == null) {
            fg = new FaseGrupos("Fase de Grupos");
            for (String letra : LETRAS_GRUPOS) {
                fg.agregarGrupo(new Grupo(letra));
            }
            torneo.agregarFase(fg);
        }
        return fg;
    }

    private void asignarEquipoManual() {
        Equipo eq = (Equipo) cmbEquipoDisponible.getSelectedItem();
        if (eq == null) {
            VistaUtils.mostrarError(this, "No hay equipos disponibles sin grupo.");
            return;
        }
        try {
            FaseGrupos fg = obtenerOCrearFaseGrupos();
            if (!fg.getPartidos().isEmpty()) {
                throw new IllegalStateException("No se pueden mover equipos después de generar el fixture.");
            }
            String letra = (String) cmbLetraGrupo.getSelectedItem();
            for (Grupo g : fg.getGrupos()) {
                if (g.getNombre().equalsIgnoreCase(letra)) {
                    g.agregarEquipo(eq);
                    break;
                }
            }
            ventana.actualizarVistas();
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void distribuirAutomaticamente() {
        Torneo torneo = ventana.getTorneo();
        try {
            FaseGrupos existente = torneo.getFaseGrupos();
            if (existente != null && !existente.getPartidos().isEmpty()) {
                throw new IllegalStateException("El fixture ya fue generado; no se puede redistribuir.");
            }
            List<Equipo> todos = new ArrayList<Equipo>(torneo.getEquiposRegistrados());
            if (todos.size() < 16) {
                throw new IllegalStateException("Se necesitan al menos 16 equipos (2 por grupo) para distribuir en 8 grupos.");
            }
            Collections.shuffle(todos);
            FaseGrupos fg = obtenerOCrearFaseGrupos();
            List<Grupo> grupos = fg.getGrupos();
            int idx = 0;
            for (Equipo eq : todos) {
                if (!yaTieneGrupo(fg, eq)) {
                    grupos.get(idx % grupos.size()).agregarEquipo(eq);
                    idx++;
                }
            }
            ventana.actualizarVistas();
            VistaUtils.mostrarInfo(this, "Equipos distribuidos en los 8 grupos.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private boolean yaTieneGrupo(FaseGrupos fg, Equipo eq) {
        for (Grupo g : fg.getGrupos()) {
            if (g.getEquipos().contains(eq)) {
                return true;
            }
        }
        return false;
    }

    private void generarFixture() {
        try {
            FaseGrupos fg = obtenerOCrearFaseGrupos();
            fg.generarFixture();
            ventana.actualizarVistas();
            VistaUtils.mostrarInfo(this, "Fixture generado: " + fg.getPartidos().size() + " partidos en total.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void cerrarFaseGrupos() {
        try {
            Torneo torneo = ventana.getTorneo();
            if (torneo.getFaseGrupos() == null) {
                throw new IllegalStateException("Primero configure la fase de grupos y juegue sus partidos.");
            }
            torneo.avanzarSiguienteRondaEliminatoria();
            ventana.actualizarVistas();
            VistaUtils.mostrarInfo(this, "Fase de grupos cerrada. Se generaron las llaves de Octavos de Final.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void exportarTablaGrupoPdf() {
        Grupo g = (Grupo) cmbGrupoTabla.getSelectedItem();
        if (g == null) {
            VistaUtils.mostrarError(this, "Seleccione un grupo para exportar.");
            return;
        }
        String ruta = VistaUtils.elegirRutaPdf(this, "tabla_grupo_" + g.getNombre() + ".pdf");
        if (ruta == null) {
            return;
        }
        try {
            ventana.getGeneradorPdf().exportarTablaGrupo(ventana.getTorneo(), g, ruta);
            VistaUtils.mostrarInfo(this, "Reporte PDF generado en:\n" + ruta);
        } catch (Exception ex) {
            VistaUtils.mostrarError(this, "No se pudo generar el PDF: " + ex.getMessage());
        }
    }

    public void refrescar() {
        Torneo torneo = ventana.getTorneo();
        FaseGrupos fg = torneo.getFaseGrupos();

        cmbEquipoDisponible.removeAllItems();
        for (Equipo eq : torneo.getEquiposRegistrados()) {
            if (fg == null || !yaTieneGrupo(fg, eq)) {
                cmbEquipoDisponible.addItem(eq);
            }
        }

        Object seleccionado = cmbGrupoTabla.getSelectedItem();
        cmbGrupoTabla.removeAllItems();
        modeloResumenGrupos.setRowCount(0);

        if (fg != null) {
            for (Grupo g : fg.getGrupos()) {
                cmbGrupoTabla.addItem(g);
                StringBuilder nombres = new StringBuilder();
                for (Equipo e : g.getEquipos()) {
                    if (nombres.length() > 0) {
                        nombres.append(", ");
                    }
                    nombres.append(e.getNombre());
                }
                modeloResumenGrupos.addRow(new Object[]{
                        g.toString(),
                        g.getEquipos().size(),
                        nombres.toString()
                });
            }
            if (seleccionado != null) {
                cmbGrupoTabla.setSelectedItem(seleccionado);
            }
        }
        actualizarTablaPosiciones();
    }

    private void actualizarTablaPosiciones() {
        modeloPosiciones.setRowCount(0);
        Grupo g = (Grupo) cmbGrupoTabla.getSelectedItem();
        if (g == null) {
            return;
        }
        List<RegistroPosicion> tabla = g.ordenarTabla();
        int pos = 1;
        for (RegistroPosicion r : tabla) {
            modeloPosiciones.addRow(new Object[]{
                    pos++,
                    r.getEquipo().getNombre(),
                    r.getPartidosJugados(),
                    r.getVictorias(),
                    r.getEmpates(),
                    r.getDerrotas(),
                    r.getGolesFavor(),
                    r.getGolesContra(),
                    r.getDiferenciaGol(),
                    r.getPuntos()
            });
        }
    }
}
