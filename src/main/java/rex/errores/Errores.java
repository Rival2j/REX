package rex.errores;

import java.util.ArrayList;
import java.util.List;

public class Errores {
    public record Error(String tipo, String codigo, String mensaje, int linea, int columna) {}

    private final List<Error> lista = new ArrayList<>();

    public void lexico(String codigo, String mensaje, String lexema, int linea, int columna) {
        lista.add(new Error("Léxico", codigo, mensaje + ": " + lexema, linea, columna));
    }

    public void sintactico(String mensaje, int linea, int columna) {
        lista.add(new Error("Sintáctico", "", mensaje, linea, columna));
    }

    public void semantico(String codigo, String mensaje, int linea, int columna) {
        lista.add(new Error("Semántico", codigo, mensaje, linea, columna));
    }

    public boolean hayErrores() {
        return !lista.isEmpty();
    }

    public List<Error> lista() {
        return lista;
    }

    public void imprimir() {
        for (Error e : lista) {
            String codigo = e.codigo().isEmpty() ? "" : " " + e.codigo();
            System.out.printf("[%s%s] línea %d, columna %d: %s%n",
                    e.tipo(), codigo, e.linea(), e.columna(), e.mensaje());
        }
    }
}
