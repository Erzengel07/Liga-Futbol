package com.ligabolivar.vista;

import com.ligabolivar.modelo.Actuacion;
import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.Fase;
import com.ligabolivar.modelo.Jugador;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Consultas estadísticas del torneo: goleador, diferencia de gol, rendimiento por jugador e historial.
 */
public final class PanelConsultas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JLabel lblGoleador = new JLabel("Sin datos");
    private final JLabel lblMejorDg = new JLabel("Sin datos");

    private final JComboBox<Equipo> cmbEquipoJug = new JComboBox<Equipo>();
    private final JComboBox<Jugador> cmbJugador = new JComboBox<Jugador>();
    private final JComboBox<Fase> cmbFase = new JComboBox<Fase>();
    private final JLabel lblFotoFicha = new JLabel("Sin foto", JLabel.CENTER);
    private final JLabel lblDatosFicha = new JLabel("Seleccione un jugador");
    private final JLabel lblAcumuladoFase = new JLabel("Acumulado en fase: -");
    private final DefaultTableModel modeloPorPartido;
    private final JTable tablaPorPartido;

    private final JComboBox<Equipo> cmbEquipo1 = new JComboBox<Equipo>();
    private final JComboBox<Equipo> cmbEquipo2 = new JComboBox<Equipo>();
    private final DefaultTableModel modeloHistorial;
    private final JTable tablaHistorial;

    public PanelConsultas(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloPorPartido = VistaUtils.crearModeloSoloLectura(
                new String[]{"Fase", "Partido", "Goles", "Asistencias", "Amarillas", "Rojas"});
        tablaPorPartido = VistaUtils.crearTabla(modeloPorPartido);

        modeloHistorial = VistaUtils.crearModeloSoloLectura(
                new String[]{"Fase", "Local", "Marcador", "Visitante", "Penaltis", "Ganador"});
        tablaHistorial = VistaUtils.crearTabla(modeloHistorial);

        add(crearTarjetasResumen(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                crearPanelEstadisticasJugador(), crearPanelHistorial());
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        cmbEquipoJug.addActionListener(e -> cargarJugadoresDeEquipo());
        cmbJugador.addActionListener(e -> consultarJugador());
        cmbFase.addActionListener(e -> consultarJugador());
    }

    private JPanel crearTarjetasResumen() {
        JPanel cont = new JPanel(new GridLayout(1, 2, 12, 6));

        JPanel cardGol = new JPanel(new BorderLayout(4, 4));
        cardGol.setBorder(BorderFactory.createTitledBorder("Goleador del Torneo"));
        lblGoleador.setFont(lblGoleador.getFont().deriveFont(Font.BOLD, 14f));
        cardGol.add(lblGoleador, BorderLayout.CENTER);

        JPanel cardDg = new JPanel(new BorderLayout(4, 4));
        cardDg.setBorder(BorderFactory.createTitledBorder("Equipo con Mejor Diferencia de Gol"));
        lblMejorDg.setFont(lblMejorDg.getFont().deriveFont(Font.BOLD, 14f));
        cardDg.add(lblMejorDg, BorderLayout.CENTER);

        cont.add(cardGol);
        cont.add(cardDg);
        return cont;
    }

    private JPanel crearPanelEstadisticasJugador() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Estadísticas por Jugador (Por Partido y por Fase)"));

        JPanel filtros = new JPanel(new GridLayout(4, 1, 4, 4));
        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        f1.add(new JLabel("Equipo:"));
        f1.add(cmbEquipoJug);

        JPanel f2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        f2.add(new JLabel("Jugador:"));
        f2.add(cmbJugador);

        JPanel f3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        f3.add(new JLabel("Fase:"));
        f3.add(cmbFase);
        JButton btnExportarFicha = new JButton("Exportar Ficha PDF...");
        btnExportarFicha.addActionListener(e -> exportarFichaPdf());
        f3.add(btnExportarFicha);

        lblAcumuladoFase.setFont(lblAcumuladoFase.getFont().deriveFont(Font.BOLD));
        filtros.add(f1);
        filtros.add(f2);
        filtros.add(f3);
        filtros.add(lblAcumuladoFase);

        JPanel fichaPanel = new JPanel(new BorderLayout(8, 4));
        fichaPanel.setBorder(BorderFactory.createEtchedBorder());
        lblFotoFicha.setPreferredSize(new Dimension(64, 64));
        lblFotoFicha.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        fichaPanel.add(lblFotoFicha, BorderLayout.WEST);
        fichaPanel.add(lblDatosFicha, BorderLayout.CENTER);

        JPanel norte = new JPanel(new BorderLayout(4, 6));
        norte.add(filtros, BorderLayout.NORTH);
        norte.add(fichaPanel, BorderLayout.CENTER);

        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaPorPartido), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Enfrentamientos entre Equipos"));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        barra.add(new JLabel("Equipo 1:"));
        barra.add(cmbEquipo1);
        barra.add(new JLabel("Equipo 2:"));
        barra.add(cmbEquipo2);
        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.addActionListener(e -> consultarHistorial());
        barra.add(btnConsultar);

        panel.add(barra, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panel;
    }

    private void cargarJugadoresDeEquipo() {
        cmbJugador.removeAllItems();
        Equipo eq = (Equipo) cmbEquipoJug.getSelectedItem();
        if (eq == null) {
            return;
        }
        for (Jugador j : eq.getJugadores()) {
            cmbJugador.addItem(j);
        }
        consultarJugador();
    }

    private void consultarJugador() {
        modeloPorPartido.setRowCount(0);
        Equipo eq = (Equipo) cmbEquipoJug.getSelectedItem();
        Jugador j = (Jugador) cmbJugador.getSelectedItem();
        Fase faseSel = (Fase) cmbFase.getSelectedItem();
        if (j == null) {
            lblAcumuladoFase.setText("Acumulado en fase: -");
            lblFotoFicha.setIcon(null);
            lblFotoFicha.setText("Sin foto");
            lblDatosFicha.setText("Seleccione un jugador");
            return;
        }
        ImageIcon foto = VistaUtils.cargarIconoEscalado(j.getRutaFotografia(), 58, 58);
        lblFotoFicha.setIcon(foto);
        lblFotoFicha.setText(foto == null ? "Sin foto" : "");
        lblDatosFicha.setText("<html><b>" + j.getNombre() + "</b> | C.C. " + j.getCedula()
                + "<br>Equipo: " + (eq != null ? eq.getNombre() : "-")
                + " | Posición: " + j.getPosicion() + " | Dorsal #" + j.getNumeroCamiseta()
                + "<br>Nacimiento: " + j.getFechaNacimiento() + "</html>");
        Torneo torneo = ventana.getTorneo();

        if (faseSel != null && torneo.getFases().contains(faseSel)) {
            Actuacion acum = torneo.obtenerEstadisticasJugadorPorFase(j, faseSel);
            lblAcumuladoFase.setText("Fase " + faseSel.getNombre()
                    + ": G=" + acum.getGoles()
                    + " A=" + acum.getAsistencias()
                    + " TA=" + acum.getAmarillas()
                    + " TR=" + acum.getRojas()
                    + " | Total Torneo: G=" + j.getGolesTotales()
                    + " A=" + j.getAsistenciasTotales());
        } else {
            lblAcumuladoFase.setText("Total Torneo: G=" + j.getGolesTotales()
                    + " A=" + j.getAsistenciasTotales()
                    + " TA=" + j.getAmarillasTotales()
                    + " TR=" + j.getRojasTotales());
        }

        for (Fase f : torneo.getFases()) {
            if (faseSel != null && !f.equals(faseSel)) {
                continue;
            }
            for (Partido p : f.getPartidos()) {
                if (!p.isJugado()) {
                    continue;
                }
                for (Actuacion a : p.getActuaciones()) {
                    if (a.getJugador().equals(j)) {
                        modeloPorPartido.addRow(new Object[]{
                                f.getNombre(),
                                p.toString(),
                                a.getGoles(),
                                a.getAsistencias(),
                                a.getAmarillas(),
                                a.getRojas()
                        });
                    }
                }
            }
        }
    }

    private void consultarHistorial() {
        modeloHistorial.setRowCount(0);
        Equipo e1 = (Equipo) cmbEquipo1.getSelectedItem();
        Equipo e2 = (Equipo) cmbEquipo2.getSelectedItem();
        if (e1 == null || e2 == null) {
            return;
        }
        try {
            Torneo torneo = ventana.getTorneo();
            List<Partido> historial = torneo.consultarHistorial(e1, e2);
            for (Partido p : historial) {
                Fase fase = torneo.buscarFaseDePartido(p);
                String pen = (p.esEmpate() && (p.getPenaltisLocal() > 0 || p.getPenaltisVisitante() > 0))
                        ? (p.getPenaltisLocal() + " - " + p.getPenaltisVisitante())
                        : "-";
                Equipo g = p.obtenerGanador();
                modeloHistorial.addRow(new Object[]{
                        fase != null ? fase.getNombre() : "-",
                        p.getEquipoLocal().getNombre(),
                        p.getGolLocal() + " - " + p.getGolVisitante(),
                        p.getEquipoVisitante().getNombre(),
                        pen,
                        g != null ? g.getNombre() : "Empate"
                });
            }
            if (historial.isEmpty()) {
                VistaUtils.mostrarInfo(this, "Aún no existen partidos jugados entre "
                        + e1.getNombre() + " y " + e2.getNombre() + ".");
            }
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void exportarFichaPdf() {
        Equipo eq = (Equipo) cmbEquipoJug.getSelectedItem();
        Jugador j = (Jugador) cmbJugador.getSelectedItem();
        if (eq == null || j == null) {
            VistaUtils.mostrarError(this, "Seleccione un equipo y un jugador.");
            return;
        }
        String ruta = VistaUtils.elegirRutaPdf(this, "ficha_" + j.getCedula() + ".pdf");
        if (ruta == null) {
            return;
        }
        try {
            ventana.getGeneradorPdf().exportarEstadisticasJugador(ventana.getTorneo(), eq, j, ruta);
            VistaUtils.mostrarInfo(this, "Ficha técnica PDF generada en:\n" + ruta);
        } catch (Exception ex) {
            VistaUtils.mostrarError(this, "No se pudo generar el PDF: " + ex.getMessage());
        }
    }

    public void refrescar() {
        Torneo torneo = ventana.getTorneo();

        Jugador goleador = torneo.obtenerGoleador();
        lblGoleador.setText(goleador != null
                ? goleador.getNombre() + " (" + goleador.getGolesTotales() + " goles, " + goleador.getAsistenciasTotales() + " asist.)"
                : "Sin goles registrados");

        Equipo mejorDg = torneo.obtenerMejorDiferenciaGol();
        lblMejorDg.setText(mejorDg != null ? mejorDg.getNombre() : "Sin partidos jugados");

        Object eqSel = cmbEquipoJug.getSelectedItem();
        Object eq1Sel = cmbEquipo1.getSelectedItem();
        Object eq2Sel = cmbEquipo2.getSelectedItem();
        Object faseSel = cmbFase.getSelectedItem();

        cmbEquipoJug.removeAllItems();
        cmbEquipo1.removeAllItems();
        cmbEquipo2.removeAllItems();
        for (Equipo e : torneo.getEquiposRegistrados()) {
            cmbEquipoJug.addItem(e);
            cmbEquipo1.addItem(e);
            cmbEquipo2.addItem(e);
        }
        if (eqSel != null) {
            cmbEquipoJug.setSelectedItem(eqSel);
        }
        if (eq1Sel != null) {
            cmbEquipo1.setSelectedItem(eq1Sel);
        }
        if (eq2Sel != null) {
            cmbEquipo2.setSelectedItem(eq2Sel);
        } else if (cmbEquipo2.getItemCount() > 1) {
            cmbEquipo2.setSelectedIndex(1);
        }

        cmbFase.removeAllItems();
        for (Fase f : torneo.getFases()) {
            cmbFase.addItem(f);
        }
        if (faseSel != null) {
            cmbFase.setSelectedItem(faseSel);
        }

        cargarJugadoresDeEquipo();
    }
}
