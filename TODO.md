# Hoja de ruta del proyecto (TODO)

Este documento detalla el plan de implementación por etapas para completar la aplicación de la Liga de Fútbol de Bolívar a partir del diagrama UML y la base actual en `src/com/ligabolivar/`.

## Estado completado

- [x] Análisis del enunciado y revisión del modelo orientado a objetos.
- [x] Corrección y renderizado independiente del diagrama de clases UML en `diagrama.html`.
- [x] Creación de la estructura de paquetes y plantilla base de las 15 clases y enumeraciones en `src/com/ligabolivar/`.
- [x] Implementación de Fase 1 (entidades base del modelo) y corrección de hallazgos de auditoría con verificación por pruebas de compilación (`-Xlint:all -Werror`) y casos límite.

---

## Fase 1: Entidades base del modelo (completada)

- [x] `Jugador.java`: constructor con validaciones (nombre, cédula, fecha de nacimiento no futura, posición, dorsal positivo), getters/setters, `acumularActuacion(Actuacion)`, `equals`/`hashCode` por cédula y `toString()`.
- [x] `Equipo.java`: constructor, plantilla en `ArrayList<Jugador>`, `agregarJugador(Jugador)` evitando cédulas y dorsales repetidos, `buscarJugador(String cedula)`, getters defensivos y `equals`/`hashCode` por nombre.
- [x] `Actuacion.java`: constructor validando valores no negativos y método `sumar(Actuacion)` restringido al mismo jugador.
- [x] `Partido.java`: identificador único (`UUID`), `registrarMarcador(int, int)` con reinicio de penaltis, `registrarPenaltis(int, int)`, `agregarActuacion(Actuacion)` validando pertenencia, límites de tarjetas/goles y sincronización con `Jugador.acumularActuacion`, `esEmpate()` y `obtenerGanador()`.
- [x] `RegistroPosicion.java`: actualización de puntos (3/1/0), partidos, goles y diferencia de gol, más método `reiniciar()` para recálculo limpio.
- [x] `Grupo.java`: `agregarEquipo(Equipo)`, `generarPartidos()` todos contra todos, `actualizarTabla(Partido)` idempotente mediante recálculo sin doble conteo, `ordenarTabla()` con desempate determinístico y `obtenerClasificados()`.

### Ajustes pendientes de sincronización con el UML

- [x] Sincronización del diagrama `diagrama.html` con `rutaEscudo`, `rutaFotografia`, `UUID` en `Partido`, `reiniciar()` en `RegistroPosicion`, `generarPartidos()` en `Grupo`, `equals`/`hashCode` y `Serializable`.
- [ ] Estandarizar rutas relativas dentro de una carpeta de recursos del proyecto para `rutaEscudo` y `rutaFotografia` cuando se implemente la interfaz gráfica.

---

## Fase 2: Jerarquía de fases y lógica del torneo

Objetivo: aplicar herencia, polimorfismo y serialización en la coordinación de las etapas del campeonato.

- [ ] `Fase.java`: implementar `Serializable`, constructor base, métodos abstractos `registrarResultado(Partido, int, int)` y `definirClasificados()`, e implementar `obtenerEstadisticasJugador(Jugador)` recorriendo las actuaciones de los partidos jugados en la fase.
- [ ] `FaseGrupos.java`: implementar gestión de los 8 grupos (`agregarGrupo`), `generarFixture()` delegando en `Grupo.generarPartidos()` y registrando esos partidos dentro de `Fase.partidos`, sobreescritura de `registrarResultado` para actualizar la tabla del grupo correspondiente y `definirClasificados()` reuniendo los 16 equipos clasificados (2 por grupo).
- [ ] `FaseEliminatoria.java`: implementar constructor por `RondaEliminatoria`, `generarLlaves(List<Equipo>)`, sobreescritura de `registrarResultado` exigiendo definición de ganador, `resolverEmpatePenaltis(Partido, int, int)` ante empate y `definirClasificados()` devolviendo los ganadores de la ronda (o el campeón en `FINAL`).
- [ ] `Torneo.java`: implementar `Serializable`, registro de equipos evitando cédulas de jugadores duplicadas a nivel global del torneo, administración de fases (`FaseGrupos` y rondas de `FaseEliminatoria`), transición automática entre rondas y asignación del campeón.

