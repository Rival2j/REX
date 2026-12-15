package rex;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import java_cup.runtime.Symbol;
import rex.arbol.Nodo;
import rex.errores.Errores;

/** Ejecuta el análisis. Lo usan la terminal (Main) y la web (Web). */
public class Analizador {
    public record Token(int linea, int columna, String nombre, String lexema) {}
    public record Resultado(List<Token> tokens, Nodo arbol, Errores errores) {}

    public static Resultado analizar(String codigo) throws IOException {
        List<Token> tokens = new ArrayList<>();
        // Primera pasada: solo tokens; sus errores se reportan en la segunda
        Lexer lexer = new Lexer(new StringReader(codigo), new Errores());
        Symbol t;
        while ((t = lexer.next_token()).sym != sym.EOF) {
            tokens.add(new Token(t.left, t.right, sym.terminalNames[t.sym], (String) t.value));
        }

        Errores errores = new Errores();
        Nodo arbol = null;
        try {
            Symbol raiz = new parser(new Lexer(new StringReader(codigo), errores), errores).parse();
            if (raiz != null && raiz.value instanceof Nodo n) arbol = n;
        } catch (Exception e) {
            errores.sintactico("No se pudo completar el análisis: " + e.getMessage(), 1, 1);
        }
        return new Resultado(tokens, arbol, errores);
    }
}
