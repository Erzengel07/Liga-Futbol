package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrato base para las etapas del torneo; cada subclase procesa los resultados según sus reglas.
 */
public abstract class Fase implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected ArrayList<Partido> partidos;
    protected ArrayList<Equipo> equiposParticipantes;
    protected ArrayList<Equipo> equiposClasificados;

    public Fase(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la fase no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.partidos = new ArrayList<Partido>();
        this.equiposParticipantes = new ArrayList<Equipo>();
        this.equiposClasificados = new ArrayList<Equipo>();
    }

    /**
     * Registra el marcador de un partido y aplica el efecto propio de la fase.
     */
    public abstract void registrarResultado(Partido p, int gl, int gv);

    /**
     * Evalúa los resultados de la fase y determina los equipos que avanzan.
     */
    public abstract List<Equipo> definirClasificados();

    /**
     * Acumula goles, asistencias y tarjetas de un jugador en todos los partidos jugados de esta fase.
     */
    public Actuacion obtenerEstadisticasJugador(Jugador j) {
        if (j == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        Actuacion acumulado = new Actuacion(j, 0, 0, 0, 0);
        for (Partido p : partidos) {
            if (!p.isJugado()) {
                continue;
            }
            for (Actuacion a : p.getActuaciones()) {
                if (a.getJugador().equals(j)) {
                    acumulado.sumar(a);
                }
            }
        }
        return acumulado;
    }

    /**
     * Indica si la fase tiene partidos generados y todos ya cuentan con marcador.
     */
    public boolean estaCompleta() {
        if (partidos.isEmpty()) {
            return false;
        }
        for (Partido p : partidos) {
            if (!p.isJugado()) {
                return false;
            }
        }
        return true;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Partido> getPartidos() {
        return new ArrayList<Partido>(partidos);
    }

    public List<Equipo> getEquiposParticipantes() {
        return new ArrayList<Equipo>(equiposParticipantes);
    }

    public List<Equipo> getEquiposClasificados() {
        return new ArrayList<Equipo>(equiposClasificados);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
