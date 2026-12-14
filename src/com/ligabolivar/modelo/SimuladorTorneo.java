package com.ligabolivar.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Genera plantillas completas de demostración y simula partidos de grupos y eliminación directa.
 */
public class SimuladorTorneo {

    private static final String[] MUNICIPIOS = {
            "Cartagena FC", "Turbaco", "Arjona", "Magangué",
            "El Carmen", "Mompox", "Turbana", "Villanueva",
            "María La Baja", "San Juan", "Clemencia", "Santa Rosa",
            "Mahates", "San Jacinto", "Zambrano", "Pinillos",
            "Achí", "Simití", "Santa Catalina", "Calamar",
            "Córdoba", "Cicuco", "Talaigua", "San Estanislao",
            "Soplaviento", "Regidor", "Río Viejo", "Morales",
            "Arenal", "Cantagallo", "San Pablo", "Montecristo"
    };

    private static final String[] NOMBRES_BASE = {
            "Andrés", "Carlos", "Mateo", "Sebastián", "Daniel", "Julián",
            "Luis", "Camilo", "Santiago", "Brayan", "Kevin", "Jhon",
            "Óscar", "Felipe", "Esteban", "Nicolás"
    };

    private static final String[] APELLIDOS_BASE = {
            "Gómez", "Martínez", "Rodríguez", "Pérez", "López", "Hernández",
            "García", "Ramírez", "Torres", "Díaz", "Castro", "Morales",
            "Vargas", "Rojas", "Mendoza", "Pacheco"
    };

    private static final String[] LETRAS_GRUPOS = {"A", "B", "C", "D", "E", "F", "G", "H"};

    private final Random random;

    public SimuladorTorneo() {
        this.random = new Random();
    }

    /**
     * Crea un torneo de 32 equipos (11 jugadores cada uno) repartidos en 8 grupos con fixture sin jugar.
     */
    public Torneo crearTorneoBase32Equipos(String nombreTorneo) {
        Torneo torneo = new Torneo(nombreTorneo);
        FaseGrupos fg = new FaseGrupos("Fase de Grupos");
        int cedula = 100100;

        for (int gIdx = 0; gIdx < 8; gIdx++) {
            Grupo grupo = new Grupo(LETRAS_GRUPOS[gIdx]);
            for (int eqIdx = 0; eqIdx < 4; eqIdx++) {
                int teamNum = gIdx * 4 + eqIdx;
                Equipo eq = new Equipo(MUNICIPIOS[teamNum]);
                cedula = poblarPlantilla11(eq, teamNum, cedula);
                torneo.registrarEquipo(eq);
                grupo.agregarEquipo(eq);
            }
            fg.agregarGrupo(grupo);
        }

        torneo.agregarFase(fg);
        fg.generarFixture();
        return torneo;
    }

    private int poblarPlantilla11(Equipo equipo, int seedOffset, int cedulaInicial) {
        Posicion[] esquema = {
                Posicion.PORTERO,
                Posicion.DEFENSA, Posicion.DEFENSA, Posicion.DEFENSA, Posicion.DEFENSA,
                Posicion.MEDIOCAMPISTA, Posicion.MEDIOCAMPISTA, Posicion.MEDIOCAMPISTA,
                Posicion.DELANTERO, Posicion.DELANTERO, Posicion.DELANTERO
        };

        int cedula = cedulaInicial;
        for (int i = 0; i < 11; i++) {
            String nom = NOMBRES_BASE[(seedOffset + i * 3) % NOMBRES_BASE.length]
                    + " " + APELLIDOS_BASE[(seedOffset * 2 + i) % APELLIDOS_BASE.length];
            LocalDate fecha = LocalDate.of(1997 + ((seedOffset + i) % 9), ((i % 12) + 1), ((seedOffset + i) % 27) + 1);
            equipo.agregarJugador(new Jugador(nom, String.valueOf(cedula++), fecha, esquema[i], i + 1));
        }
        return cedula;
    }

