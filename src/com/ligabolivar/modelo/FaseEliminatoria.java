package com.ligabolivar.modelo;

import java.util.List;

/**
 * Ronda de eliminación directa; todo partido empatado requiere definición por penaltis para avanzar.
 */
public class FaseEliminatoria extends Fase {

    private static final long serialVersionUID = 1L;

    private RondaEliminatoria ronda;
    private Equipo ganador;

    public FaseEliminatoria(RondaEliminatoria ronda) {
        super(nombreDeRonda(ronda));
        this.ronda = ronda;
    }

    private static String nombreDeRonda(RondaEliminatoria ronda) {
        if (ronda == null) {
            throw new IllegalArgumentException("La ronda eliminatoria no puede ser nula.");
        }
        switch (ronda) {
            case OCTAVOS:
                return "Octavos de Final";
            case CUARTOS:
                return "Cuartos de Final";
            case SEMIFINAL:
                return "Semifinal";
            case FINAL:
                return "Final";
            default:
                return ronda.name();
        }
    }

    /**
     * Devuelve la cantidad exacta de equipos esperada para iniciar esta ronda.
     */
    public static int equiposRequeridos(RondaEliminatoria ronda) {
        if (ronda == null) {
            throw new IllegalArgumentException("La ronda no puede ser nula.");
        }
        switch (ronda) {
            case OCTAVOS:
                return 16;
            case CUARTOS:
                return 8;
            case SEMIFINAL:
                return 4;
            case FINAL:
                return 2;
            default:
                throw new IllegalArgumentException("Ronda no soportada: " + ronda);
        }
    }

    /**
     * Empareja los equipos clasificados de dos en dos para construir las llaves de la ronda.
     */
    public void generarLlaves(List<Equipo> equipos) {
        if (!partidos.isEmpty()) {
            throw new IllegalStateException("Las llaves de " + nombre + " ya fueron generadas.");
        }
        int requeridos = equiposRequeridos(ronda);
        if (equipos == null || equipos.size() != requeridos) {
            throw new IllegalArgumentException(nombre + " requiere exactamente " + requeridos + " equipos.");
        }
        equiposParticipantes.clear();
        for (Equipo e : equipos) {
            if (e == null || equiposParticipantes.contains(e)) {
                throw new IllegalArgumentException("Lista de equipos inválida o con duplicados.");
            }
            equiposParticipantes.add(e);
        }
        for (int i = 0; i < equiposParticipantes.size(); i += 2) {
            partidos.add(new Partido(equiposParticipantes.get(i), equiposParticipantes.get(i + 1)));
        }
    }

    @Override
    public void registrarResultado(Partido p, int gl, int gv) {
        if (p == null || !partidos.contains(p)) {
            throw new IllegalArgumentException("El partido no pertenece a " + nombre + ".");
        }
        p.registrarMarcador(gl, gv);
        if (ronda == RondaEliminatoria.FINAL) {
            this.ganador = p.obtenerGanador();
        }
    }

    /**
     * Define el ganador de un partido empatado mediante tanda de penaltis.
     */
    public Equipo resolverEmpatePenaltis(Partido p, int pl, int pv) {
        if (p == null || !partidos.contains(p)) {
            throw new IllegalArgumentException("El partido no pertenece a " + nombre + ".");
        }
        p.registrarPenaltis(pl, pv);
        Equipo vencedor = p.obtenerGanador();
        if (ronda == RondaEliminatoria.FINAL) {
            this.ganador = vencedor;
        }
        return vencedor;
    }

    @Override
    public boolean estaCompleta() {
        if (!super.estaCompleta()) {
            return false;
        }
        for (Partido p : partidos) {
            if (p.obtenerGanador() == null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<Equipo> definirClasificados() {
        if (!estaCompleta()) {
            throw new IllegalStateException("Hay llaves en " + nombre + " pendientes de resultado o de penaltis.");
        }
        equiposClasificados.clear();
        for (Partido p : partidos) {
            equiposClasificados.add(p.obtenerGanador());
        }
        if (ronda == RondaEliminatoria.FINAL && equiposClasificados.size() == 1) {
            this.ganador = equiposClasificados.get(0);
        }
        return getEquiposClasificados();
    }

    public RondaEliminatoria getRonda() {
        return ronda;
    }

    public Equipo getGanador() {
        return ganador;
    }
}
