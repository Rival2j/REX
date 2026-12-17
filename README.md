# REX

Analizador léxico (JFlex), sintáctico (CUP) y semántico del lenguaje REX, con interfaz web.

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

## Errores que detecta

| Tipo | Códigos |
|---|---|
| Léxicos | E01 a E08 |
| Semánticos | S01: no declarada, S02: repetida, S03: asignación incompatible, S04: operación no válida, S05: no es node |

## Ejemplos

En la carpeta `ejemplos` hay programas correctos y con errores.

## Pendientegit 

Código intermedio.

