package com.ligabolivar.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Jugador de un equipo, con sus datos personales y estadísticas acumuladas.
 */
public class Jugador implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String cedula;
    private LocalDate fechaNacimiento;
    private Posicion posicion;
    private int numeroCamiseta;
    private int golesTotales;
    private int asistenciasTotales;
    private int amarillasTotales;
    private int rojasTotales;
    private String rutaFotografia;

    /**
     * Crea un jugador validando nombre, cédula, fecha, posición y número de camiseta.
     */
    public Jugador(String nombre, String cedula, LocalDate fechaNacimiento, Posicion posicion, int numeroCamiseta) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new IllegalArgumentException("La cédula no puede estar vacía.");
        }
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser nula.");
        }
        if (posicion == null) {
            throw new IllegalArgumentException("La posición no puede ser nula.");
        }
        if (numeroCamiseta <= 0) {
            throw new IllegalArgumentException("El número de camiseta debe ser positivo.");
        }
        this.nombre = nombre.trim();
        this.cedula = cedula.trim();
        this.fechaNacimiento = fechaNacimiento;
        this.posicion = posicion;
        this.numeroCamiseta = numeroCamiseta;
        this.rutaFotografia = "";
    }

    /**
     * Suma a los totales del jugador lo registrado en una actuación.
     */
    public void acumularActuacion(Actuacion a) {
        if (a == null) {
            throw new IllegalArgumentException("La actuación no puede ser nula.");
        }
        golesTotales += a.getGoles();
        asistenciasTotales += a.getAsistencias();
        amarillasTotales += a.getAmarillas();
        rojasTotales += a.getRojas();
    }

    public String getNombre() {
        return nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public int getNumeroCamiseta() {
        return numeroCamiseta;
    }

    public int getGolesTotales() {
        return golesTotales;
    }

    public int getAsistenciasTotales() {
        return asistenciasTotales;
    }

    public int getAmarillasTotales() {
        return amarillasTotales;
    }

    public int getRojasTotales() {
        return rojasTotales;
    }

    public String getRutaFotografia() {
        return rutaFotografia;
    }

    /**
     * Asigna la ruta de la fotografía del jugador (cadena vacía si no tiene).
     */
    public void setRutaFotografia(String rutaFotografia) {
        if (rutaFotografia == null) {
            this.rutaFotografia = "";
        } else {
            this.rutaFotografia = rutaFotografia;
        }
    }

    @Override
    public String toString() {
        return "#" + numeroCamiseta + " " + nombre + " (" + posicion + ")";
    }
}
