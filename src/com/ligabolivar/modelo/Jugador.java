package com.ligabolivar.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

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
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser nula ni futura.");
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
     * Suma a los totales del jugador lo registrado en una actuación propia.
     */
    public void acumularActuacion(Actuacion a) {
        if (a == null) {
            throw new IllegalArgumentException("La actuación no puede ser nula.");
        }
        if (!this.equals(a.getJugador())) {
            throw new IllegalArgumentException("La actuación pertenece a otro jugador.");
        }
        golesTotales += a.getGoles();
        asistenciasTotales += a.getAsistencias();
        amarillasTotales += a.getAmarillas();
        rojasTotales += a.getRojas();
    }

    /**
     * Revierte de los totales del jugador una actuación previamente acumulada.
     */
    public void descontarActuacion(Actuacion a) {
        if (a == null) {
            throw new IllegalArgumentException("La actuación no puede ser nula.");
        }
        if (!this.equals(a.getJugador())) {
            throw new IllegalArgumentException("La actuación pertenece a otro jugador.");
        }
        golesTotales = Math.max(0, golesTotales - a.getGoles());
        asistenciasTotales = Math.max(0, asistenciasTotales - a.getAsistencias());
        amarillasTotales = Math.max(0, amarillasTotales - a.getAmarillas());
        rojasTotales = Math.max(0, rojasTotales - a.getRojas());
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCedula() {
        return cedula;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser nula ni futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        if (posicion == null) {
            throw new IllegalArgumentException("La posición no puede ser nula.");
        }
        this.posicion = posicion;
    }

    public int getNumeroCamiseta() {
        return numeroCamiseta;
    }

    public void setNumeroCamiseta(int numeroCamiseta) {
        if (numeroCamiseta <= 0) {
            throw new IllegalArgumentException("El número de camiseta debe ser positivo.");
        }
        this.numeroCamiseta = numeroCamiseta;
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
        this.rutaFotografia = (rutaFotografia == null) ? "" : rutaFotografia.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Jugador)) {
            return false;
        }
        Jugador otro = (Jugador) obj;
        return Objects.equals(cedula, otro.cedula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    @Override
    public String toString() {
        return "#" + numeroCamiseta + " " + nombre + " (" + posicion + ")";
    }
}
