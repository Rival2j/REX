package rex.arbol;

import java.util.ArrayList;
import java.util.List;

/** Nodo del árbol de derivación. El análisis semántico recorrerá estas clases. */
public class Nodo {
    public final String nombre;
    public final String lexema;
    public final int linea;
    public final int columna;
    public final List<Nodo> hijos = new ArrayList<>();

    public Nodo(String nombre, String lexema, int linea, int columna) {
        this.nombre = nombre;
        this.lexema = lexema;
        this.linea = linea;
        this.columna = columna;
    }

    public Nodo(String nombre, Nodo... hijos) {
        this.nombre = nombre;
        this.lexema = null;
        this.linea = hijos.length > 0 ? hijos[0].linea : 0;
        this.columna = hijos.length > 0 ? hijos[0].columna : 0;
        this.hijos.addAll(List.of(hijos));
    }

    @Override
    public String toString() {
        StringBuilder salida = new StringBuilder(etiqueta()).append('\n');
        dibujar(salida, "");
        return salida.toString();
    }

    private String etiqueta() {
        if (lexema != null) return nombre + "(" + lexema + ")";
        // Un no terminal sin hijos derivó la cadena vacía
        if (hijos.isEmpty() && nombre.equals("L")) return "L ── ε";
        return nombre;
    }

    private void dibujar(StringBuilder salida, String sangria) {
        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimo = i == hijos.size() - 1;
            Nodo hijo = hijos.get(i);
            salida.append(sangria).append(ultimo ? "└─ " : "├─ ").append(hijo.etiqueta()).append('\n');
            hijo.dibujar(salida, sangria + (ultimo ? "   " : "│  "));
        }
    }
}
