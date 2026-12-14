package com.ligabolivar.persistencia;

import com.ligabolivar.modelo.Torneo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Administra el guardado y carga del torneo en disco mediante serialización Java.
 */
public class GestorArchivos {

    private String rutaArchivo;

    public GestorArchivos(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede estar vacía.");
        }
        this.rutaArchivo = rutaArchivo.trim();
    }

    /**
     * Guarda el torneo escribiendo primero en un temporal para evitar archivos corruptos si falla el disco.
     */
    public void guardarTorneo(Torneo torneo) throws IOException {
        if (torneo == null) {
            throw new IllegalArgumentException("El torneo a guardar no puede ser nulo.");
        }
        Path destino = Paths.get(rutaArchivo);
        Path padre = destino.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }

        Path temporal = destino.resolveSibling(destino.getFileName().toString() + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(temporal.toFile()))) {
            oos.writeObject(torneo);
            oos.flush();
        }
        Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Carga un torneo serializado desde la ruta configurada.
     */
    public Torneo cargarTorneo() throws IOException, ClassNotFoundException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || !archivo.isFile()) {
            throw new IOException("No existe el archivo del torneo en: " + rutaArchivo);
        }
        if (archivo.length() == 0) {
            throw new IOException("El archivo del torneo está vacío.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            Object obj = ois.readObject();
            if (!(obj instanceof Torneo)) {
                throw new IOException("El archivo no contiene un torneo válido.");
            }
            return (Torneo) obj;
        }
    }

    /**
     * Copia una imagen seleccionada a una carpeta relativa junto a los datos del torneo.
     */
    public String copiarImagenLocal(File origen, String subcarpeta) throws IOException {
        if (origen == null || !origen.exists() || !origen.isFile()) {
            throw new IllegalArgumentException("El archivo de imagen seleccionado no es válido.");
        }
        Path base = Paths.get(rutaArchivo).getParent();
        Path carpetaDestino = (base != null) ? base.resolve(subcarpeta) : Paths.get(subcarpeta);
        Files.createDirectories(carpetaDestino);

        String nombreSeguro = System.currentTimeMillis() + "_" + origen.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destino = carpetaDestino.resolve(nombreSeguro);
        Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino.toString();
    }

    public boolean existeArchivo() {
        File f = new File(rutaArchivo);
        return f.exists() && f.isFile() && f.length() > 0;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede estar vacía.");
        }
        this.rutaArchivo = rutaArchivo.trim();
    }
}
