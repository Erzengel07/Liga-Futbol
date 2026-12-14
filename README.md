# Sistema de Gestión de Torneos - Liga de Fútbol de Bolívar

Aplicación de escritorio en Java orientada a objetos para administrar los torneos de la Liga de Fútbol de Bolívar. El sistema reemplaza el control manual de resultados, tablas de posiciones y estadísticas de jugadores por un modelo estructurado en capas y preparado para persistencia en archivos.

## Problema y reglas del torneo

La Liga de Fútbol de Bolívar necesita registrar equipos, jugadores, partidos y estadísticas individuales de forma confiable y consultable en cualquier momento.

### Estructura competitiva

1. Fase de grupos: los equipos se distribuyen en 8 grupos y se enfrentan todos contra todos dentro de cada grupo. Clasifican los 2 primeros de cada tabla (16 equipos en total).
2. Fase eliminatoria: los 16 clasificados disputan llaves de eliminación directa (octavos, cuartos, semifinal y final) hasta definir al campeón. En caso de empate, el avance se define por penaltis.
3. Procesamiento polimórfico: aunque ambas fases registran goles locales y visitantes en un `Partido`, la fase de grupos alimenta las tablas de posiciones y la fase eliminatoria define directamente qué equipo avanza y cuál queda eliminado.

### Consultas esperadas del sistema

- Goleador del torneo.
- Equipo con la mejor diferencia de gol.
- Estadísticas por jugador (goles, asistencias, tarjetas amarillas y rojas), discriminadas por partido y acumuladas por fase.
- Historial de enfrentamientos entre dos equipos específicos.

## Arquitectura y funcionamiento del código

El código fuente vive bajo `src/com/ligabolivar/` y sigue una separación en tres paquetes principales más el punto de entrada `Main`:

```text
src/
└── com/
    └── ligabolivar/
        ├── Main.java
        ├── modelo/
        │   ├── Actuacion.java
        │   ├── Equipo.java
        │   ├── Fase.java
        │   ├── FaseEliminatoria.java
        │   ├── FaseGrupos.java
        │   ├── Grupo.java
        │   ├── Jugador.java
        │   ├── Partido.java
        │   ├── Posicion.java
        │   ├── RegistroPosicion.java
        │   ├── RondaEliminatoria.java
        │   └── Torneo.java
        ├── persistencia/
        │   └── GestorArchivos.java
        └── vista/
            └── VentanaPrincipal.java
```

El diseño completo de clases y relaciones se puede consultar visualmente abriendo `futbol.drawio.html` en cualquier navegador.

### 1. Entidades base implementadas (`com.ligabolivar.modelo`)

Estas clases implementan `Serializable` (`serialVersionUID = 1L`), encapsulan sus colecciones devolviendo copias defensivas en los getters y validan sus invariantes mediante excepciones (`IllegalArgumentException` e `IllegalStateException`):

- `Posicion` y `RondaEliminatoria`: enumeraciones para restringir posiciones en campo (`PORTERO`, `DEFENSA`, `MEDIOCAMPISTA`, `DELANTERO`) y rondas de eliminación directa (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`).
- `Jugador`: almacena nombre, cédula, fecha de nacimiento (no futura), posición, número de camiseta positivo, ruta opcional de fotografía y totales acumulados (`golesTotales`, `asistenciasTotales`, `amarillasTotales`, `rojasTotales`). Implementa `equals` y `hashCode` por `cedula` y suma sus estadísticas mediante `acumularActuacion(Actuacion)`.
- `Equipo`: administra su nombre, ruta opcional de escudo y su plantilla en un `ArrayList<Jugador>`. El método `agregarJugador` impide repetir cédula o dorsal dentro del mismo equipo, `buscarJugador` localiza por cédula y `equals`/`hashCode` comparan por nombre sin distinguir mayúsculas o minúsculas.
- `Actuacion`: representa el rendimiento de un `Jugador` en un encuentro específico (goles, asistencias, tarjetas amarillas y rojas no negativas). Incluye `sumar(Actuacion)` para acumular estadísticas de un mismo jugador entre varios partidos o fases.
- `Partido`: identificado internamente por un `UUID`, vincula dos equipos distintos (`equipoLocal` y `equipoVisitante`).
  - `registrarMarcador(int gl, int gv)` guarda el marcador, marca el partido como jugado y reinicia penaltis previos si existían.
  - `registrarPenaltis(int pl, int pv)` solo se permite cuando el partido ya se jugó y terminó empatado, exigiendo un ganador.
  - `agregarActuacion(Actuacion)` exige que el partido esté jugado, verifica que el jugador pertenezca a uno de los dos equipos, impide actuaciones duplicadas del mismo jugador en el encuentro, limita tarjetas (máximo 2 amarillas y 1 roja), garantiza que la suma de goles de las actuaciones no supere el marcador del equipo correspondiente y actualiza automáticamente los acumulados del `Jugador`.
  - `obtenerGanador()` resuelve el ganador por goles en tiempo regular o por penaltis, retornando `null` si está pendiente o empatado sin definición.
- `RegistroPosicion`: fila estadística de un equipo dentro de un grupo (puntos, partidos jugados, victorias, empates, derrotas, goles a favor, goles en contra y diferencia de gol). Otorga 3 puntos por victoria, 1 por empate y 0 por derrota, e incluye `reiniciar()` para recalcular la fila desde cero.
- `Grupo`: mantiene los equipos del grupo, su tabla de posiciones (`RegistroPosicion`) y el registro de partidos ya contabilizados.
  - `agregarEquipo(Equipo)` inscribe el equipo sin duplicados e inicializa su `RegistroPosicion`.
  - `generarPartidos()` crea los cruces de todos contra todos a una vuelta.
  - `actualizarTabla(Partido)` registra el encuentro sin duplicarlo y recalcula toda la tabla desde cero, evitando conteos dobles si se vuelve a invocar o si se edita un marcador.
  - `ordenarTabla()` ordena por puntos, diferencia de gol, goles a favor y orden alfabético del equipo.
  - `obtenerClasificados()` exige al menos 2 equipos y retorna los 2 primeros de la tabla ordenada.

### 2. Capas en plantilla (pendientes de implementación)

Las siguientes clases ya cuentan con su estructura base y atributos, listos para desarrollarse en las siguientes fases descritas en [TODO.md](TODO.md):

- `Fase` (clase abstracta), `FaseGrupos`, `FaseEliminatoria` y `Torneo`: coordinación de las dos etapas del campeonato, polimorfismo al procesar resultados, generación de llaves y consultas globales.
- `GestorArchivos` (`com.ligabolivar.persistencia`): guardado y carga del torneo en archivos.
- `VentanaPrincipal` (`com.ligabolivar.vista`) y `Main`: interfaz gráfica en Java Swing y punto de entrada.

## Compilación de verificación

El proyecto utiliza JDK estándar sin librerías externas. Para compilar todo el código fuente desde PowerShell en Windows:

```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -Xlint:all -d out $files
```

En Bash (Linux/macOS):

```bash
mkdir -p out
javac -encoding UTF-8 -Xlint:all -d out $(find src -name "*.java")
```
