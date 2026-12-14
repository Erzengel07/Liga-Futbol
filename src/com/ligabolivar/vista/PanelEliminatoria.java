package com.ligabolivar.vista;

import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.Fase;
import com.ligabolivar.modelo.FaseEliminatoria;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.RondaEliminatoria;
import com.ligabolivar.modelo.Torneo;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de llaves de eliminación directa, cuadro visual de rondas, penaltis y campeón.
 */
public final class PanelEliminatoria extends JPanel {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JComboBox<FaseEliminatoria> cmbRonda = new JComboBox<FaseEliminatoria>();
    private final JLabel lblCampeon = new JLabel("Campeón: Por definir");

    private final DefaultTableModel modeloLlaves;
    private final JTable tablaLlaves;
    private final PanelCuadroGrafico panelCuadro;
    private final JTextField txtGolLocal = new JTextField(4);
    private final JTextField txtGolVisitante = new JTextField(4);

    public PanelEliminatoria(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloLlaves = VistaUtils.crearModeloSoloLectura(
                new String[]{"Llave", "Local", "Marcador", "Visitante", "Penaltis", "Ganador"});
        tablaLlaves = VistaUtils.crearTabla(modeloLlaves);
        panelCuadro = new PanelCuadroGrafico();

        JTabbedPane vistas = new JTabbedPane();
        vistas.addTab("Tabla de Llaves", new JScrollPane(tablaLlaves));
        vistas.addTab("Cuadro Visual", new JScrollPane(panelCuadro));

        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(vistas, BorderLayout.CENTER);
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
            VistaUtils.mostrarError(this, "Seleccione una ronda y una llave en la tabla.");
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
        panelCuadro.repaint();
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

    /**
     * Dibuja el cuadro gráfico de eliminación directa desde Octavos hasta Campeón.
     */
    private final class PanelCuadroGrafico extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelCuadroGrafico() {
            setBackground(new Color(248, 250, 252));
            setPreferredSize(new Dimension(1060, 560));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Torneo torneo = ventana.getTorneo();
            RondaEliminatoria[] rondas = RondaEliminatoria.values();
            int[] cantidad = {8, 4, 2, 1};
            String[] titulos = {"Octavos", "Cuartos", "Semifinal", "Final"};

            int anchoCol = 210;
            int sepX = 45;
            int margenX = 24;
            int altoDisponible = 470;
            int inicioY = 50;

            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            for (int col = 0; col < rondas.length; col++) {
                int x = margenX + col * (anchoCol + sepX);
                g2.setColor(new Color(30, 58, 95));
                g2.drawString(titulos[col], x, 28);

                FaseEliminatoria fase = torneo.getFaseEliminatoria(rondas[col]);
                List<Partido> partidos = (fase != null) ? fase.getPartidos() : null;

                int n = cantidad[col];
                int slotH = altoDisponible / n;
                int boxW = 190;
                int boxH = 44;

                for (int i = 0; i < n; i++) {
                    int y = inicioY + i * slotH + (slotH - boxH) / 2;
                    Partido p = (partidos != null && i < partidos.size()) ? partidos.get(i) : null;
                    dibujarLlave(g2, x, y, boxW, boxH, p);

                    if (col < rondas.length - 1) {
                        int midY = y + boxH / 2;
                        int nextSlotH = altoDisponible / cantidad[col + 1];
                        int nextY = inicioY + (i / 2) * nextSlotH + (nextSlotH - boxH) / 2 + boxH / 2;
                        int midX = x + boxW + 22;
                        g2.setColor(new Color(148, 163, 184));
                        g2.setStroke(new BasicStroke(1.3f));
                        g2.drawLine(x + boxW, midY, midX, midY);
                        g2.drawLine(midX, midY, midX, nextY);
                        g2.drawLine(midX, nextY, x + anchoCol + sepX, nextY);
                    }
                }
            }

            // Tarjeta final de campeón
            int xCamp = margenX + 4 * (anchoCol + sepX) - 20;
            int yCamp = inicioY + (altoDisponible - 50) / 2;
            g2.setColor(new Color(30, 58, 95));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString("Campeón", xCamp, 28);
            g2.setColor(new Color(254, 243, 199));
            g2.fillRoundRect(xCamp, yCamp, 175, 50, 8, 8);
            g2.setColor(new Color(217, 119, 6));
            g2.drawRoundRect(xCamp, yCamp, 175, 50, 8, 8);
            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String nomCamp = torneo.getCampeon() != null ? acortar(torneo.getCampeon().getNombre(), 20) : "Por definir";
            g2.drawString(nomCamp, xCamp + 10, yCamp + 30);

            g2.dispose();
        }

        private void dibujarLlave(Graphics2D g2, int x, int y, int w, int h, Partido p) {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, w, h, 6, 6);
            g2.setColor(new Color(100, 116, 139));
            g2.drawRoundRect(x, y, w, h, 6, 6);
            g2.drawLine(x, y + h / 2, x + w, y + h / 2);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(new Color(30, 41, 59));
            if (p == null) {
                g2.drawString("Por definir", x + 8, y + 15);
                g2.drawString("Por definir", x + 8, y + 37);
                return;
            }
            String txtL = acortar(p.getEquipoLocal().getNombre(), 18)
                    + (p.isJugado() ? " (" + p.getGolLocal() + ")" : "");
            String txtV = acortar(p.getEquipoVisitante().getNombre(), 18)
                    + (p.isJugado() ? " (" + p.getGolVisitante() + ")" : "");
            g2.drawString(txtL, x + 8, y + 15);
            g2.drawString(txtV, x + 8, y + 37);
        }

        private String acortar(String s, int max) {
            return (s.length() <= max) ? s : s.substring(0, max - 2) + "..";
        }
    }
}
