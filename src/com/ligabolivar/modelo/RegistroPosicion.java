package com.ligabolivar.modelo;

import java.io.Serializable;

/**
 * Fila de la tabla de posiciones de un equipo dentro de un grupo.
 */
public class RegistroPosicion implements Serializable {

    private static final long serialVersionUID = 1L;

    private Equipo equipo;
    private int puntos;
    private int partidosJugados;
    private int victorias;
    private int empates;
    private int derrotas;
    private int golesFavor;
    private int golesContra;
    private int diferenciaGol;

    /**
     * Crea el registro en ceros para un equipo.
     */
    public RegistroPosicion(Equipo equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        this.equipo = equipo;
    }

    /**
     * Actualiza las estadísticas con un resultado: 3 puntos por victoria, 1 por empate, 0 por derrota.
     */
    public void registrarResultado(int gf, int gc) {
        if (gf < 0 || gc < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos.");
        }
        partidosJugados++;
        golesFavor += gf;
        golesContra += gc;
        diferenciaGol = golesFavor - golesContra;
        if (gf > gc) {
            victorias++;
            puntos += 3;
        } else if (gf == gc) {
            empates++;
            puntos += 1;
        } else {
            derrotas++;
        }
    }

    /**
     * Reinicia todos los contadores a cero para permitir el recálculo completo de la tabla.
     */
    public void reiniciar() {
        this.puntos = 0;
        this.partidosJugados = 0;
        this.victorias = 0;
        this.empates = 0;
        this.derrotas = 0;
        this.golesFavor = 0;
        this.golesContra = 0;
        this.diferenciaGol = 0;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getPartidosJugados() {
        return partidosJugados;
    }

    public int getVictorias() {
        return victorias;
    }

    public int getEmpates() {
        return empates;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public int getGolesFavor() {
        return golesFavor;
    }

    public int getGolesContra() {
        return golesContra;
    }

    public int getDiferenciaGol() {
        return diferenciaGol;
    }

    @Override
    public String toString() {
        return equipo.getNombre() + " PJ:" + partidosJugados + " Pts:" + puntos + " DG:" + diferenciaGol;
    }
}
