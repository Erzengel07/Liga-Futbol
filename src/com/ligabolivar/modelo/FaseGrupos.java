package com.ligabolivar.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Fase inicial organizada en 8 grupos todos contra todos; clasifica a los 2 primeros de cada grupo.
 */
public class FaseGrupos extends Fase {

    private static final long serialVersionUID = 1L;
    public static final int CANTIDAD_GRUPOS = 8;

    private ArrayList<Grupo> grupos;

    public FaseGrupos(String nombre) {
        super(nombre);
        this.grupos = new ArrayList<Grupo>();
    }

    /**
     * Agrega un grupo validando el límite de 8 grupos y evitando nombres o equipos duplicados entre grupos.
     */
    public void agregarGrupo(Grupo g) {
        if (g == null) {
            throw new IllegalArgumentException("El grupo no puede ser nulo.");
        }
        if (grupos.size() >= CANTIDAD_GRUPOS) {
            throw new IllegalStateException("La fase de grupos admite máximo " + CANTIDAD_GRUPOS + " grupos.");
        }
        if (buscarGrupoPorNombre(g.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe un grupo llamado " + g.getNombre() + ".");
        }
        for (Grupo existente : grupos) {
            for (Equipo e : g.getEquipos()) {
                if (existente.getEquipos().contains(e)) {
                    throw new IllegalArgumentException("El equipo " + e.getNombre() + " ya está en otro grupo.");
                }
            }
        }
        grupos.add(g);
        sincronizarParticipantes();
    }

    /**
     * Genera los enfrentamientos todos contra todos de los 8 grupos y los registra en la fase.
     */
    public void generarFixture() {
        if (!partidos.isEmpty()) {
            throw new IllegalStateException("El fixture de la fase de grupos ya fue generado.");
        }
        if (grupos.size() != CANTIDAD_GRUPOS) {
            throw new IllegalStateException("Se requieren exactamente " + CANTIDAD_GRUPOS + " grupos para iniciar.");
        }
        sincronizarParticipantes();
        for (Grupo g : grupos) {
            if (g.getEquipos().size() < 2) {
                throw new IllegalStateException("El " + g + " necesita al menos 2 equipos.");
            }
        }
        for (Grupo g : grupos) {
            partidos.addAll(g.generarPartidos());
        }
    }

    @Override
    public void registrarResultado(Partido p, int gl, int gv) {
        if (p == null || !partidos.contains(p)) {
            throw new IllegalArgumentException("El partido no pertenece a esta fase de grupos.");
        }
        Grupo grupo = buscarGrupoDePartido(p);
        if (grupo == null) {
            throw new IllegalStateException("No se encontró el grupo asociado al partido.");
        }
        p.registrarMarcador(gl, gv);
        grupo.actualizarTabla(p);
    }

    @Override
    public List<Equipo> definirClasificados() {
        if (grupos.size() != CANTIDAD_GRUPOS || !estaCompleta()) {
            throw new IllegalStateException("Aún quedan partidos pendientes o faltan grupos por completar.");
        }
        equiposClasificados.clear();
        for (Grupo g : grupos) {
            equiposClasificados.addAll(g.obtenerClasificados());
        }
        return getEquiposClasificados();
    }

    /**
     * Busca un grupo por su nombre sin distinguir mayúsculas; devuelve null si no existe.
     */
    public Grupo buscarGrupoPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        String buscado = nombre.trim();
        for (Grupo g : grupos) {
            if (g.getNombre().equalsIgnoreCase(buscado)) {
                return g;
            }
        }
        return null;
    }

    /**
     * Devuelve el grupo al que pertenece un partido, o null si no corresponde a ninguno.
     */
    public Grupo buscarGrupoDePartido(Partido p) {
        if (p == null) {
            return null;
        }
        for (Grupo g : grupos) {
            List<Equipo> eqs = g.getEquipos();
            if (eqs.contains(p.getEquipoLocal()) && eqs.contains(p.getEquipoVisitante())) {
                return g;
            }
        }
        return null;
    }

    private void sincronizarParticipantes() {
        equiposParticipantes.clear();
        for (Grupo g : grupos) {
            for (Equipo e : g.getEquipos()) {
                if (equiposParticipantes.contains(e)) {
                    throw new IllegalStateException("El equipo " + e.getNombre() + " aparece en más de un grupo.");
                }
                equiposParticipantes.add(e);
            }
        }
    }

    public List<Grupo> getGrupos() {
        return new ArrayList<Grupo>(grupos);
    }
}
