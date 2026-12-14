package com.ligabolivar.vista;

import java.awt.Component;
import java.awt.Image;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidades compartidas para tablas, diálogos e imágenes de los paneles Swing.
 */
final class VistaUtils {

    private VistaUtils() {
    }

    static DefaultTableModel crearModeloSoloLectura(String[] columnas) {
        return new ModeloSoloLectura(columnas);
    }

    static JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        return tabla;
    }

    static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error de validación", JOptionPane.ERROR_MESSAGE);
    }

    static void mostrarInfo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    static ImageIcon cargarIconoEscalado(String ruta, int ancho, int alto) {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }
        File f = new File(ruta);
        if (!f.exists() || !f.isFile()) {
            return null;
        }
        ImageIcon base = new ImageIcon(ruta);
        if (base.getIconWidth() <= 0 || base.getIconHeight() <= 0) {
            return null;
        }
        Image img = base.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private static final class ModeloSoloLectura extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        ModeloSoloLectura(String[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