    /**
     * Simula únicamente los partidos pendientes de la fase activa actual.
     */
    public int simularFaseActual(Torneo torneo) {
        if (torneo == null) {
            throw new IllegalArgumentException("El torneo no puede ser nulo.");
        }
        if (torneo.getCampeon() != null) {
            throw new IllegalStateException("El torneo ya finalizó con campeón: " + torneo.getCampeon().getNombre());
        }
        List<Fase> fases = torneo.getFases();
        if (fases.isEmpty()) {
            throw new IllegalStateException("El torneo no tiene ninguna fase creada todavía.");
        }

        Fase actual = fases.get(fases.size() - 1);
        if (actual.getPartidos().isEmpty()) {
            throw new IllegalStateException("La fase actual no tiene partidos generados.");
        }

        int simulados = 0;
        for (Partido p : actual.getPartidos()) {
            if (!p.isJugado()) {
                simularPartido(actual, p);
                simulados++;
            } else if (actual instanceof FaseEliminatoria && p.esEmpate() && p.obtenerGanador() == null) {
                resolverPenaltisAleatorios((FaseEliminatoria) actual, p);
                simulados++;
            }
        }
        return simulados;
    }

    /**
     * Simula todas las etapas pendientes hasta coronar un campeón; si no hay fases, crea la base de 32 equipos.
     */
    public Torneo simularTorneoCompleto(Torneo existente) {
        Torneo torneo = existente;
        if (torneo == null || torneo.getFases().isEmpty()) {
            torneo = crearTorneoBase32Equipos("Copa Bolívar Simulada");
        } else if (torneo.getCampeon() != null) {
            throw new IllegalStateException("Este torneo ya tiene campeón (" + torneo.getCampeon().getNombre() + ").");
        } else if (torneo.getFaseGrupos() != null && torneo.getFaseGrupos().getPartidos().isEmpty()) {
            torneo.getFaseGrupos().generarFixture();
        }

        while (torneo.getCampeon() == null) {
            simularFaseActual(torneo);
            torneo.avanzarSiguienteRondaEliminatoria();
        }
        return torneo;
    }

    private void simularPartido(Fase fase, Partido partido) {
        int gl = random.nextInt(4);
        int gv = random.nextInt(4);
        fase.registrarResultado(partido, gl, gv);

        registrarActuacionesEquipo(partido, partido.getEquipoLocal(), gl);
        registrarActuacionesEquipo(partido, partido.getEquipoVisitante(), gv);

        if (fase instanceof FaseEliminatoria && partido.esEmpate()) {
            resolverPenaltisAleatorios((FaseEliminatoria) fase, partido);
        }
    }

    private void resolverPenaltisAleatorios(FaseEliminatoria fase, Partido partido) {
        int pl = 3 + random.nextInt(3);
        int pv = 3 + random.nextInt(3);
        if (pl == pv) {
            if (random.nextBoolean()) {
                pl++;
            } else {
                pv++;
            }
        }
        fase.resolverEmpatePenaltis(partido, pl, pv);
    }

    private void registrarActuacionesEquipo(Partido partido, Equipo equipo, int golesEquipo) {
        List<Jugador> plantilla = equipo.getJugadores();
        if (plantilla.isEmpty()) {
            return;
        }

        int[] goles = new int[plantilla.size()];
        int[] asist = new int[plantilla.size()];
        int[] amarillas = new int[plantilla.size()];
        int[] rojas = new int[plantilla.size()];

        // Prioriza atacantes y mediocampistas para goles y asistencias
        for (int g = 0; g < golesEquipo; g++) {
            int idxGoleador = elegirIndiceAtacante(plantilla);
            goles[idxGoleador]++;
            if (plantilla.size() > 1 && random.nextInt(100) < 75) {
                int idxAsist = random.nextInt(plantilla.size());
                if (idxAsist != idxGoleador) {
                    asist[idxAsist]++;
                }
            }
        }

        // Tarjetas ocasionales sin exceder límites reglamentarios
        int cantTarjetas = random.nextInt(3);
        for (int t = 0; t < cantTarjetas; t++) {
            int idx = random.nextInt(plantilla.size());
            if (amarillas[idx] < 2) {
                amarillas[idx]++;
            }
        }
        if (random.nextInt(25) == 0) {
            rojas[random.nextInt(plantilla.size())] = 1;
        }

        List<Actuacion> porRegistrar = new ArrayList<Actuacion>();
        for (int i = 0; i < plantilla.size(); i++) {
            if (goles[i] > 0 || asist[i] > 0 || amarillas[i] > 0 || rojas[i] > 0) {
                porRegistrar.add(new Actuacion(plantilla.get(i), goles[i], asist[i], amarillas[i], rojas[i]));
            }
        }
        for (Actuacion act : porRegistrar) {
            partido.reemplazarActuacion(act);
        }
    }

    private int elegirIndiceAtacante(List<Jugador> plantilla) {
        int n = plantilla.size();
        if (n >= 11 && random.nextInt(100) < 80) {
            return 5 + random.nextInt(6);
        }
        return random.nextInt(n);
    }
}
