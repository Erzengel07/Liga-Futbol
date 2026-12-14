# Hoja de ruta del proyecto (TODO)

Este documento registra el cumplimiento de todas las etapas de desarrollo de la aplicación de la Liga de Fútbol de Bolívar bajo `src/com/ligabolivar/`.

## Estado completado

- [x] Análisis del enunciado y revisión del modelo orientado a objetos.
- [x] Corrección y renderizado independiente del diagrama de clases UML en `diagrama.html`.
- [x] Creación de la estructura de paquetes y plantilla base de las clases y enumeraciones en `src/com/ligabolivar/`.
- [x] Implementación de Fase 1 a Fase 6 verificada con compilación (`-Xlint:all -Werror`) y pruebas integrales de dominio, persistencia e interfaz Swing.

---

## Fase 1: Entidades base del modelo (completada)

- [x] `Jugador.java`: constructor con validaciones (nombre, cédula, fecha de nacimiento no futura, posición, dorsal positivo), getters/setters, `acumularActuacion(Actuacion)`, `descontarActuacion(Actuacion)`, `equals`/`hashCode` por cédula y `toString()`.
- [x] `Equipo.java`: constructor, plantilla en `ArrayList<Jugador>`, `agregarJugador(Jugador)` evitando cédulas y dorsales repetidos, `buscarJugador(String cedula)`, getters defensivos y `equals`/`hashCode` por nombre.
- [x] `Actuacion.java`: constructor validando valores no negativos y método `sumar(Actuacion)` restringido al mismo jugador.
- [x] `Partido.java`: identificador único (`UUID`), `registrarMarcador(int, int)` con reinicio de penaltis, `registrarPenaltis(int, int)`, `agregarActuacion`, `reemplazarActuacion`, `eliminarActuacion`, `esEmpate()` y `obtenerGanador()`.
- [x] `RegistroPosicion.java`: actualización de puntos (3/1/0), partidos, goles y diferencia de gol, más método `reiniciar()` para recálculo limpio.
- [x] `Grupo.java`: `agregarEquipo(Equipo)`, `generarPartidos()` todos contra todos, `actualizarTabla(Partido)` idempotente mediante recálculo sin doble conteo, `ordenarTabla()` con desempate determinístico y `obtenerClasificados()`.
- [x] Estandarización de rutas portables para `rutaEscudo` y `rutaFotografia` mediante `GestorArchivos.copiarImagenLocal(...)` y sincronización en `diagrama.html`.

---

## Fase 2: Jerarquía de fases y lógica del torneo (completada)

- [x] `Fase.java`: implementa `Serializable`, constructor base, métodos abstractos `registrarResultado(Partido, int, int)` y `definirClasificados()`, e implementación de `obtenerEstadisticasJugador(Jugador)`.
- [x] `FaseGrupos.java`: gestión de los 8 grupos (`agregarGrupo`), `generarFixture()`, `registrarResultado` actualizando la tabla del grupo correspondiente y `definirClasificados()` retornando los 16 clasificados.
- [x] `FaseEliminatoria.java`: constructor por `RondaEliminatoria`, `generarLlaves(List<Equipo>)`, `registrarResultado`, `resolverEmpatePenaltis(Partido, int, int)` y `definirClasificados()` con asignación de `ganador` en `FINAL`.
- [x] `Torneo.java`: implementa `Serializable`, registro de equipos y jugadores con unicidad global de cédula, administración de fases y transición automática entre rondas hasta coronar al campeón.

---

## Fase 3: Consultas y estadísticas requeridas (completada)

- [x] `Torneo.obtenerGoleador()`: máximo anotador del torneo con desempate por asistencias y menor cantidad de tarjetas rojas.
- [x] `Torneo.obtenerMejorDiferenciaGol()`: cálculo global de `golesFavor - golesContra` considerando todos los partidos jugados del torneo.
- [x] `Torneo.consultarHistorial(Equipo e1, Equipo e2)`: lista de partidos jugados entre ambos equipos en todas las fases.
- [x] `Torneo.obtenerEstadisticasJugadorPorFase(Jugador, Fase)`: acumulado por fase más consulta discriminada por partido en la vista.

---

## Fase 4: Persistencia en archivos y reportes PDF (completada)

- [x] `GestorArchivos.guardarTorneo(Torneo)` con creación automática de directorios y escritura atómica vía archivo temporal.
- [x] `GestorArchivos.cargarTorneo()` con validación de archivo existente, tamaño y tipo deserializado.
- [x] Guardado automático al cerrar la aplicación desde `VentanaPrincipal` y menú manual Guardar, Guardar Como y Cargar.
- [x] `GeneradorPdf` con OpenPDF (`lib/openpdf-1.3.43.jar`) para exportar a PDF la tabla de posiciones de un grupo y la ficha técnica/estadísticas individuales de un jugador.

---

## Fase 5: Interfaz gráfica (Java Swing) (completada)

- [x] `VentanaPrincipal.java` y `Main.java`: `JFrame` principal con `JTabbedPane`, menús `Archivo` (extensión `.lfb`) y `Simulación` (`SimuladorTorneo` con 32 equipos de 11 jugadores, simulación de fase actual y simulación completa hasta campeón), más autoguardado al salir.
- [x] `PanelEquiposJugadores.java`: creación de equipos, registro y edición de jugadores, carga y vista previa de escudos y fotografías.
- [x] `PanelFaseGrupos.java`: asignación manual o distribución en 8 grupos, generación de fixture, tablas de posiciones, exportación a PDF y cierre de fase hacia octavos.
- [x] `PanelPartidos.java`: filtrado de partidos, registro de marcadores y gestión de actuaciones individuales por partido.
- [x] `PanelEliminatoria.java`: tabla de llaves y cuadro visual conectado por ronda (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`), diálogo de penaltis ante empates y avance hasta campeón.
- [x] `PanelConsultas.java`: tarjetas resumen de goleador y mejor diferencia de gol, ficha técnica visual con foto, estadísticas por jugador (partido/fase), exportación a PDF e historial entre equipos.

---

## Fase 6: Pruebas y verificación integral (completada)

- [x] Compilación completa con `javac -encoding UTF-8 -Xlint:all -Werror` sin errores ni advertencias.
- [x] Verificación de flujo completo de 32 equipos desde fase de grupos hasta campeón con desempates por penaltis, consultas y persistencia en archivo.
- [x] Verificación de inicialización de `VentanaPrincipal` y sus paneles Swing.
- [x] Documentación de instrucciones finales de compilación y ejecución en `README.md`.
