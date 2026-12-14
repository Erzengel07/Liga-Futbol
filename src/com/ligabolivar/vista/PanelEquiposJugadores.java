package com.ligabolivar.vista;

import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.Jugador;
import com.ligabolivar.modelo.Posicion;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de equipos inscritos y registro/edición de jugadores por plantilla.
 */
public final class PanelEquiposJugadores extends JPanel {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;

    private final JTextField txtNombreEquipo = new JTextField(16);
    private final JTextField txtRutaEscudo = new JTextField(12);
    private final JLabel lblPreviewEscudo = new JLabel("Sin escudo", JLabel.CENTER);
    private final DefaultTableModel modeloEquipos;
    private final JTable tablaEquipos;

    private final JTextField txtNombreJugador = new JTextField(16);
    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtFechaNac = new JTextField("2002-01-15", 10);
    private final JComboBox<Posicion> cmbPosicion = new JComboBox<Posicion>(Posicion.values());
    private final JTextField txtDorsal = new JTextField(5);
    private final JTextField txtRutaFoto = new JTextField(12);
    private final JLabel lblPreviewFoto = new JLabel("Sin foto", JLabel.CENTER);
    private final DefaultTableModel modeloJugadores;
    private final JTable tablaJugadores;

    public PanelEquiposJugadores(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloEquipos = VistaUtils.crearModeloSoloLectura(new String[]{"Equipo", "Jugadores", "Escudo"});
        tablaEquipos = VistaUtils.crearTabla(modeloEquipos);

        modeloJugadores = VistaUtils.crearModeloSoloLectura(
                new String[]{"Dorsal", "Nombre", "Cédula", "Nacimiento", "Posición", "G", "A", "TA", "TR"});
        tablaJugadores = VistaUtils.crearTabla(modeloJugadores);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelEquipos(), crearPanelJugadores());
        split.setResizeWeight(0.38);
        add(split, BorderLayout.CENTER);

