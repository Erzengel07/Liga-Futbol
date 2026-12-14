package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordina equipos, fases y consultas estadísticas del torneo de la Liga de Fútbol de Bolívar.
 */
public class Torneo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private ArrayList<Equipo> equiposRegistrados;
    private ArrayList<Fase> fases;
    private Equipo campeon;

    public Torneo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del torneo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.equiposRegistrados = new ArrayList<Equipo>();
        this.fases = new ArrayList<Fase>();
    }

    /**
     * Inscribe un equipo validando nombre único y evitando cédulas repetidas en todo el torneo.
     */
    public void registrarEquipo(Equipo e) {
        if (e == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (equiposRegistrados.contains(e)) {
            throw new IllegalArgumentException("Ya existe un equipo llamado " + e.getNombre() + ".");
        }
        for (Jugador j : e.getJugadores()) {
            if (existeCedula(j.getCedula())) {
                throw new IllegalArgumentException("La cédula " + j.getCedula() + " ya está inscrita en otro equipo.");
            }
        }
        equiposRegistrados.add(e);
    }

    /**
     * Agrega un jugador a un equipo inscrito validando unicidad global de cédula en el torneo.
     */
    public void registrarJugadorEnEquipo(Equipo equipo, Jugador jugador) {
        if (equipo == null || jugador == null) {
            throw new IllegalArgumentException("El equipo y el jugador son obligatorios.");
        }
        if (!equiposRegistrados.contains(equipo)) {
            throw new IllegalArgumentException("El equipo no está registrado en el torneo.");
        }
        if (existeCedula(jugador.getCedula())) {
            throw new IllegalArgumentException("Ya existe un jugador con la cédula " + jugador.getCedula() + " en el torneo.");
        }
        equipo.agregarJugador(jugador);
    }

    public boolean existeCedula(String cedula) {
        if (cedula == null) {
            return false;
        }
        for (Equipo eq : equiposRegistrados) {
            if (eq.buscarJugador(cedula) != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Busca un equipo inscrito por nombre sin distinguir mayúsculas; devuelve null si no existe.
     */
    public Equipo buscarEquipo(String nombre) {
        if (nombre == null) {
            return null;
        }
        String buscado = nombre.trim();
        for (Equipo e : equiposRegistrados) {
            if (e.getNombre().equalsIgnoreCase(buscado)) {
                return e;
            }
        }
        return null;
    }

    public void agregarFase(Fase f) {
        if (f == null) {
            throw new IllegalArgumentException("La fase no puede ser nula.");
        }
        for (Fase existente : fases) {
            if (existente.getNombre().equalsIgnoreCase(f.getNombre())) {
                throw new IllegalArgumentException("Ya existe una fase llamada " + f.getNombre() + ".");
            }
        }
        fases.add(f);
    }

    /**
     * Cierra la fase actual y genera la siguiente ronda eliminatoria, o corona al campeón tras la final.
     */
    public FaseEliminatoria avanzarSiguienteRondaEliminatoria() {
        if (fases.isEmpty()) {
            throw new IllegalStateException("No hay fases iniciadas en el torneo.");
        }
        Fase ultima = fases.get(fases.size() - 1);
        List<Equipo> clasificados = ultima.definirClasificados();

        if (ultima instanceof FaseGrupos) {
            List<Equipo> ordenLlaves = emparejarCrucesOctavos(clasificados);
            FaseEliminatoria octavos = new FaseEliminatoria(RondaEliminatoria.OCTAVOS);
            octavos.generarLlaves(ordenLlaves);
            agregarFase(octavos);
            return octavos;
        }

        if (ultima instanceof FaseEliminatoria) {
            FaseEliminatoria actual = (FaseEliminatoria) ultima;
            RondaEliminatoria siguiente = siguienteRonda(actual.getRonda());
            if (siguiente == null) {
                this.campeon = actual.getGanador();
                return null;
            }
            FaseEliminatoria nueva = new FaseEliminatoria(siguiente);
            nueva.generarLlaves(clasificados);
            agregarFase(nueva);
            return nueva;
        }

        throw new IllegalStateException("Tipo de fase no soportado para avanzar.");
    }

    /**
     * Reordena los 16 clasificados [G1_1, G1_2, G2_1, G2_2, ...] para evitar cruces del mismo grupo en octavos.
     */
    private List<Equipo> emparejarCrucesOctavos(List<Equipo> clasificados) {
        if (clasificados.size() != 16) {
            throw new IllegalStateException("Se esperan 16 clasificados para octavos de final.");
        }
        List<Equipo> orden = new ArrayList<Equipo>(16);
        for (int i = 0; i < 16; i += 4) {
            orden.add(clasificados.get(i));
            orden.add(clasificados.get(i + 3));
            orden.add(clasificados.get(i + 2));
            orden.add(clasificados.get(i + 1));
        }
        return orden;
    }

    private RondaEliminatoria siguienteRonda(RondaEliminatoria actual) {
        switch (actual) {
            case OCTAVOS:
                return RondaEliminatoria.CUARTOS;
            case CUARTOS:
                return RondaEliminatoria.SEMIFINAL;
            case SEMIFINAL:
                return RondaEliminatoria.FINAL;
            case FINAL:
                return null;
            default:
                return null;
        }
    }

    /**
     * Devuelve el goleador del torneo, o null si ningún jugador ha anotado todavía.
     */
    public Jugador obtenerGoleador() {
        Jugador mejor = null;
        for (Equipo eq : equiposRegistrados) {
            for (Jugador j : eq.getJugadores()) {
                if (j.getGolesTotales() <= 0) {
                    continue;
                }
                if (mejor == null || esMejorGoleador(j, mejor)) {
                    mejor = j;
                }
            }
        }
        return mejor;
    }

    private boolean esMejorGoleador(Jugador candidato, Jugador actual) {
        if (candidato.getGolesTotales() != actual.getGolesTotales()) {
            return candidato.getGolesTotales() > actual.getGolesTotales();
        }
        if (candidato.getAsistenciasTotales() != actual.getAsistenciasTotales()) {
            return candidato.getAsistenciasTotales() > actual.getAsistenciasTotales();
        }
        return candidato.getRojasTotales() < actual.getRojasTotales();
    }

    /**
     * Calcula la diferencia de gol de un equipo sumando todos los partidos jugados del torneo.
     */
    public int calcularDiferenciaGolEquipo(Equipo e) {
        if (e == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        int diferencia = 0;
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                if (!p.isJugado()) {
                    continue;
                }
                if (p.getEquipoLocal().equals(e)) {
                    diferencia += p.getGolLocal() - p.getGolVisitante();
                } else if (p.getEquipoVisitante().equals(e)) {
                    diferencia += p.getGolVisitante() - p.getGolLocal();
                }
            }
        }
        return diferencia;
    }

    /**
     * Calcula el equipo con mayor diferencia de gol sumando todos los partidos jugados del torneo.
     */
    public Equipo obtenerMejorDiferenciaGol() {
        Map<Equipo, int[]> balance = new LinkedHashMap<Equipo, int[]>();
        for (Equipo e : equiposRegistrados) {
            balance.put(e, new int[2]);
        }

        boolean hayPartidosJugados = false;
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                if (!p.isJugado()) {
                    continue;
                }
                hayPartidosJugados = true;
                acumularBalance(balance, p.getEquipoLocal(), p.getGolLocal(), p.getGolVisitante());
                acumularBalance(balance, p.getEquipoVisitante(), p.getGolVisitante(), p.getGolLocal());
            }
        }
        if (!hayPartidosJugados || balance.isEmpty()) {
            return null;
        }

        Equipo mejor = null;
        int mejorDg = Integer.MIN_VALUE;
        int mejorGf = Integer.MIN_VALUE;
        for (Map.Entry<Equipo, int[]> entry : balance.entrySet()) {
            int gf = entry.getValue()[0];
            int gc = entry.getValue()[1];
            int dg = gf - gc;
            Equipo eq = entry.getKey();
            if (mejor == null || dg > mejorDg || (dg == mejorDg && gf > mejorGf)
                    || (dg == mejorDg && gf == mejorGf && eq.getNombre().compareToIgnoreCase(mejor.getNombre()) < 0)) {
                mejor = eq;
                mejorDg = dg;
                mejorGf = gf;
            }
        }
        return mejor;
    }

    private void acumularBalance(Map<Equipo, int[]> balance, Equipo eq, int gf, int gc) {
        int[] stats = balance.get(eq);
        if (stats == null) {
            stats = new int[2];
            balance.put(eq, stats);
        }
        stats[0] += gf;
        stats[1] += gc;
    }

    /**
     * Devuelve los partidos jugados entre dos equipos específicos en cualquier fase del torneo.
     */
    public List<Partido> consultarHistorial(Equipo e1, Equipo e2) {
        if (e1 == null || e2 == null) {
            throw new IllegalArgumentException("Ambos equipos son obligatorios.");
        }
        if (e1.equals(e2)) {
            throw new IllegalArgumentException("Seleccione dos equipos distintos para consultar historial.");
        }
        List<Partido> historial = new ArrayList<Partido>();
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                if (!p.isJugado()) {
                    continue;
                }
                boolean directo = p.getEquipoLocal().equals(e1) && p.getEquipoVisitante().equals(e2);
                boolean inverso = p.getEquipoLocal().equals(e2) && p.getEquipoVisitante().equals(e1);
                if (directo || inverso) {
                    historial.add(p);
                }
            }
        }
        return historial;
    }

    /**
     * Devuelve el acumulado estadístico de un jugador dentro de una fase específica del torneo.
     */
    public Actuacion obtenerEstadisticasJugadorPorFase(Jugador j, Fase f) {
        if (j == null || f == null) {
            throw new IllegalArgumentException("El jugador y la fase son obligatorios.");
        }
        if (!fases.contains(f)) {
            throw new IllegalArgumentException("La fase no pertenece a este torneo.");
        }
        return f.obtenerEstadisticasJugador(j);
    }

    /**
     * Busca la fase que contiene un partido dado.
     */
    public Fase buscarFaseDePartido(Partido p) {
        if (p == null) {
            return null;
        }
        for (Fase f : fases) {
            if (f.getPartidos().contains(p)) {
                return f;
            }
        }
        return null;
    }

    public FaseGrupos getFaseGrupos() {
        for (Fase f : fases) {
            if (f instanceof FaseGrupos) {
                return (FaseGrupos) f;
            }
        }
        return null;
    }

    /**
     * Devuelve las rondas eliminatorias del torneo en orden cronológico.
     */
    public List<FaseEliminatoria> getFasesEliminatorias() {
        List<FaseEliminatoria> eliminatorias = new ArrayList<FaseEliminatoria>();
        for (Fase f : fases) {
            if (f instanceof FaseEliminatoria) {
                eliminatorias.add((FaseEliminatoria) f);
            }
        }
        return eliminatorias;
    }

    public FaseEliminatoria getFaseEliminatoria(RondaEliminatoria ronda) {
        for (Fase f : fases) {
            if (f instanceof FaseEliminatoria && ((FaseEliminatoria) f).getRonda() == ronda) {
                return (FaseEliminatoria) f;
            }
        }
        return null;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del torneo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public List<Equipo> getEquiposRegistrados() {
        return new ArrayList<Equipo>(equiposRegistrados);
    }

    public List<Fase> getFases() {
        return new ArrayList<Fase>(fases);
    }

    public Equipo getCampeon() {
        return campeon;
    }
}
