# Hoja de ruta del proyecto (TODO)

Este documento detalla el plan de implementación por etapas para completar la aplicación de la Liga de Fútbol de Bolívar a partir del diagrama UML y la plantilla de clases actuales.

## Estado completado

- [x] Análisis del enunciado y revisión del modelo orientado a objetos.
- [x] Corrección y renderizado independiente del diagrama de clases UML en `futbol.drawio.html`.
- [x] Creación de la estructura de paquetes y plantilla base de las 15 clases y enumeraciones en `src/com/ligabolivar/`.
- [x] Verificación de compilación limpia de la plantilla con `javac`.

---

## Fase 1: Entidades base del modelo

Objetivo: dotar a las clases de datos de constructores, encapsulamiento, validaciones básicas y operaciones internas coherentes.

- [ ] `Jugador.java`: implementar constructor, getters/setters con validación (cédula no vacía, número de camiseta positivo), método `acumularActuacion(Actuacion)` y `toString()`.
- [ ] `Equipo.java`: implementar constructor, inicialización de lista de jugadores, `agregarJugador(Jugador)` evitando duplicados por cédula o dorsal repetido dentro del mismo equipo, y `buscarJugador(String cedula)`.
- [ ] `Actuacion.java`: implementar constructor con validación de valores no negativos (`goles`, `asistencias`, `amarillas`, `rojas`) y método `sumar(Actuacion)` para facilitar acumulados por fase.
- [ ] `Partido.java`: implementar constructor, `registrarMarcador(int golLocal, int golVisitante)`, `registrarPenaltis(int penLocal, int penVisitante)`, `agregarActuacion(Actuacion)` validando que el jugador pertenezca a uno de los dos equipos, `esEmpate()` y `obtenerGanador()`.
- [ ] `RegistroPosicion.java`: implementar constructor, `registrarResultado(int gf, int gc)` actualizando puntos (3 por victoria, 1 por empate, 0 por derrota), partidos jugados, victorias, empates, derrotas, goles a favor, goles en contra y diferencia de gol.
- [ ] `Grupo.java`: implementar constructor, `agregarEquipo(Equipo)` creando su `RegistroPosicion` inicial, `actualizarTabla(Partido)`, `ordenarTabla()` (criterio de desempate: puntos, diferencia de gol, goles a favor) y `obtenerClasificados()` retornando los 2 primeros equipos.

---

## Fase 2: Jerarquía de fases y lógica del torneo

Objetivo: aplicar herencia y polimorfismo en el comportamiento diferenciado de grupos y eliminación directa.

- [ ] `Fase.java`: implementar constructor base, métodos abstractos `registrarResultado(Partido, int, int)` y `definirClasificados()`, e implementar `obtenerEstadisticasJugador(Jugador)` recorriendo las actuaciones de todos los partidos jugados en la fase.
- [ ] `FaseGrupos.java`: implementar gestión de los 8 grupos (`agregarGrupo`), generación automática del fixture todos contra todos (`generarFixture()`), sobreescritura de `registrarResultado` para actualizar la tabla del grupo correspondiente, y `definirClasificados()` reuniendo los 2 mejores de cada uno de los 8 grupos (16 equipos).
- [ ] `FaseEliminatoria.java`: implementar constructor por `RondaEliminatoria`, `generarLlaves(List<Equipo>)` para emparejar clasificados, sobreescritura de `registrarResultado` validando que el partido tenga ganador, `resolverEmpatePenaltis(Partido, int, int)` cuando exista empate en los 90 minutos, y `definirClasificados()` para obtener los equipos que avanzan a la siguiente ronda (o el campeón en `FINAL`).
- [ ] `Torneo.java`: implementar registro de equipos, administración de fases (`FaseGrupos` y cada instancia de `FaseEliminatoria`), asignación de campeón al finalizar la ronda `FINAL` y transición automática entre rondas.

---

## Fase 3: Consultas y estadísticas requeridas

Objetivo: garantizar que las consultas solicitadas por la liga respondan en cualquier etapa del campeonato.

- [ ] `Torneo.obtenerGoleador()`: calcular el máximo anotador del torneo (y definir criterio claro ante empate o cuando aún no hay goles).
- [ ] `Torneo.obtenerMejorDiferenciaGol()`: calcular el equipo con mayor diferencia de gol considerando los partidos jugados en el torneo.
- [ ] `Torneo.consultarHistorial(Equipo e1, Equipo e2)`: devolver la lista cronológica o por fase de todos los partidos jugados entre ambos equipos (incluyendo fase de grupos y eliminatoria).
- [ ] `Torneo.obtenerEstadisticasJugadorPorFase(Jugador, Fase)`: exponer el acumulado de goles, asistencias, amarillas y rojas por fase junto al detalle por partido desde `Partido.getActuaciones()`.

---

## Fase 4: Persistencia en archivos

Objetivo: asegurar que toda la información del torneo se conserve entre sesiones.

- [ ] Definir el formato de almacenamiento en `GestorArchivos.java` (serialización Java implementando `Serializable` en el modelo o formato de texto estructurado JSON/CSV).
- [ ] Implementar `guardarTorneo(Torneo)` con manejo seguro de excepciones de entrada/salida (`IOException`) y creación automática de directorios.
- [ ] Implementar `cargarTorneo()` validando existencia del archivo y manejando archivos vacíos o dañados sin cerrar la aplicación abruptamente.
- [ ] Integrar guardado automático o confirmación explícita desde la interfaz gráfica al registrar cambios relevantes.

---

## Fase 5: Interfaz gráfica (Java Swing)

Objetivo: construir una interfaz usable, clara y conectada al modelo y a la persistencia.

- [ ] `VentanaPrincipal.java`: configurar `JFrame`, barra de navegación o pestañas principales (`JTabbedPane`) y menú de archivo (Nuevo torneo, Guardar, Cargar).
- [ ] Vista de Equipos y Jugadores: formularios para crear equipos, registrar jugadores con todos sus atributos (`nombre`, `cédula`, `fechaNacimiento`, `posicion`, `numeroCamiseta`) y listar plantillas.
- [ ] Vista de Fase de Grupos: asignación o sorteo de equipos en los 8 grupos, generación de calendario, visualización de las 8 tablas de posiciones ordenadas y botón para cerrar fase y clasificar a los 16 mejores.
- [ ] Vista de Registro de Partidos y Actuaciones: selección de partido, captura de marcador y registro de goles, asistencias y tarjetas por jugador dentro del encuentro.
- [ ] Vista de Fase Eliminatoria: visualización de llaves por ronda (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`), registro de marcador y diálogo para definir penaltis cuando haya empate.
- [ ] Vista de Consultas y Estadísticas: paneles dedicados para mostrar goleador del torneo, equipo con mejor diferencia de gol, estadísticas de jugador por partido/fase e historial entre dos equipos seleccionados.

---

## Fase 6: Pruebas y verificación integral

Objetivo: comprobar el funcionamiento completo del sistema antes de la entrega.

- [ ] Validar casos borde en grupos: empates en puntos resueltos por diferencia de gol y goles a favor, partidos pendientes no contados como empates 0-0.
- [ ] Validar coherencia entre el marcador de un partido y los goles registrados en sus actuaciones individuales.
- [ ] Validar el flujo completo de eliminatoria desde octavos hasta definir campeón, incluyendo desempates por penaltis.
- [ ] Probar guardado y recarga desde archivo verificando que tablas, llaves, historial y estadísticas se restauren intactos.
- [ ] Documentar instrucciones de ejecución final en `README.md`.
