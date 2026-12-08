# Sistema de Gestión de Torneos - Liga de Fútbol de Bolívar

Aplicación de escritorio en Java orientada a objetos para administrar los torneos de la Liga de Fútbol de Bolívar. El sistema reemplaza el registro manual de resultados, tablas de posiciones y estadísticas individuales por una herramienta estructurada y persistente mediante archivos.

## Descripción del problema

La Liga de Fútbol de Bolívar gestiona sus torneos de forma manual, lo que dificulta consultar el estado actualizado de la competencia, verificar qué equipos clasifican a la siguiente ronda y conservar un historial confiable de goleadores y tarjetas.

Este proyecto organiza la información del torneo en un modelo orientado a objetos con herencia, clases abstractas, encapsulamiento, interfaz gráfica y almacenamiento en archivos.

## Reglas y estructura del torneo

### Fase inicial (fase de grupos)

1. Los equipos inscritos se distribuyen en 8 grupos.
2. Dentro de cada grupo se juegan enfrentamientos de todos contra todos.
3. Cada partido registrado alimenta la tabla de posiciones del grupo correspondiente (partidos jugados, victorias, empates, derrotas, goles a favor, goles en contra, diferencia de gol y puntos).
4. Clasifican los dos primeros equipos de cada grupo según la tabla de posiciones, para un total de 16 equipos clasificados.

### Fase eliminatoria

1. Los 16 equipos clasificados pasan a llaves de eliminación directa hasta definir un campeón.
2. El enunciado menciona dieciseisavos de final antes de octavos, cuartos, semifinal y final. Dado que de la fase de grupos avanzan 16 equipos (2 por cada uno de los 8 grupos), la progresión matemática real de llaves directas parte en octavos de final (8 llaves), sigue con cuartos de final (4 llaves), semifinal (2 llaves) y final (1 llave).
3. En cada cruce, el resultado determina qué equipo avanza a la siguiente ronda y cuál queda eliminado.
4. Si un partido eliminatorio termina empatado, el sistema contempla la definición por penaltis para determinar al ganador.

### Diferencia de comportamiento entre fases

Aunque ambas fases registran el marcador de cada encuentro (goles del equipo local y goles del equipo visitante), la forma en que ese resultado impacta el torneo es distinta:

- En la fase de grupos, el marcador actualiza los registros estadísticos de la tabla de posiciones del grupo.
- En la fase eliminatoria, el resultado define directamente el avance del ganador y la eliminación del perdedor, aplicando penaltis cuando hay empate.

## Entidades, estadísticas y consultas

### Entidades principales

- Jugador: nombre, cédula, fecha de nacimiento, posición en el campo, número de camiseta y estadísticas acumuladas.
- Equipo: nombre y plantilla de jugadores asociados.
- Grupo: nombre, equipos participantes y su tabla de posiciones (`RegistroPosicion`).
- Partido: equipo local, equipo visitante, marcador, definición por penaltis (cuando aplique), estado de juego y lista de actuaciones individuales.
- Actuacion: registro por jugador y por partido de goles, asistencias, tarjetas amarillas y tarjetas rojas.
- Fase (abstracta), `FaseGrupos`, `FaseEliminatoria` y `Torneo`: coordinación general de las etapas del campeonato.

### Estadísticas y consultas disponibles

- Registro individual por jugador de goles anotados, asistencias realizadas, tarjetas amarillas y tarjetas rojas, discriminado por partido y acumulado por fase.
- Consulta del goleador del torneo.
- Consulta del equipo con mejor diferencia de gol.
- Consulta del historial de enfrentamientos entre dos equipos específicos.

## Estado actual del repositorio

El proyecto se encuentra en su etapa inicial de diseño y esqueleto estructural:

- `futbol.drawio.html`: diagrama de clases UML actualizado con todas las entidades, enumeraciones, multiplicidades, capas de persistencia e interfaz gráfica.
- `src/com/ligabolivar/`: estructura de paquetes y plantilla de clases en Java (únicamente declaraciones de clases, enumeraciones, relaciones de herencia y atributos, sin lógica implementada).

### Estructura de paquetes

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

La hoja de ruta completa para la implementación se encuentra en [TODO.md](TODO.md).

## Compilación de verificación

Con el JDK instalado (el esqueleto actual compila con Java 25, sin dependencias externas):

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

En Windows PowerShell:

```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out $files
```
