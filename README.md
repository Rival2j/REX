# REX

Analizador léxico (JFlex) y sintáctico (CUP) del lenguaje REX, con interfaz web.

Lenguajes y Autómatas I. Equipo Los Tilines.

## Requisitos

JDK 21 y Maven.

## Interfaz web

    mvn clean compile exec:java

Abrir http://localhost:8080

## Terminal

    mvn clean compile exec:java -Dexec.mainClass=rex.Main -Dexec.args="ejemplos/correcto.rex"

## Archivos

- `src/main/jflex/Lexer.flex`: tokens y errores E01 a E08
- `src/main/cup/parser.cup`: gramática G0 y árbol
- `src/main/java/rex`: análisis, servidor web, árbol y errores
- `src/main/resources/index.html`: interfaz

## Pendiente

Tabla de símbolos, revisión de tipos y código intermedio.
