package rex;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Uso: Main <archivo.rex>");
            return;
        }
        var r = Analizador.analizar(Files.readString(Path.of(args[0])));

        System.out.println("=== TOKENS ===");
        for (var t : r.tokens()) {
            System.out.printf("%3d:%-3d %-18s %s%n", t.linea(), t.columna(), t.nombre(), t.lexema());
        }
        System.out.println("\n=== SÍMBOLOS ===");
        for (var s : r.simbolos()) {
            System.out.printf("%-20s %-8s ámbito %d, línea %d%n", s.nombre(), s.tipo(), s.ambito(), s.linea());
        }
        if (r.errores().hayErrores()) {
            System.out.println("\n=== ERRORES ===");
            r.errores().imprimir();
        } else {
            System.out.println("\n=== ÁRBOL ===");
            System.out.print(r.arbol());
            System.out.println("\nAnálisis correcto.");
        }
    }
}
