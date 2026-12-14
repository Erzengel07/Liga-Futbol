# Sistema de Gestión de Torneos - Liga de Fútbol de Bolívar

Aplicación de escritorio en Java Swing orientada a objetos para administrar los torneos de la Liga de Fútbol de Bolívar, con exportación de reportes en PDF y persistencia en archivos.

## Problema y reglas implementadas

1. Registro de jugadores (`nombre`, `cédula`, `fechaNacimiento`, `posición`, `númeroCamiseta`, fotografía para ficha técnica) y equipos (escudo), con unicidad de cédula en todo el torneo y de dorsal dentro de cada equipo.
2. Fase inicial en 8 grupos todos contra todos (`FaseGrupos`), donde cada resultado actualiza automáticamente la tabla de posiciones del grupo (PJ, PG, PE, PP, GF, GC, DG, Pts) y clasifican los 2 primeros equipos de cada grupo (16 equipos en total).
3. Fase eliminatoria directa (`FaseEliminatoria`) en llaves de octavos, cuartos, semifinal y final (`OCTAVOS`, `CUARTOS`, `SEMIFINAL`, `FINAL`), con cuadro visual conectado entre rondas y resolución por penaltis cuando un cruce termina empatado.
4. Polimorfismo en `Fase`: `FaseGrupos` y `FaseEliminatoria` implementan `registrarResultado` y `definirClasificados` con reglas propias para cada etapa.
5. Estadísticas individuales (`Actuacion`) por partido y acumuladas por fase: goles, asistencias, tarjetas amarillas y tarjetas rojas.
6. Consultas disponibles en cualquier momento: goleador del torneo, equipo con mejor diferencia de gol, ficha técnica y estadísticas por jugador (por partido y por fase) e historial de enfrentamientos entre dos equipos.
7. Exportación a PDF mediante OpenPDF (`lib/openpdf-1.3.43.jar`): reporte de tabla de posiciones de un grupo y reporte de ficha técnica y estadísticas individuales de un jugador (incluyendo fotografía y escudo).
8. Persistencia en disco mediante serialización binaria en archivos `.lfb` (`data/torneo.lfb` por defecto en `GestorArchivos`), con carga inicial automática y guardado automático al cerrar la ventana.

## Arquitectura del código

```text
lib/
└── openpdf-1.3.43.jar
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
        │   ├── SimuladorTorneo.java
        │   └── Torneo.java
        ├── persistencia/
        │   ├── GeneradorPdf.java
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

- `com.ligabolivar.modelo`: entidades serializables con validaciones defensivas, igualdad lógica (`equals`/`hashCode`), recálculo idempotente de tablas en `Grupo`, sincronización automática de estadísticas entre `Partido` y `Jugador`, polimorfismo en `Fase`, avance automático de llaves en `Torneo`, consultas estadísticas y `SimuladorTorneo` (generación de 32 equipos con 11 jugadores por plantilla y simulación parcial o completa del torneo).
- `com.ligabolivar.persistencia`: `GestorArchivos` realiza guardado atómico y carga de archivos `.lfb` (`data/torneo.lfb` por defecto), además de copiar imágenes locales de escudos y fotografías a subcarpetas relativas. `GeneradorPdf` construye los reportes PDF de tabla de grupo y ficha técnica del jugador usando OpenPDF.
- `com.ligabolivar.vista` y `Main`: interfaz gráfica Swing organizada en `VentanaPrincipal` (`JFrame` con guardado automático al salir, menús `Archivo` y `Simulación`, y `JTabbedPane`) y cinco paneles especializados: registro de equipos/jugadores con vista previa de escudo y foto, grupos/tablas con exportación PDF, partidos/actuaciones, fase eliminatoria con tabla y cuadro visual de llaves, y consultas con ficha técnica y exportación PDF. Desde el menú `Simulación` permite cargar 32 equipos de 11 jugadores sin jugar, simular la fase actual o simular el torneo completo hasta el campeón.

## Compilación y ejecución

El proyecto incluye OpenPDF en `lib/openpdf-1.3.43.jar`, por lo que debe incluirse `lib/*` en el classpath tanto al compilar como al ejecutar.

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -Xlint:all -cp "lib/*" -d out $files
java -cp "out;lib/*" com.ligabolivar.Main
```

### Linux / macOS (Bash)

```bash
mkdir -p out
javac -encoding UTF-8 -Xlint:all -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" com.ligabolivar.Main
```
