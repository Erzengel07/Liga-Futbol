package com.ligabolivar.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Una ronda de eliminación directa (octavos, cuartos, semifinal o final).
 * El ganador de cada llave avanza; si hay empate se define por penaltis.
 */
public class FaseEliminatoria extends Fase {

    private static final long serialVersionUID = 1L;

    private RondaEliminatoria ronda;
    private Equipo ganador;

    /**
     * Crea la fase para una ronda; su nombre se toma de la ronda.
     */
    public FaseEliminatoria(RondaEliminatoria ronda) {
        super(nombreDeRonda(ronda));
        this.ronda = ronda;
    }

    /**
     * Arma las llaves emparejando al primero con el último, el segundo con el penúltimo, etc.
     * Con la lista de la fase de grupos (1A, 2A, 1B, 2B...) esto evita que dos equipos
     * del mismo grupo se crucen en octavos.
     */
    public void generarLlaves(List<Equipo> equipos) {
        if (equipos == null) {
            throw new IllegalArgumentException("La lista de equipos no puede ser nula.");
        }
        if (!partidos.isEmpty()) {
            throw new IllegalArgumentException("Las llaves de " + nombre + " ya fueron generadas.");
        }
        int esperados = equiposEsperados();
        if (equipos.size() != esperados) {
            throw new IllegalArgumentException(nombre + " necesita " + esperados
                    + " equipos y se recibieron " + equipos.size() + ".");
        }
        for (int i = 0; i < equipos.size(); i++) {
            Equipo e = equipos.get(i);
            if (e == null) {
                throw new IllegalArgumentException("La lista contiene un equipo nulo.");
            }
            for (int k = i + 1; k < equipos.size(); k++) {
                if (equipos.get(k) == e) {
                    throw new IllegalArgumentException("El equipo " + e.getNombre() + " está repetido.");
                }
            }
        }
        int n = equipos.size();
        for (int i = 0; i < n / 2; i++) {
            partidos.add(new Partido(equipos.get(i), equipos.get(n - 1 - i)));
        }
        equiposParticipantes = new ArrayList<Equipo>(equipos);
    }

    /**
     * Registra el marcador de una llave y acumula las actuaciones de los jugadores
     * (una sola vez). Si hay empate, el partido queda a la espera de resolverEmpatePenaltis().
     */
    @Override
    public void registrarResultado(Partido p, int gl, int gv) {
        validarPartidoPendiente(p);
        p.registrarMarcador(gl, gv);
        for (Actuacion actuacion : p.getActuaciones()) {
            Jugador jugador = actuacion.getJugador();
            jugador.acumularActuacion(actuacion);
        }
        if (ronda == RondaEliminatoria.FINAL && !p.esEmpate()) {
            this.ganador = p.obtenerGanador();
        }
    }

    /**
     * Define por penaltis una llave que terminó empatada y devuelve el equipo que avanza.
     * Si la ronda es la FINAL, ese equipo queda como ganador de la fase.
     */
    public Equipo resolverEmpatePenaltis(Partido p, int pl, int pv) {
        if (p == null) {
            throw new IllegalArgumentException("El partido no puede ser nulo.");
        }
        if (!partidos.contains(p)) {
            throw new IllegalArgumentException("El partido no pertenece a " + nombre + ".");
        }
        if (!p.esEmpate()) {
            throw new IllegalArgumentException("Solo se definen penaltis en un partido jugado y empatado.");
        }
        if (p.obtenerGanador() != null) {
            throw new IllegalArgumentException("Los penaltis de este partido ya fueron registrados.");
        }
        p.registrarPenaltis(pl, pv);
        Equipo equipoQueAvanza = p.obtenerGanador();
        if (ronda == RondaEliminatoria.FINAL) {
            this.ganador = equipoQueAvanza;
        }
        return equipoQueAvanza;
    }

    /**
     * La ronda está completa cuando todas las llaves se jugaron y tienen ganador
     * (los empates ya se definieron por penaltis).
     */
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

    /**
     * Devuelve los ganadores de cada llave en el orden de las llaves.
     * En la FINAL la lista tiene un solo equipo: el campeón.
     */
    @Override
    public List<Equipo> definirClasificados() {
        if (!estaCompleta()) {
            throw new IllegalArgumentException("Hay llaves de " + nombre + " sin ganador definido.");
        }
        equiposClasificados.clear();
        for (Partido p : partidos) {
            equiposClasificados.add(p.obtenerGanador());
        }
        if (ronda == RondaEliminatoria.FINAL) {
            this.ganador = equiposClasificados.get(0);
        }
        return new ArrayList<Equipo>(equiposClasificados);
    }

    /**
     * Cantidad de equipos que debe recibir cada ronda.
     */
    private int equiposEsperados() {
        switch (ronda) {
            case OCTAVOS:
                return 16;
            case CUARTOS:
                return 8;
            case SEMIFINAL:
                return 4;
            default:
                return 2;
        }
    }

    /**
     * Nombre legible de la ronda; es static porque se usa antes de llamar a super().
     */
    private static String nombreDeRonda(RondaEliminatoria ronda) {
        if (ronda == null) {
            throw new IllegalArgumentException("La ronda no puede ser nula.");
        }
        switch (ronda) {
            case OCTAVOS:
                return "Octavos de final";
            case CUARTOS:
                return "Cuartos de final";
            case SEMIFINAL:
                return "Semifinal";
            default:
                return "Final";
        }
    }

    public RondaEliminatoria getRonda() {
        return ronda;
    }

    /**
     * Ganador de la fase; solo tiene valor en la FINAL una vez definido el partido.
     */
    public Equipo getGanador() {
        return ganador;
    }

    @Override
    public String toString() {
        if (ganador != null) {
            return super.toString() + " - Campeón: " + ganador.getNombre();
        }
        return super.toString();
    }
}
