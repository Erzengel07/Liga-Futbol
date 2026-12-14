package com.ligabolivar.modelo;

import java.io.Serializable;

/**
 * Registro de lo que hizo un jugador en un partido: goles, asistencias y tarjetas.
 */
public class Actuacion implements Serializable {

    private static final long serialVersionUID = 1L;

    private Jugador jugador;
    private int goles;
    private int asistencias;
    private int amarillas;
    private int rojas;

    /**
     * Crea una actuación validando que ningún valor sea negativo.
     */
    public Actuacion(Jugador jugador, int goles, int asistencias, int amarillas, int rojas) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        if (goles < 0 || asistencias < 0 || amarillas < 0 || rojas < 0) {
            throw new IllegalArgumentException("Los valores de la actuación no pueden ser negativos.");
        }
        this.jugador = jugador;
        this.goles = goles;
        this.asistencias = asistencias;
        this.amarillas = amarillas;
        this.rojas = rojas;
    }

    /**
     * Suma sobre esta actuación los valores de otra del mismo jugador (útil para acumulados por fase).
     */
    public void sumar(Actuacion otra) {
        if (otra == null) {
            throw new IllegalArgumentException("La actuación a sumar no puede ser nula.");
        }
        if (!this.jugador.equals(otra.jugador)) {
            throw new IllegalArgumentException("No se pueden sumar actuaciones de jugadores distintos.");
        }
        this.goles += otra.goles;
        this.asistencias += otra.asistencias;
        this.amarillas += otra.amarillas;
        this.rojas += otra.rojas;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public int getGoles() {
        return goles;
    }

    public int getAsistencias() {
        return asistencias;
    }

    public int getAmarillas() {
        return amarillas;
    }

    public int getRojas() {
        return rojas;
    }

    @Override
    public String toString() {
        return jugador.getNombre() + " - Goles: " + goles + ", Asistencias: " + asistencias
                + ", Amarillas: " + amarillas + ", Rojas: " + rojas;
    }
}
