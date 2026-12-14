package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordina el campeonato completo: equipos inscritos, fases en orden
 * (grupos y luego cada ronda eliminatoria), campeón y consultas generales.
 */
public class Torneo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private List<Equipo> equiposRegistrados;
    private List<Fase> fases;
    private Equipo campeon;

    /**
     * Crea un torneo sin equipos ni fases.
     */
    public Torneo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del torneo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.equiposRegistrados = new ArrayList<Equipo>();
        this.fases = new ArrayList<Fase>();
    }

    /**
     * Inscribe un equipo. No se aceptan nombres repetidos ni inscripciones
     * después de que el torneo ya empezó.
     */
    public void registrarEquipo(Equipo e) {
        if (e == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (!fases.isEmpty()) {
            throw new IllegalArgumentException("No se pueden inscribir equipos con el torneo ya iniciado.");
        }
        if (buscarEquipo(e.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe un equipo llamado " + e.getNombre() + ".");
        }
        equiposRegistrados.add(e);
    }

    /**
     * Agrega una fase al final del torneo. Solo puede haber una fase de grupos,
     * y una fase nueva solo entra si la anterior ya está completa.
     */
    public void agregarFase(Fase f) {
        if (f == null) {
            throw new IllegalArgumentException("La fase no puede ser nula.");
        }
        if (fases.contains(f)) {
            throw new IllegalArgumentException("La fase ya fue agregada al torneo.");
        }
        if (f instanceof FaseGrupos && getFaseGrupos() != null) {
            throw new IllegalArgumentException("El torneo ya tiene una fase de grupos.");
        }
        if (!fases.isEmpty()) {
            Fase anterior = fases.get(fases.size() - 1);
            if (!anterior.estaCompleta()) {
                throw new IllegalArgumentException("La fase " + anterior.getNombre() + " aún no ha terminado.");
            }
        }
        fases.add(f);
    }

    /**
     * Crea la fase de grupos repartiendo los equipos inscritos en 8 grupos (A-H)
     * en orden de inscripción (equipo 1 al A, 2 al B, ... 9 al A otra vez)
     * y genera su fixture. Requiere al menos 16 equipos (2 por grupo).
     */
    public FaseGrupos iniciarFaseGrupos() {
        if (getFaseGrupos() != null) {
            throw new IllegalArgumentException("La fase de grupos ya fue iniciada.");
        }
        int minimo = FaseGrupos.MAX_GRUPOS * 2;
        if (equiposRegistrados.size() < minimo) {
            throw new IllegalArgumentException("Se necesitan al menos " + minimo
                    + " equipos inscritos y hay " + equiposRegistrados.size() + ".");
        }
        FaseGrupos faseGrupos = new FaseGrupos("Fase de grupos");
        String letras = "ABCDEFGH";
        for (int i = 0; i < FaseGrupos.MAX_GRUPOS; i++) {
            faseGrupos.agregarGrupo(new Grupo(String.valueOf(letras.charAt(i))));
        }
        List<Grupo> grupos = faseGrupos.getGrupos();
        for (int i = 0; i < equiposRegistrados.size(); i++) {
            grupos.get(i % FaseGrupos.MAX_GRUPOS).agregarEquipo(equiposRegistrados.get(i));
        }
        faseGrupos.generarFixture();
        agregarFase(faseGrupos);
        return faseGrupos;
    }

    /**
     * Cierra la fase de grupos y crea los octavos de final con los 16 clasificados.
     */
    public FaseEliminatoria iniciarFaseEliminatoria() {
        FaseGrupos faseGrupos = getFaseGrupos();
        if (faseGrupos == null) {
            throw new IllegalArgumentException("Primero debe iniciarse la fase de grupos.");
        }
        if (!getFasesEliminatorias().isEmpty()) {
            throw new IllegalArgumentException("La fase eliminatoria ya fue iniciada.");
        }
        List<Equipo> clasificados = faseGrupos.definirClasificados();
        FaseEliminatoria octavos = new FaseEliminatoria(RondaEliminatoria.OCTAVOS);
        octavos.generarLlaves(clasificados);
        agregarFase(octavos);
        return octavos;
    }

    /**
     * Cierra la ronda eliminatoria actual. Si era la FINAL asigna el campeón y
     * devuelve null; si no, crea y devuelve la siguiente ronda con los ganadores.
     */
    public FaseEliminatoria avanzarSiguienteRonda() {
        if (fases.isEmpty() || !(fases.get(fases.size() - 1) instanceof FaseEliminatoria)) {
            throw new IllegalArgumentException("No hay una ronda eliminatoria en curso.");
        }
        if (campeon != null) {
            throw new IllegalArgumentException("El torneo ya terminó. Campeón: " + campeon.getNombre() + ".");
        }
        FaseEliminatoria actual = (FaseEliminatoria) fases.get(fases.size() - 1);
        List<Equipo> ganadores = actual.definirClasificados();
        if (actual.getRonda() == RondaEliminatoria.FINAL) {
            campeon = actual.getGanador();
            return null;
        }
        FaseEliminatoria siguiente = new FaseEliminatoria(siguienteRonda(actual.getRonda()));
        siguiente.generarLlaves(ganadores);
        agregarFase(siguiente);
        return siguiente;
    }

    /**
     * Jugador con más goles en todo el torneo. Ante empate gana el primero
     * encontrado (orden de inscripción). Devuelve null si nadie ha marcado.
     */
    public Jugador obtenerGoleador() {
        Jugador goleador = null;
        int maxGoles = 0;
        for (Equipo e : equiposRegistrados) {
            for (Jugador j : e.getJugadores()) {
                if (j.getGolesTotales() > maxGoles) {
                    maxGoles = j.getGolesTotales();
                    goleador = j;
                }
            }
        }
        return goleador;
    }

    /**
     * Equipo con mayor diferencia de gol en todos los partidos jugados del torneo.
     * Solo cuenta equipos que ya jugaron; devuelve null si no hay partidos jugados.
     */
    public Equipo obtenerMejorDiferenciaGol() {
        Equipo mejor = null;
        int mejorDiferencia = 0;
        for (Equipo e : equiposRegistrados) {
            if (jugoAlgunPartido(e)) {
                int diferencia = calcularDiferenciaGolEquipo(e);
                if (mejor == null || diferencia > mejorDiferencia) {
                    mejor = e;
                    mejorDiferencia = diferencia;
                }
            }
        }
        return mejor;
    }

    /**
     * Partidos jugados entre dos equipos, sin importar quién fue local,
     * en el orden de las fases (grupos primero, luego eliminatorias).
     */
    public List<Partido> consultarHistorial(Equipo e1, Equipo e2) {
        if (e1 == null || e2 == null) {
            throw new IllegalArgumentException("Debe indicar los dos equipos.");
        }
        if (e1 == e2) {
            throw new IllegalArgumentException("Debe elegir dos equipos distintos.");
        }
        List<Partido> historial = new ArrayList<Partido>();
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                boolean mismoCruce = p.getEquipoLocal() == e1 && p.getEquipoVisitante() == e2;
                boolean cruceInverso = p.getEquipoLocal() == e2 && p.getEquipoVisitante() == e1;
                if (p.isJugado() && (mismoCruce || cruceInverso)) {
                    historial.add(p);
                }
            }
        }
        return historial;
    }

    /**
     * Acumulado de goles, asistencias y tarjetas de un jugador en una fase del torneo.
     */
    public Actuacion obtenerEstadisticasJugadorPorFase(Jugador j, Fase f) {
        if (f == null) {
            throw new IllegalArgumentException("La fase no puede ser nula.");
        }
        if (!fases.contains(f)) {
            throw new IllegalArgumentException("La fase no pertenece a este torneo.");
        }
        return f.obtenerEstadisticasJugador(j);
    }

    /**
     * Busca un equipo inscrito por nombre sin distinguir mayúsculas; null si no existe.
     */
    public Equipo buscarEquipo(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (Equipo e : equiposRegistrados) {
            if (e.getNombre().equalsIgnoreCase(nombre.trim())) {
                return e;
            }
        }
        return null;
    }

    /**
     * Goles a favor menos goles en contra del equipo en todos los partidos jugados.
     * Los penaltis no cuentan como goles.
     */
    public int calcularDiferenciaGolEquipo(Equipo e) {
        if (e == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        int diferencia = 0;
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                if (p.isJugado()) {
                    if (p.getEquipoLocal() == e) {
                        diferencia += p.getGolLocal() - p.getGolVisitante();
                    } else if (p.getEquipoVisitante() == e) {
                        diferencia += p.getGolVisitante() - p.getGolLocal();
                    }
                }
            }
        }
        return diferencia;
    }

    /**
     * Devuelve la fase de grupos del torneo, o null si aún no existe.
     */
    public FaseGrupos getFaseGrupos() {
        for (Fase f : fases) {
            if (f instanceof FaseGrupos) {
                return (FaseGrupos) f;
            }
        }
        return null;
    }

    /**
     * Devuelve las rondas eliminatorias en el orden en que se jugaron.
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

    /**
     * Indica si el equipo tiene al menos un partido jugado en el torneo.
     */
    private boolean jugoAlgunPartido(Equipo e) {
        for (Fase f : fases) {
            for (Partido p : f.getPartidos()) {
                if (p.isJugado() && (p.getEquipoLocal() == e || p.getEquipoVisitante() == e)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Ronda que sigue a la indicada (la FINAL no tiene siguiente).
     */
    private RondaEliminatoria siguienteRonda(RondaEliminatoria ronda) {
        switch (ronda) {
            case OCTAVOS:
                return RondaEliminatoria.CUARTOS;
            case CUARTOS:
                return RondaEliminatoria.SEMIFINAL;
            case SEMIFINAL:
                return RondaEliminatoria.FINAL;
            default:
                throw new IllegalArgumentException("La final no tiene ronda siguiente.");
        }
    }

    public String getNombre() {
        return nombre;
    }

    public List<Equipo> getEquiposRegistrados() {
        return new ArrayList<Equipo>(equiposRegistrados);
    }

    public List<Fase> getFases() {
        return new ArrayList<Fase>(fases);
    }

    /**
     * Campeón del torneo; es null hasta cerrar la final con avanzarSiguienteRonda().
     */
    public Equipo getCampeon() {
        return campeon;
    }

    @Override
    public String toString() {
        String texto = nombre + " - " + equiposRegistrados.size() + " equipos, " + fases.size() + " fases";
        if (campeon != null) {
            texto += " - Campeón: " + campeon.getNombre();
        }
        return texto;
    }
}
