package rex.semantico;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tabla de símbolos con un ámbito por cada bloque. */
public class TablaSimbolos {
    public record Simbolo(String nombre, String tipo, int ambito, int linea, int columna) {}

    private final Deque<Map<String, Simbolo>> ambitos = new ArrayDeque<>();
    // Guarda todos los símbolos, aunque su bloque ya se haya cerrado
    private final List<Simbolo> todos = new ArrayList<>();

    public TablaSimbolos() {
        abrirAmbito();
    }

    public void abrirAmbito() {
        ambitos.push(new HashMap<>());
    }

    public void cerrarAmbito() {
        ambitos.pop();
    }

    /** Devuelve false si el nombre ya existe en el ámbito actual. */
    public boolean declarar(String nombre, String tipo, int linea, int columna) {
        Simbolo s = new Simbolo(nombre, tipo, ambitos.size(), linea, columna);
        if (ambitos.peek().putIfAbsent(nombre, s) != null) return false;
        todos.add(s);
        return true;
    }

    /** Busca del ámbito más interno al global. */
    public Simbolo buscar(String nombre) {
        for (var ambito : ambitos) {
            Simbolo s = ambito.get(nombre);
            if (s != null) return s;
        }
        return null;
    }

    public List<Simbolo> todos() {
        return todos;
    }
}
