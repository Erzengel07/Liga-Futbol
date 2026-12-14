package com.ligabolivar.vista;

import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.Fase;
import com.ligabolivar.modelo.FaseEliminatoria;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.RondaEliminatoria;
import com.ligabolivar.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de llaves de eliminación directa, desempates por penaltis y avance hasta el campeón.
 */
public final class PanelEliminatoria extends JPanel {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JComboBox<FaseEliminatoria> cmbRonda = new JComboBox<FaseEliminatoria>();
    private final JLabel lblCampeon = new JLabel("Campeón: Por definir");

    private final DefaultTableModel modeloLlaves;
    private final JTable tablaLlaves;
    private final JTextField txtGolLocal = new JTextField(4);
    private final JTextField txtGolVisitante = new JTextField(4);

    public PanelEliminatoria(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloLlaves = VistaUtils.crearModeloSoloLectura(
                new String[]{"Llave", "Local", "Marcador", "Visitante", "Penaltis", "Ganador"});
        tablaLlaves = VistaUtils.crearTabla(modeloLlaves);

        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(new JScrollPane(tablaLlaves), BorderLayout.CENTER);
        add(crearBarraResultado(), BorderLayout.SOUTH);

        cmbRonda.addActionListener(e -> actualizarTablaLlaves());
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(10, 4));
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        izq.add(new JLabel("Ronda eliminatoria:"));
        izq.add(cmbRonda);

        JButton btnAvanzar = new JButton("Avanzar Siguiente Ronda / Finalizar");
        btnAvanzar.addActionListener(e -> avanzarRonda());
        izq.add(btnAvanzar);

        lblCampeon.setFont(lblCampeon.getFont().deriveFont(Font.BOLD, 14f));
        barra.add(izq, BorderLayout.WEST);
        barra.add(lblCampeon, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearBarraResultado() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        barra.setBorder(BorderFactory.createTitledBorder("Definir Resultado de Llave"));
        barra.add(new JLabel("Goles Local:"));
        barra.add(txtGolLocal);
        barra.add(new JLabel("Goles Visitante:"));
        barra.add(txtGolVisitante);

        JButton btnRegistrar = new JButton("Registrar Resultado");
        btnRegistrar.addActionListener(e -> registrarResultadoLlave());
        barra.add(btnRegistrar);
        return barra;
    }

    private void registrarResultadoLlave() {
        FaseEliminatoria fase = (FaseEliminatoria) cmbRonda.getSelectedItem();
        int fila = tablaLlaves.getSelectedRow();
        if (fase == null || fila < 0) {
            VistaUtils.mostrarError(this, "Seleccione una ronda y una llave de la tabla.");
            return;
        }
        Partido p = fase.getPartidos().get(fila);
        try {
            int gl = Integer.parseInt(txtGolLocal.getText().trim());
            int gv = Integer.parseInt(txtGolVisitante.getText().trim());
            fase.registrarResultado(p, gl, gv);

            if (p.esEmpate()) {
                solicitarPenaltis(fase, p);
            }
            ventana.actualizarVistas();
        } catch (NumberFormatException ex) {
            VistaUtils.mostrarError(this, "Ingrese números enteros válidos.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void solicitarPenaltis(FaseEliminatoria fase, Partido p) {
        JTextField txtPenL = new JTextField(4);
        JTextField txtPenV = new JTextField(4);
        JPanel dialog = new JPanel(new GridLayout(2, 2, 6, 6));
        dialog.add(new JLabel("Penaltis " + p.getEquipoLocal().getNombre() + ":"));
        dialog.add(txtPenL);
        dialog.add(new JLabel("Penaltis " + p.getEquipoVisitante().getNombre() + ":"));
        dialog.add(txtPenV);

        int op = JOptionPane.showConfirmDialog(this, dialog,
                "Empate en tiempo regular - Definición por penaltis",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) {
            VistaUtils.mostrarInfo(this, "El partido quedó empatado. Defina los penaltis antes de avanzar.");
            return;
        }
        int pl = Integer.parseInt(txtPenL.getText().trim());
        int pv = Integer.parseInt(txtPenV.getText().trim());
        Equipo ganador = fase.resolverEmpatePenaltis(p, pl, pv);
        VistaUtils.mostrarInfo(this, "Avanza por penaltis: " + ganador.getNombre());
    }

    private void avanzarRonda() {
        try {
            Torneo torneo = ventana.getTorneo();
            FaseEliminatoria nueva = torneo.avanzarSiguienteRondaEliminatoria();
            ventana.actualizarVistas();
            if (nueva == null) {
                Equipo campeon = torneo.getCampeon();
                VistaUtils.mostrarInfo(this, "Torneo finalizado. Campeón: "
                        + (campeon != null ? campeon.getNombre() : "No definido"));
            } else {
                cmbRonda.setSelectedItem(nueva);
                VistaUtils.mostrarInfo(this, "Se generaron las llaves de " + nueva.getNombre() + ".");
            }
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    public void refrescar() {
        Object sel = cmbRonda.getSelectedItem();
        cmbRonda.removeAllItems();
        Torneo torneo = ventana.getTorneo();

        for (Fase f : torneo.getFases()) {
            if (f instanceof FaseEliminatoria) {
                cmbRonda.addItem((FaseEliminatoria) f);
            }
        }
        if (sel != null) {
            cmbRonda.setSelectedItem(sel);
        } else if (cmbRonda.getItemCount() > 0) {
            cmbRonda.setSelectedIndex(cmbRonda.getItemCount() - 1);
        }

        Equipo campeon = torneo.getCampeon();
        lblCampeon.setText("Campeón: " + (campeon != null ? campeon.getNombre() : "Por definir"));
        actualizarTablaLlaves();
    }

    private void actualizarTablaLlaves() {
        modeloLlaves.setRowCount(0);
        FaseEliminatoria fase = (FaseEliminatoria) cmbRonda.getSelectedItem();
        if (fase == null) {
            return;
        }
        List<Partido> partidos = fase.getPartidos();
        for (int i = 0; i < partidos.size(); i++) {
            Partido p = partidos.get(i);
            String marcador = p.isJugado() ? (p.getGolLocal() + " - " + p.getGolVisitante()) : "Pendiente";
            String penaltis = (p.isJugado() && p.esEmpate() && (p.getPenaltisLocal() > 0 || p.getPenaltisVisitante() > 0))
                    ? (p.getPenaltisLocal() + " - " + p.getPenaltisVisitante())
                    : "-";
            Equipo ganador = p.obtenerGanador();
            modeloLlaves.addRow(new Object[]{
                    (fase.getRonda() == RondaEliminatoria.FINAL ? "Final" : "Llave " + (i + 1)),
                    p.getEquipoLocal().getNombre(),
                    marcador,
                    p.getEquipoVisitante().getNombre(),
                    penaltis,
                    ganador != null ? ganador.getNombre() : "-"
            });
        }
    }
}