---

## Fase 3: Consultas y estadísticas requeridas

Objetivo: garantizar que las consultas solicitadas por la liga respondan en cualquier etapa del campeonato.

- [ ] `Torneo.obtenerGoleador()`: calcular el máximo anotador del torneo (y definir criterio claro ante empate o cuando aún no hay goles).
- [ ] `Torneo.obtenerMejorDiferenciaGol()`: calcular el equipo con mayor diferencia de gol considerando todos los partidos jugados en el torneo.
- [ ] `Torneo.consultarHistorial(Equipo e1, Equipo e2)`: devolver la lista de todos los partidos jugados entre ambos equipos en fase de grupos y eliminatoria.
- [ ] `Torneo.obtenerEstadisticasJugadorPorFase(Jugador, Fase)`: exponer el acumulado de goles, asistencias, amarillas y rojas por fase junto al detalle discriminado por partido desde `Partido.getActuaciones()`.

---

## Fase 4: Persistencia en archivos

Objetivo: asegurar que toda la información del torneo se conserve entre sesiones.

- [ ] Implementar `guardarTorneo(Torneo)` en `GestorArchivos.java` usando serialización de objetos (`ObjectOutputStream`) con creación automática de directorios y manejo seguro de `IOException`.
- [ ] Implementar `cargarTorneo()` validando existencia del archivo y manejando errores de lectura o versión (`ClassNotFoundException`, `IOException`) sin cerrar la aplicación abruptamente.
- [ ] Integrar guardado automático o confirmación explícita desde la interfaz gráfica al registrar cambios relevantes.

---

## Fase 5: Interfaz gráfica (Java Swing)

Objetivo: construir una interfaz usable, clara y conectada al modelo y a la persistencia.

- [ ] `VentanaPrincipal.java` y `Main.java`: configurar `JFrame`, pestañas principales (`JTabbedPane`) y menú de archivo (Nuevo torneo, Guardar, Cargar).
- [ ] Vista de Equipos y Jugadores: formularios para crear equipos, registrar y editar jugadores con todos sus atributos y listar plantillas.
- [ ] Vista de Fase de Grupos: asignación o sorteo de equipos en los 8 grupos, generación de calendario, visualización de las 8 tablas de posiciones ordenadas y cierre de fase para clasificar a los 16 mejores.
- [ ] Vista de Registro de Partidos y Actuaciones: selección de partido, captura de marcador y registro de goles, asistencias y tarjetas por jugador dentro del encuentro.
- [ ] Vista de Fase Eliminatoria: visualización de llaves por ronda (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`), registro de marcador y diálogo para definir penaltis cuando haya empate.
- [ ] Vista de Consultas y Estadísticas: paneles dedicados para mostrar goleador del torneo, equipo con mejor diferencia de gol, estadísticas de jugador por partido/fase e historial entre dos equipos seleccionados.

---

## Fase 6: Pruebas y verificación integral

Objetivo: comprobar el funcionamiento completo del sistema antes de la entrega.

- [ ] Validar casos borde en grupos: empates en puntos resueltos por diferencia de gol y goles a favor, y partidos pendientes no contados como empates 0-0.
- [ ] Validar el flujo completo de eliminatoria desde octavos hasta definir campeón, incluyendo desempates por penaltis.
- [ ] Probar guardado y recarga desde archivo verificando que tablas, llaves, historial y estadísticas se restauren intactos.
- [ ] Actualizar las instrucciones finales de ejecución en `README.md` una vez terminada la interfaz gráfica.
