package com.ligabolivar.modelo;

import java.util.List;

/**
 * Clase base abstracta para las distintas fases del torneo.
 */
public abstract class Fase {

    protected String nombre;
    protected List<Partido> partidos;
    protected List<Equipo> equiposParticipantes;
    protected List<Equipo> equiposClasificados;

    // TODO: Constructores, métodos abstractos (registrarResultado, definirClasificados) y getters/setters
}
