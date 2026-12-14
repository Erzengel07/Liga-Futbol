# Sistema de Gestión de Torneos - Liga de Fútbol de Bolívar

Aplicación de escritorio en Java Swing orientada a objetos para administrar los torneos de la Liga de Fútbol de Bolívar con persistencia en archivos.

## Problema y reglas implementadas

1. Registro de jugadores (`nombre`, `cédula`, `fechaNacimiento`, `posición`, `númeroCamiseta`, fotografía opcional) y equipos (escudo opcional), con unicidad de cédula en todo el torneo y de dorsal dentro de cada equipo.
2. Fase inicial en 8 grupos todos contra todos (`FaseGrupos`), donde cada resultado actualiza la tabla de posiciones del grupo y clasifican los 2 primeros equipos de cada grupo (16 equipos en total).
3. Fase eliminatoria directa (`FaseEliminatoria`) desde octavos de final hasta definir campeón (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`), con resolución obligatoria por penaltis cuando un cruce termina empatado.
4. Polimorfismo en `Fase`: `FaseGrupos` y `FaseEliminatoria` implementan `registrarResultado` y `definirClasificados` con reglas propias para cada etapa.
5. Estadísticas individuales (`Actuacion`) por partido y acumuladas por fase: goles, asistencias, tarjetas amarillas y tarjetas rojas.
6. Consultas disponibles en cualquier momento: goleador del torneo, equipo con mejor diferencia de gol, estadísticas por jugador (por partido y por fase) e historial de enfrentamientos entre dos equipos.
7. Persistencia en disco mediante serialización binaria en `data/torneo.dat` (`GestorArchivos`).

## Arquitectura del código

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
            ├── PanelConsultas.java
            ├── PanelEliminatoria.java
            ├── PanelEquiposJugadores.java
            ├── PanelFaseGrupos.java
            ├── PanelPartidos.java
            ├── VentanaPrincipal.java
            └── VistaUtils.java
```

El diagrama de clases UML actualizado está disponible en [diagrama.html](diagrama.html).

### Capas y responsabilidades

- `com.ligabolivar.modelo`: entidades serializables con validaciones defensivas, igualdad lógica (`equals`/`hashCode`), recálculo idempotente de tablas en `Grupo`, sincronización automática de estadísticas entre `Partido` y `Jugador` (incluyendo reemplazo y eliminación de actuaciones), polimorfismo en `Fase`, avance automático de llaves en `Torneo` y consultas estadísticas.
- `com.ligabolivar.persistencia`: `GestorArchivos` guarda de forma atómica (archivo temporal + reemplazo) y carga objetos `Torneo` con `ObjectOutputStream` / `ObjectInputStream`, además de copiar imágenes locales de escudos y fotografías a subcarpetas relativas junto al archivo de datos.
- `com.ligabolivar.vista` y `Main`: interfaz gráfica Swing organizada en `VentanaPrincipal` (`JFrame` con menú `Archivo` y `JTabbedPane`) y cinco paneles especializados para equipos/jugadores, grupos/tablas, partidos/actuaciones, fase eliminatoria y consultas. Incluye en `Archivo -> Cargar Torneo de Demostración (32 equipos)` un conjunto de prueba listo para explorar tablas y llaves.

## Compilación y ejecución

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -Xlint:all -d out $files
java -cp out com.ligabolivar.Main
```

### Linux / macOS (Bash)

```bash
mkdir -p out
javac -encoding UTF-8 -Xlint:all -d out $(find src -name "*.java")
java -cp out com.ligabolivar.Main
```
