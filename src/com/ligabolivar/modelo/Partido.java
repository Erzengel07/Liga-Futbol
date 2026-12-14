package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Enfrentamiento entre dos equipos, con marcador, penaltis y actuaciones individuales.
 */
public class Partido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private Equipo equipoLocal;
    private Equipo equipoVisitante;
    private int golLocal;
    private int golVisitante;
    private int penaltisLocal;
    private int penaltisVisitante;
    private boolean jugado;
    private ArrayList<Actuacion> actuaciones;

    /**
     * Crea un partido pendiente entre dos equipos distintos.
     */
    public Partido(Equipo local, Equipo visitante) {
        if (local == null || visitante == null) {
            throw new IllegalArgumentException("Los equipos no pueden ser nulos.");
        }
        if (local.equals(visitante)) {
            throw new IllegalArgumentException("Un equipo no puede jugar contra sí mismo.");
        }
        this.id = UUID.randomUUID().toString();
        this.equipoLocal = local;
        this.equipoVisitante = visitante;
        this.actuaciones = new ArrayList<Actuacion>();
    }

    /**
     * Registra el marcador, reinicia penaltis previos y verifica coherencia con actuaciones ya cargadas.
     */
    public void registrarMarcador(int gl, int gv) {
        if (gl < 0 || gv < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos.");
        }
        if (sumGolesEquipo(true) > gl || sumGolesEquipo(false) > gv) {
            throw new IllegalStateException("El marcador nuevo es menor que los goles ya asignados en actuaciones.");
        }
        this.golLocal = gl;
        this.golVisitante = gv;
        this.penaltisLocal = 0;
        this.penaltisVisitante = 0;
        this.jugado = true;
    }

    /**
     * Registra la tanda de penaltis; solo aplica si el partido ya se jugó y quedó empatado.
     */
    public void registrarPenaltis(int pl, int pv) {
        if (!jugado) {
            throw new IllegalStateException("El partido aún no tiene marcador.");
        }
        if (!esEmpate()) {
            throw new IllegalStateException("Solo se definen penaltis si el partido terminó empatado.");
        }
        if (pl < 0 || pv < 0) {
            throw new IllegalArgumentException("Los penaltis no pueden ser negativos.");
        }
        if (pl == pv) {
            throw new IllegalArgumentException("La tanda de penaltis debe tener un ganador.");
        }
        this.penaltisLocal = pl;
        this.penaltisVisitante = pv;
    }

    /**
     * Agrega una actuación validando estado del partido, pertenencia, límites de tarjetas/goles y acumula en el jugador.
     */
    public void agregarActuacion(Actuacion a) {
        if (a == null) {
            throw new IllegalArgumentException("La actuación no puede ser nula.");
        }
        if (!jugado) {
            throw new IllegalStateException("No se pueden registrar actuaciones antes de jugar el partido.");
        }
        Jugador j = a.getJugador();
        boolean esLocal = equipoLocal.buscarJugador(j.getCedula()) != null;
        boolean esVisitante = equipoVisitante.buscarJugador(j.getCedula()) != null;
        if (!esLocal && !esVisitante) {
            throw new IllegalArgumentException("El jugador no pertenece a ninguno de los equipos del partido.");
        }
        for (Actuacion existente : actuaciones) {
            if (existente.getJugador().equals(j)) {
                throw new IllegalArgumentException("El jugador ya tiene una actuación registrada en este partido.");
            }
        }
        if (a.getAmarillas() > 2 || a.getRojas() > 1) {
            throw new IllegalArgumentException("Un jugador no puede exceder 2 amarillas o 1 roja por partido.");
        }
        int golesAcumuladosEquipo = sumGolesEquipo(esLocal);
        int limiteEquipo = esLocal ? golLocal : golVisitante;
        if (golesAcumuladosEquipo + a.getGoles() > limiteEquipo) {
            throw new IllegalArgumentException("Los goles de las actuaciones superan el marcador del equipo.");
        }

        actuaciones.add(a);
        j.acumularActuacion(a);
    }

    /**
     * Reemplaza la actuación de un jugador en este partido manteniendo sincronizados sus totales.
     */
    public void reemplazarActuacion(Actuacion nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La actuación no puede ser nula.");
        }
        Actuacion previa = buscarActuacion(nueva.getJugador());
        if (previa == null) {
            agregarActuacion(nueva);
            return;
        }
        actuaciones.remove(previa);
        previa.getJugador().descontarActuacion(previa);
        try {
            agregarActuacion(nueva);
        } catch (RuntimeException ex) {
            actuaciones.add(previa);
            previa.getJugador().acumularActuacion(previa);
            throw ex;
        }
    }

    /**
     * Elimina la actuación de un jugador en este partido y revierte sus totales.
     */
    public boolean eliminarActuacion(Jugador j) {
        Actuacion previa = buscarActuacion(j);
        if (previa == null) {
            return false;
        }
        actuaciones.remove(previa);
        j.descontarActuacion(previa);
        return true;
    }

    private Actuacion buscarActuacion(Jugador j) {
        if (j == null) {
            return null;
        }
        for (Actuacion a : actuaciones) {
            if (a.getJugador().equals(j)) {
                return a;
            }
        }
        return null;
    }

    private int sumGolesEquipo(boolean local) {
        int total = 0;
        Equipo equipo = local ? equipoLocal : equipoVisitante;
        for (Actuacion act : actuaciones) {
            if (equipo.buscarJugador(act.getJugador().getCedula()) != null) {
                total += act.getGoles();
            }
        }
        return total;
    }

    /**
     * Devuelve el ganador, o null si el partido no se ha jugado o terminó empatado sin penaltis.
     */
    public Equipo obtenerGanador() {
        if (!jugado) {
            return null;
        }
        if (golLocal > golVisitante) {
            return equipoLocal;
        }
        if (golVisitante > golLocal) {
            return equipoVisitante;
        }
        if (penaltisLocal > penaltisVisitante) {
            return equipoLocal;
        }
        if (penaltisVisitante > penaltisLocal) {
            return equipoVisitante;
        }
        return null;
    }

    /**
     * Indica si el partido ya se jugó y el marcador es igualado.
     */
    public boolean esEmpate() {
        return jugado && golLocal == golVisitante;
    }

    public String getId() {
        return id;
    }

    public Equipo getEquipoLocal() {
        return equipoLocal;
    }

    public Equipo getEquipoVisitante() {
        return equipoVisitante;
    }

    public int getGolLocal() {
        return golLocal;
    }

    public int getGolVisitante() {
        return golVisitante;
    }

    public int getPenaltisLocal() {
        return penaltisLocal;
    }

    public int getPenaltisVisitante() {
        return penaltisVisitante;
    }

    public boolean isJugado() {
        return jugado;
    }

    /**
     * Devuelve una copia de la lista de actuaciones.
     */
    public List<Actuacion> getActuaciones() {
        return new ArrayList<Actuacion>(actuaciones);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Partido)) {
            return false;
        }
        Partido otro = (Partido) obj;
        return Objects.equals(id, otro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        if (!jugado) {
            return equipoLocal.getNombre() + " vs " + equipoVisitante.getNombre() + " (pendiente)";
        }
        String base = equipoLocal.getNombre() + " " + golLocal + " - " + golVisitante + " " + equipoVisitante.getNombre();
        if (esEmpate() && (penaltisLocal > 0 || penaltisVisitante > 0)) {
            return base + " (pen. " + penaltisLocal + "-" + penaltisVisitante + ")";
        }
        return base;
    }
}
