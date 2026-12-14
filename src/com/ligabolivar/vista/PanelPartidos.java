package com.ligabolivar.vista;

import com.ligabolivar.modelo.Actuacion;
import com.ligabolivar.modelo.Fase;
import com.ligabolivar.modelo.Jugador;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Registro de marcadores y estadísticas individuales discriminadas por partido.
 */
public final class PanelPartidos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JComboBox<String> cmbFiltroFase = new JComboBox<String>();
    private final JComboBox<String> cmbFiltroEstado = new JComboBox<String>(new String[]{"Todos", "Pendientes", "Jugados"});

    private final DefaultTableModel modeloPartidos;
    private final JTable tablaPartidos;
    private final ArrayList<Partido> partidosVisibles = new ArrayList<Partido>();

    private final JLabel lblPartidoSel = new JLabel("Seleccione un partido");
    private final JTextField txtGolLocal = new JTextField(4);
    private final JTextField txtGolVisitante = new JTextField(4);

    private final JComboBox<Jugador> cmbJugador = new JComboBox<Jugador>();
    private final JTextField txtGolesJug = new JTextField("0", 3);
    private final JTextField txtAsistJug = new JTextField("0", 3);
    private final JTextField txtAmarillasJug = new JTextField("0", 3);
    private final JTextField txtRojasJug = new JTextField("0", 3);

    private final DefaultTableModel modeloActuaciones;
    private final JTable tablaActuaciones;

    public PanelPartidos(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloPartidos = VistaUtils.crearModeloSoloLectura(
                new String[]{"Fase", "Local", "Marcador", "Visitante", "Penaltis", "Estado"});
        tablaPartidos = VistaUtils.crearTabla(modeloPartidos);

        modeloActuaciones = VistaUtils.crearModeloSoloLectura(
                new String[]{"Jugador", "Goles", "Asistencias", "Amarillas", "Rojas"});
        tablaActuaciones = VistaUtils.crearTabla(modeloActuaciones);

        add(crearBarraFiltros(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tablaPartidos), crearPanelDetalle());
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        cmbFiltroFase.addActionListener(e -> actualizarTablaPartidos());
        cmbFiltroEstado.addActionListener(e -> actualizarTablaPartidos());
        tablaPartidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDetallePartido();
            }
        });
    }

    private JPanel crearBarraFiltros() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barra.add(new JLabel("Fase:"));
        barra.add(cmbFiltroFase);
        barra.add(new JLabel("Estado:"));
        barra.add(cmbFiltroEstado);
        return barra;
    }

    private JPanel crearPanelDetalle() {
        JPanel detalle = new JPanel(new BorderLayout(8, 8));

        JPanel panelMarcador = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelMarcador.setBorder(BorderFactory.createTitledBorder("Marcador del Partido"));
        panelMarcador.add(lblPartidoSel);
        panelMarcador.add(new JLabel("Goles Local:"));
        panelMarcador.add(txtGolLocal);
        panelMarcador.add(new JLabel("Goles Visitante:"));
        panelMarcador.add(txtGolVisitante);
        JButton btnGuardarMarcador = new JButton("Registrar Marcador");
        btnGuardarMarcador.addActionListener(e -> registrarMarcador());
        panelMarcador.add(btnGuardarMarcador);

        JPanel panelActuacion = new JPanel(new BorderLayout(6, 6));
        panelActuacion.setBorder(BorderFactory.createTitledBorder("Actuaciones Individuales en el Partido"));

        JPanel formAct = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formAct.add(new JLabel("Jugador:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formAct.add(cmbJugador, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formAct.add(new JLabel("Goles:"), gbc);
        gbc.gridx = 3;
        formAct.add(txtGolesJug, gbc);

        gbc.gridx = 4;
        formAct.add(new JLabel("Asistencias:"), gbc);
        gbc.gridx = 5;
        formAct.add(txtAsistJug, gbc);

        gbc.gridx = 6;
        formAct.add(new JLabel("Amarillas:"), gbc);
        gbc.gridx = 7;
        formAct.add(txtAmarillasJug, gbc);

        gbc.gridx = 8;
        formAct.add(new JLabel("Rojas:"), gbc);
        gbc.gridx = 9;
        formAct.add(txtRojasJug, gbc);

        JButton btnGuardarAct = new JButton("Guardar Actuación");
        btnGuardarAct.addActionListener(e -> guardarActuacion());
        gbc.gridx = 10;
        formAct.add(btnGuardarAct, gbc);

        JButton btnEliminarAct = new JButton("Quitar");
        btnEliminarAct.addActionListener(e -> quitarActuacionSeleccionada());
        gbc.gridx = 11;
        formAct.add(btnEliminarAct, gbc);

        panelActuacion.add(formAct, BorderLayout.NORTH);
        panelActuacion.add(new JScrollPane(tablaActuaciones), BorderLayout.CENTER);

        detalle.add(panelMarcador, BorderLayout.NORTH);
        detalle.add(panelActuacion, BorderLayout.CENTER);
        return detalle;
    }

    private Partido obtenerPartidoSeleccionado() {
        int fila = tablaPartidos.getSelectedRow();
        if (fila < 0 || fila >= partidosVisibles.size()) {
            return null;
        }
        return partidosVisibles.get(fila);
    }

    private void registrarMarcador() {
        Partido p = obtenerPartidoSeleccionado();
        if (p == null) {
            VistaUtils.mostrarError(this, "Seleccione un partido.");
            return;
        }
        try {
            int gl = Integer.parseInt(txtGolLocal.getText().trim());
            int gv = Integer.parseInt(txtGolVisitante.getText().trim());
            Fase fase = ventana.getTorneo().buscarFaseDePartido(p);
            if (fase == null) {
                throw new IllegalStateException("No se encontró la fase del partido.");
            }
            fase.registrarResultado(p, gl, gv);
            ventana.actualizarVistas();
        } catch (NumberFormatException ex) {
            VistaUtils.mostrarError(this, "Ingrese números enteros válidos para los goles.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void guardarActuacion() {
        Partido p = obtenerPartidoSeleccionado();
        Jugador j = (Jugador) cmbJugador.getSelectedItem();
        if (p == null || j == null) {
            VistaUtils.mostrarError(this, "Seleccione un partido y un jugador.");
            return;
        }
        try {
            int g = Integer.parseInt(txtGolesJug.getText().trim());
            int a = Integer.parseInt(txtAsistJug.getText().trim());
            int ta = Integer.parseInt(txtAmarillasJug.getText().trim());
            int tr = Integer.parseInt(txtRojasJug.getText().trim());
            p.reemplazarActuacion(new Actuacion(j, g, a, ta, tr));
            ventana.actualizarVistas();
        } catch (NumberFormatException ex) {
            VistaUtils.mostrarError(this, "Las estadísticas deben ser números enteros.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void quitarActuacionSeleccionada() {
        Partido p = obtenerPartidoSeleccionado();
        int fila = tablaActuaciones.getSelectedRow();
        if (p == null || fila < 0) {
            VistaUtils.mostrarError(this, "Seleccione una actuación en la tabla.");
            return;
        }
        Actuacion act = p.getActuaciones().get(fila);
        p.eliminarActuacion(act.getJugador());
        ventana.actualizarVistas();
    }

    public void refrescar() {
        Object faseAnt = cmbFiltroFase.getSelectedItem();
        cmbFiltroFase.removeAllItems();
        cmbFiltroFase.addItem("Todas");
        for (Fase f : ventana.getTorneo().getFases()) {
            cmbFiltroFase.addItem(f.getNombre());
        }
        if (faseAnt != null) {
            cmbFiltroFase.setSelectedItem(faseAnt);
        }
        actualizarTablaPartidos();
    }

    private void actualizarTablaPartidos() {
        int sel = tablaPartidos.getSelectedRow();
        partidosVisibles.clear();
        modeloPartidos.setRowCount(0);

        String filtroFase = (String) cmbFiltroFase.getSelectedItem();
        String filtroEstado = (String) cmbFiltroEstado.getSelectedItem();
        Torneo torneo = ventana.getTorneo();

        for (Fase f : torneo.getFases()) {
            if (filtroFase != null && !"Todas".equals(filtroFase) && !f.getNombre().equals(filtroFase)) {
                continue;
            }
            for (Partido p : f.getPartidos()) {
                if ("Pendientes".equals(filtroEstado) && p.isJugado()) {
                    continue;
                }
                if ("Jugados".equals(filtroEstado) && !p.isJugado()) {
                    continue;
                }
                partidosVisibles.add(p);
                String marcador = p.isJugado() ? (p.getGolLocal() + " - " + p.getGolVisitante()) : "-";
                String penaltis = (p.isJugado() && p.esEmpate() && (p.getPenaltisLocal() > 0 || p.getPenaltisVisitante() > 0))
                        ? (p.getPenaltisLocal() + " - " + p.getPenaltisVisitante())
                        : "-";
                modeloPartidos.addRow(new Object[]{
                        f.getNombre(),
                        p.getEquipoLocal().getNombre(),
                        marcador,
                        p.getEquipoVisitante().getNombre(),
                        penaltis,
                        p.isJugado() ? "Jugado" : "Pendiente"
                });
            }
        }
        if (sel >= 0 && sel < modeloPartidos.getRowCount()) {
            tablaPartidos.setRowSelectionInterval(sel, sel);
        }
        cargarDetallePartido();
    }

    private void cargarDetallePartido() {
        modeloActuaciones.setRowCount(0);
        cmbJugador.removeAllItems();
        Partido p = obtenerPartidoSeleccionado();
        if (p == null) {
            lblPartidoSel.setText("Seleccione un partido");
            txtGolLocal.setText("");
            txtGolVisitante.setText("");
            return;
        }
        lblPartidoSel.setText(p.getEquipoLocal().getNombre() + " vs " + p.getEquipoVisitante().getNombre());
        txtGolLocal.setText(p.isJugado() ? String.valueOf(p.getGolLocal()) : "0");
        txtGolVisitante.setText(p.isJugado() ? String.valueOf(p.getGolVisitante()) : "0");

        for (Jugador j : p.getEquipoLocal().getJugadores()) {
            cmbJugador.addItem(j);
        }
        for (Jugador j : p.getEquipoVisitante().getJugadores()) {
            cmbJugador.addItem(j);
        }
        for (Actuacion a : p.getActuaciones()) {
            modeloActuaciones.addRow(new Object[]{
                    a.getJugador().getNombre(),
                    a.getGoles(),
                    a.getAsistencias(),
                    a.getAmarillas(),
                    a.getRojas()
            });
        }
    }
}
