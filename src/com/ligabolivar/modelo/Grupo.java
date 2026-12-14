package com.ligabolivar.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Grupo de la fase inicial: equipos participantes y su tabla de posiciones.
 */
public class Grupo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private ArrayList<Equipo> equipos;
    private ArrayList<RegistroPosicion> tablaPosiciones;
    private ArrayList<Partido> partidosContabilizados;

    /**
     * Crea un grupo vacío.
     */
    public Grupo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del grupo no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.equipos = new ArrayList<Equipo>();
        this.tablaPosiciones = new ArrayList<RegistroPosicion>();
        this.partidosContabilizados = new ArrayList<Partido>();
    }

    /**
     * Agrega un equipo al grupo y crea su registro inicial en la tabla.
     */
    public void agregarEquipo(Equipo e) {
        if (e == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (equipos.contains(e)) {
            throw new IllegalArgumentException("El equipo ya pertenece al grupo.");
        }
        equipos.add(e);
        tablaPosiciones.add(new RegistroPosicion(e));
    }

    /**
     * Aplica el resultado de un partido jugado a la tabla de posiciones sin duplicar partidos ya contabilizados.
     */
    public void actualizarTabla(Partido partido) {
        if (partido == null || !partido.isJugado()) {
            throw new IllegalArgumentException("El partido debe estar jugado para actualizar la tabla.");
        }
        RegistroPosicion local = buscarRegistro(partido.getEquipoLocal());
        RegistroPosicion visitante = buscarRegistro(partido.getEquipoVisitante());
        if (local == null || visitante == null) {
            throw new IllegalArgumentException("Los equipos del partido no pertenecen a este grupo.");
        }
        if (!partidosContabilizados.contains(partido)) {
            partidosContabilizados.add(partido);
        }
        recalcularTabla();
    }

    /**
     * Recalcula toda la tabla desde cero a partir de los partidos contabilizados para evitar dobles conteos.
     */
    private void recalcularTabla() {
        for (RegistroPosicion r : tablaPosiciones) {
            r.reiniciar();
        }
        for (Partido p : partidosContabilizados) {
            if (!p.isJugado()) {
                continue;
            }
            RegistroPosicion local = buscarRegistro(p.getEquipoLocal());
            RegistroPosicion visitante = buscarRegistro(p.getEquipoVisitante());
            if (local != null && visitante != null) {
                local.registrarResultado(p.getGolLocal(), p.getGolVisitante());
                visitante.registrarResultado(p.getGolVisitante(), p.getGolLocal());
            }
        }
    }

    /**
     * Ordena la tabla por puntos, diferencia de gol, goles a favor y nombre, y devuelve una copia ordenada.
     */
    public List<RegistroPosicion> ordenarTabla() {
        Collections.sort(tablaPosiciones, new Comparator<RegistroPosicion>() {
            @Override
            public int compare(RegistroPosicion a, RegistroPosicion b) {
                int cmp = Integer.compare(b.getPuntos(), a.getPuntos());
                if (cmp != 0) {
                    return cmp;
                }
                cmp = Integer.compare(b.getDiferenciaGol(), a.getDiferenciaGol());
                if (cmp != 0) {
                    return cmp;
                }
                cmp = Integer.compare(b.getGolesFavor(), a.getGolesFavor());
                if (cmp != 0) {
                    return cmp;
                }
                return a.getEquipo().getNombre().compareToIgnoreCase(b.getEquipo().getNombre());
            }
        });
        return new ArrayList<RegistroPosicion>(tablaPosiciones);
    }

    /**
     * Devuelve los dos primeros equipos de la tabla ordenada.
     */
    public List<Equipo> obtenerClasificados() {
        if (equipos.size() < 2) {
            throw new IllegalStateException("El grupo necesita al menos 2 equipos para clasificar.");
        }
        List<RegistroPosicion> tabla = ordenarTabla();
        List<Equipo> clasificados = new ArrayList<Equipo>();
        for (int i = 0; i < 2; i++) {
            clasificados.add(tabla.get(i).getEquipo());
        }
        return clasificados;
    }

    /**
     * Genera los partidos todos contra todos (una vuelta) entre los equipos del grupo.
     */
    public List<Partido> generarPartidos() {
        List<Partido> partidos = new ArrayList<Partido>();
        for (int i = 0; i < equipos.size(); i++) {
            for (int j = i + 1; j < equipos.size(); j++) {
                partidos.add(new Partido(equipos.get(i), equipos.get(j)));
            }
        }
        return partidos;
    }

    private RegistroPosicion buscarRegistro(Equipo e) {
        if (e == null) {
            return null;
        }
        for (RegistroPosicion r : tablaPosiciones) {
            if (r.getEquipo().equals(e)) {
                return r;
            }
        }
        return null;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Equipo> getEquipos() {
        return new ArrayList<Equipo>(equipos);
    }

    public List<RegistroPosicion> getTablaPosiciones() {
        return new ArrayList<RegistroPosicion>(tablaPosiciones);
    }

    @Override
    public String toString() {
        return "Grupo " + nombre;
    }
}
