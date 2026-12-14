package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Etapa genérica del torneo. Define lo que comparten la fase de grupos y la
 * eliminatoria (partidos, participantes y clasificados) y deja abstracto lo que
 * cada una hace distinto: cómo impacta un resultado y quiénes clasifican.
 */
public abstract class Fase implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected List<Partido> partidos;
    protected List<Equipo> equiposParticipantes;
    protected List<Equipo> equiposClasificados;

    /**
     * Crea la fase con listas vacías.
     */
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
     * Registra el marcador de un partido de esta fase y aplica sus efectos
     * (tabla de posiciones o avance de ronda, según la fase).
     */
    public abstract void registrarResultado(Partido p, int gl, int gv);

    /**
     * Calcula y devuelve los equipos que pasan a la siguiente etapa.
     */
    public abstract List<Equipo> definirClasificados();

    /**
     * Suma las actuaciones de un jugador en todos los partidos jugados de esta fase.
     * Devuelve una actuación en ceros si el jugador no participó.
     */
    public Actuacion obtenerEstadisticasJugador(Jugador j) {
        if (j == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        Actuacion total = new Actuacion(j, 0, 0, 0, 0);
        for (Partido p : partidos) {
            if (p.isJugado()) {
                for (Actuacion a : p.getActuaciones()) {
                    if (a.getJugador() == j) {
                        total.sumar(a);
                    }
                }
            }
        }
        return total;
    }

    /**
     * Indica si la fase tiene partidos y todos ya fueron jugados.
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

    /**
     * Verifica que el partido pertenezca a esta fase y que todavía no tenga marcador.
     * Así un resultado no se registra dos veces (ni se acumulan dos veces las actuaciones).
     */
    protected void validarPartidoPendiente(Partido p) {
        if (p == null) {
            throw new IllegalArgumentException("El partido no puede ser nulo.");
        }
        if (!partidos.contains(p)) {
            throw new IllegalArgumentException("El partido no pertenece a la fase " + nombre + ".");
        }
        if (p.isJugado()) {
            throw new IllegalArgumentException("El partido ya tiene un resultado registrado.");
        }
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve una copia de la lista de partidos (los objetos Partido son los mismos).
     */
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
        int jugados = 0;
        for (Partido p : partidos) {
            if (p.isJugado()) {
                jugados++;
            }
        }
        return nombre + " (" + jugados + "/" + partidos.size() + " partidos jugados)";
    }
}