        tablaEquipos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarTablaJugadores();
            }
        });
        tablaJugadores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarJugadorSeleccionadoEnFormulario();
            }
        });
    }

    private JPanel crearPanelEquipos() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Equipos del Torneo"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNombreEquipo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Escudo:"), gbc);
        JPanel escudoBox = new JPanel(new BorderLayout(4, 0));
        txtRutaEscudo.setEditable(false);
        JButton btnBuscarEscudo = new JButton("...");
        btnBuscarEscudo.addActionListener(e -> seleccionarImagen(txtRutaEscudo, "escudos"));
        escudoBox.add(txtRutaEscudo, BorderLayout.CENTER);
        escudoBox.add(btnBuscarEscudo, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(escudoBox, gbc);

        JButton btnAgregarEquipo = new JButton("Crear Equipo");
        btnAgregarEquipo.addActionListener(e -> crearEquipo());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(btnAgregarEquipo, gbc);

        lblPreviewEscudo.setPreferredSize(new Dimension(64, 64));
        lblPreviewEscudo.setBorder(BorderFactory.createEtchedBorder());

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.add(form, BorderLayout.CENTER);
        norte.add(lblPreviewEscudo, BorderLayout.EAST);

        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaEquipos), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelJugadores() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Plantilla del Equipo Seleccionado"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNombreJugador, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Cédula:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        form.add(txtCedula, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Nacimiento (AAAA-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtFechaNac, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Posición:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        form.add(cmbPosicion, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("N° Camiseta:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtDorsal, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Foto:"), gbc);
        JPanel fotoBox = new JPanel(new BorderLayout(4, 0));
        txtRutaFoto.setEditable(false);
        JButton btnBuscarFoto = new JButton("...");
        btnBuscarFoto.addActionListener(e -> seleccionarImagen(txtRutaFoto, "fotos"));
        fotoBox.add(txtRutaFoto, BorderLayout.CENTER);
        fotoBox.add(btnBuscarFoto, BorderLayout.EAST);
        gbc.gridx = 3; gbc.weightx = 0.6;
        form.add(fotoBox, gbc);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnAgregarJugador = new JButton("Agregar Jugador");
        btnAgregarJugador.addActionListener(e -> agregarJugador());
        JButton btnEditarJugador = new JButton("Actualizar Seleccionado");
        btnEditarJugador.addActionListener(e -> actualizarJugadorSeleccionado());
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormularioJugador());
        acciones.add(btnAgregarJugador);
        acciones.add(btnEditarJugador);
        acciones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout(6, 4));
        lblPreviewFoto.setPreferredSize(new Dimension(72, 72));
        lblPreviewFoto.setBorder(BorderFactory.createEtchedBorder());
        norte.add(form, BorderLayout.CENTER);
        norte.add(lblPreviewFoto, BorderLayout.EAST);
        norte.add(acciones, BorderLayout.SOUTH);

        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaJugadores), BorderLayout.CENTER);
        return panel;
    }

    private void seleccionarImagen(JTextField destino, String subcarpeta) {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File seleccionado = fc.getSelectedFile();
            try {
                String rutaRelativa = ventana.getGestorArchivos().copiarImagenLocal(seleccionado, subcarpeta);
                destino.setText(rutaRelativa);
                if (destino == txtRutaFoto) {
                    actualizarPreviewFoto(rutaRelativa);
                } else if (destino == txtRutaEscudo) {
                    ImageIcon icono = VistaUtils.cargarIconoEscalado(rutaRelativa, 56, 56);
                    lblPreviewEscudo.setIcon(icono);
                    lblPreviewEscudo.setText(icono == null ? "Sin escudo" : "");
                }
            } catch (Exception ex) {
                VistaUtils.mostrarError(this, "No se pudo copiar la imagen: " + ex.getMessage());
            }
        }
    }

    private void crearEquipo() {
        try {
            Equipo eq = new Equipo(txtNombreEquipo.getText());
            eq.setRutaEscudo(txtRutaEscudo.getText());
            ventana.getTorneo().registrarEquipo(eq);
            txtNombreEquipo.setText("");
            txtRutaEscudo.setText("");
            ventana.actualizarVistas();
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private Equipo obtenerEquipoSeleccionado() {
        int fila = tablaEquipos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        List<Equipo> lista = ventana.getTorneo().getEquiposRegistrados();
        return (fila < lista.size()) ? lista.get(fila) : null;
    }

    private void agregarJugador() {
        Equipo equipo = obtenerEquipoSeleccionado();
        if (equipo == null) {
            VistaUtils.mostrarError(this, "Seleccione primero un equipo en la tabla izquierda.");
            return;
        }
        try {
            LocalDate fn = LocalDate.parse(txtFechaNac.getText().trim());
            int dorsal = Integer.parseInt(txtDorsal.getText().trim());
            Jugador j = new Jugador(
                    txtNombreJugador.getText(),
                    txtCedula.getText(),
                    fn,
                    (Posicion) cmbPosicion.getSelectedItem(),
                    dorsal
            );
            j.setRutaFotografia(txtRutaFoto.getText());
            ventana.getTorneo().registrarJugadorEnEquipo(equipo, j);
            limpiarFormularioJugador();
            ventana.actualizarVistas();
        } catch (DateTimeParseException ex) {
            VistaUtils.mostrarError(this, "Formato de fecha inválido. Use AAAA-MM-DD.");
        } catch (NumberFormatException ex) {
            VistaUtils.mostrarError(this, "El número de camiseta debe ser un entero válido.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void actualizarJugadorSeleccionado() {
        Equipo equipo = obtenerEquipoSeleccionado();
        int fila = tablaJugadores.getSelectedRow();
        if (equipo == null || fila < 0) {
            VistaUtils.mostrarError(this, "Seleccione un equipo y un jugador de la plantilla.");
            return;
        }
        Jugador j = equipo.getJugadores().get(fila);
        try {
            LocalDate fn = LocalDate.parse(txtFechaNac.getText().trim());
            int nuevoDorsal = Integer.parseInt(txtDorsal.getText().trim());
            for (Jugador otro : equipo.getJugadores()) {
                if (!otro.equals(j) && otro.getNumeroCamiseta() == nuevoDorsal) {
                    throw new IllegalArgumentException("El dorsal " + nuevoDorsal + " ya está ocupado en el equipo.");
                }
            }
            j.setNombre(txtNombreJugador.getText());
            j.setFechaNacimiento(fn);
            j.setPosicion((Posicion) cmbPosicion.getSelectedItem());
            j.setNumeroCamiseta(nuevoDorsal);
            j.setRutaFotografia(txtRutaFoto.getText());
            ventana.actualizarVistas();
        } catch (DateTimeParseException ex) {
            VistaUtils.mostrarError(this, "Formato de fecha inválido. Use AAAA-MM-DD.");
        } catch (NumberFormatException ex) {
            VistaUtils.mostrarError(this, "El número de camiseta debe ser un entero válido.");
        } catch (RuntimeException ex) {
            VistaUtils.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarJugadorSeleccionadoEnFormulario() {
        Equipo equipo = obtenerEquipoSeleccionado();
        int fila = tablaJugadores.getSelectedRow();
        if (equipo == null || fila < 0 || fila >= equipo.getJugadores().size()) {
            return;
        }
        Jugador j = equipo.getJugadores().get(fila);
        txtNombreJugador.setText(j.getNombre());
        txtCedula.setText(j.getCedula());
        txtCedula.setEditable(false);
        txtFechaNac.setText(j.getFechaNacimiento().toString());
        cmbPosicion.setSelectedItem(j.getPosicion());
        txtDorsal.setText(String.valueOf(j.getNumeroCamiseta()));
        txtRutaFoto.setText(j.getRutaFotografia());
        actualizarPreviewFoto(j.getRutaFotografia());
    }

    private void limpiarFormularioJugador() {
        txtNombreJugador.setText("");
        txtCedula.setText("");
        txtCedula.setEditable(true);
        txtFechaNac.setText("2002-01-15");
        txtDorsal.setText("");
        txtRutaFoto.setText("");
        actualizarPreviewFoto("");
        tablaJugadores.clearSelection();
    }

    private void actualizarPreviewFoto(String ruta) {
        ImageIcon foto = VistaUtils.cargarIconoEscalado(ruta, 68, 68);
        lblPreviewFoto.setIcon(foto);
        lblPreviewFoto.setText(foto == null ? "Sin foto" : "");
    }

    public void refrescar() {
        int seleccion = tablaEquipos.getSelectedRow();
        modeloEquipos.setRowCount(0);
        for (Equipo e : ventana.getTorneo().getEquiposRegistrados()) {
            modeloEquipos.addRow(new Object[]{
                    e.getNombre(),
                    e.getJugadores().size(),
                    e.getRutaEscudo().isEmpty() ? "No" : "Sí"
            });
        }
        if (seleccion >= 0 && seleccion < modeloEquipos.getRowCount()) {
            tablaEquipos.setRowSelectionInterval(seleccion, seleccion);
        } else if (modeloEquipos.getRowCount() > 0) {
            tablaEquipos.setRowSelectionInterval(0, 0);
        }
        actualizarTablaJugadores();
    }

    private void actualizarTablaJugadores() {
        modeloJugadores.setRowCount(0);
        Equipo eq = obtenerEquipoSeleccionado();
        if (eq == null) {
            lblPreviewEscudo.setIcon(null);
            lblPreviewEscudo.setText("Sin escudo");
            return;
        }
        ImageIcon icono = VistaUtils.cargarIconoEscalado(eq.getRutaEscudo(), 56, 56);
        lblPreviewEscudo.setIcon(icono);
        lblPreviewEscudo.setText(icono == null ? "Sin escudo" : "");

        for (Jugador j : eq.getJugadores()) {
            modeloJugadores.addRow(new Object[]{
                    j.getNumeroCamiseta(),
                    j.getNombre(),
                    j.getCedula(),
                    j.getFechaNacimiento(),
                    j.getPosicion(),
                    j.getGolesTotales(),
                    j.getAsistenciasTotales(),
                    j.getAmarillasTotales(),
                    j.getRojasTotales()
            });
        }
    }
}
