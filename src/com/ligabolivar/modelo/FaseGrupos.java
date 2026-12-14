package com.ligabolivar.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Fase inicial del torneo: hasta 8 grupos que juegan todos contra todos.
 * Cada resultado actualiza la tabla del grupo y clasifican los 2 mejores de cada uno.
 */
public class FaseGrupos extends Fase {

    private static final long serialVersionUID = 1L;

    /** Máximo de grupos que define el reglamento de la liga. */
    public static final int MAX_GRUPOS = 8;

    private List<Grupo> grupos;

    /**
     * Crea la fase de grupos sin grupos asignados.
     */
    public FaseGrupos(String nombre) {
        super(nombre);
        this.grupos = new ArrayList<Grupo>();
    }

    /**
     * Agrega un grupo a la fase; máximo 8 y sin repetir grupo ni nombre.
     */
    public void agregarGrupo(Grupo g) {
        if (g == null) {
            throw new IllegalArgumentException("El grupo no puede ser nulo.");
        }
        if (grupos.size() >= MAX_GRUPOS) {
            throw new IllegalArgumentException("La fase de grupos admite máximo " + MAX_GRUPOS + " grupos.");
        }
        if (buscarGrupoPorNombre(g.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe un grupo con el nombre " + g.getNombre() + ".");
        }
        grupos.add(g);
    }

    /**
     * Genera todos los partidos de la fase usando Grupo.generarPartidos() en cada grupo
     * y actualiza la lista de equipos participantes. Solo se puede hacer antes de jugar.
     */
    public void generarFixture() {
        if (grupos.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un grupo antes de generar el fixture.");
        }
        for (Partido p : partidos) {
            if (p.isJugado()) {
                throw new IllegalArgumentException("No se puede regenerar el fixture: ya hay partidos jugados.");
            }
        }
        List<Equipo> participantes = new ArrayList<Equipo>();
        for (Grupo g : grupos) {
            if (g.getEquipos().size() < 2) {
                throw new IllegalArgumentException("El " + g + " necesita al menos 2 equipos.");
            }
            for (Equipo e : g.getEquipos()) {
                if (participantes.contains(e)) {
                    throw new IllegalArgumentException("El equipo " + e.getNombre() + " está en más de un grupo.");
                }
                participantes.add(e);
            }
        }
        partidos.clear();
        for (Grupo g : grupos) {
            partidos.addAll(g.generarPartidos());
        }
        equiposParticipantes = participantes;
        equiposClasificados.clear();
    }

    /**
     * Registra el marcador, actualiza la tabla del grupo del partido y acumula
     * las actuaciones en cada jugador (una sola vez, al confirmar el partido).
     */
    @Override
    public void registrarResultado(Partido p, int gl, int gv) {
        validarPartidoPendiente(p);
        Grupo grupo = buscarGrupoDePartido(p);
        if (grupo == null) {
            throw new IllegalArgumentException("Los equipos del partido no pertenecen a un mismo grupo.");
        }
        p.registrarMarcador(gl, gv);
        grupo.actualizarTabla(p);
        for (Actuacion actuacion : p.getActuaciones()) {
            Jugador jugador = actuacion.getJugador();
            jugador.acumularActuacion(actuacion);
        }
    }

    /**
     * Toma los 2 mejores de cada grupo. Exige que todos los partidos estén jugados.
     * El orden resultante es 1A, 2A, 1B, 2B... y lo usa la eliminatoria para armar los cruces.
     */
    @Override
    public List<Equipo> definirClasificados() {
        if (!estaCompleta()) {
            throw new IllegalArgumentException("Aún hay partidos pendientes en la fase de grupos.");
        }
        equiposClasificados.clear();
        for (Grupo g : grupos) {
            equiposClasificados.addAll(g.obtenerClasificados());
        }
        return new ArrayList<Equipo>(equiposClasificados);
    }

    /**
     * Busca un grupo por nombre sin distinguir mayúsculas; devuelve null si no existe.
     */
    public Grupo buscarGrupoPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (Grupo g : grupos) {
            if (g.getNombre().equalsIgnoreCase(nombre.trim())) {
                return g;
            }
        }
        return null;
    }

    /**
     * Devuelve el grupo que contiene a los dos equipos del partido, o null.
     */
    private Grupo buscarGrupoDePartido(Partido p) {
        for (Grupo g : grupos) {
            List<Equipo> equipos = g.getEquipos();
            if (equipos.contains(p.getEquipoLocal()) && equipos.contains(p.getEquipoVisitante())) {
                return g;
            }
        }
        return null;
    }

    public List<Grupo> getGrupos() {
        return new ArrayList<Grupo>(grupos);
    }

    @Override
    public String toString() {
        return super.toString() + " - " + grupos.size() + " grupos";
    }
}
