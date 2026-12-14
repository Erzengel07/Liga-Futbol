package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Equipo de la liga con su plantilla de jugadores.
 */
public class Equipo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private ArrayList<Jugador> jugadores;
    private String rutaEscudo;

    /**
     * Crea un equipo con plantilla vacía.
     */
    public Equipo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.jugadores = new ArrayList<Jugador>();
        this.rutaEscudo = "";
    }

    /**
     * Agrega un jugador a la plantilla; rechaza cédulas o dorsales ya usados en este equipo.
     */
    public void agregarJugador(Jugador j) {
        if (j == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        for (Jugador existente : jugadores) {
            if (existente.equals(j)) {
                throw new IllegalArgumentException("Ya existe un jugador con la cédula " + j.getCedula() + ".");
            }
            if (existente.getNumeroCamiseta() == j.getNumeroCamiseta()) {
                throw new IllegalArgumentException("El dorsal " + j.getNumeroCamiseta() + " ya está en uso.");
            }
        }
        jugadores.add(j);
    }

    /**
     * Busca un jugador por cédula; devuelve null si no pertenece al equipo.
     */
    public Jugador buscarJugador(String cedula) {
        if (cedula == null) {
            return null;
        }
        String cedulaLimpia = cedula.trim();
        for (Jugador j : jugadores) {
            if (j.getCedula().equals(cedulaLimpia)) {
                return j;
            }
        }
        return null;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    /**
     * Devuelve una copia de la lista para no exponer la plantilla interna.
     */
    public List<Jugador> getJugadores() {
        return new ArrayList<Jugador>(jugadores);
    }

    public String getRutaEscudo() {
        return rutaEscudo;
    }

    /**
     * Asigna la ruta del escudo del equipo (cadena vacía si no tiene).
     */
    public void setRutaEscudo(String rutaEscudo) {
        this.rutaEscudo = (rutaEscudo == null) ? "" : rutaEscudo.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Equipo)) {
            return false;
        }
        Equipo otro = (Equipo) obj;
        return nombre.equalsIgnoreCase(otro.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return nombre;
    }
}
