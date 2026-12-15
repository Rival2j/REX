package rex.semantico;

import java.util.List;

import rex.arbol.Nodo;
import rex.errores.Errores;

/** Recorre el árbol, llena la tabla de símbolos y revisa los tipos. */
public class Semantico {
    // Orden de menor a mayor: se puede pasar a la derecha, nunca a la izquierda
    private static final List<String> NUMERICOS = List.of("lilint", "int", "biggie", "float", "double");
    private static final String DESCONOCIDO = "?";

    private final TablaSimbolos tabla = new TablaSimbolos();
    private final Errores errores;

    public Semantico(Errores errores) {
        this.errores = errores;
    }

    public TablaSimbolos revisar(Nodo raiz) {
        visitar(raiz);
        return tabla;
    }

    private void visitar(Nodo n) {
        switch (n.nombre) {
            case "D" -> declaracion(n);
            case "A" -> {
                Nodo id = n.hijos.get(0);
                String destino = variable(id);
                asignar(destino, expresion(n.hijos.get(2)), id);
            }
            case "C" -> condicion(n);
            case "R" -> expresion(n.hijos.get(1));
            case "B" -> {
                tabla.abrirAmbito();
                n.hijos.forEach(this::visitar);
                tabla.cerrarAmbito();
            }
            default -> n.hijos.forEach(this::visitar);
        }
    }

    private void declaracion(Nodo n) {
        // T tiene un solo hijo, por ejemplo TIPO_LIL
        String token = n.hijos.get(0).hijos.get(0).nombre;
        String tipo = token.equals("TIPO_LIL") ? "lilint" : token.substring(5).toLowerCase();
        Nodo id = n.hijos.get(1);
        // El valor se revisa antes de declarar: int x = x; es error
        if (n.hijos.size() == 5) asignar(tipo, expresion(n.hijos.get(3)), id);
        if (!tabla.declarar(id.lexema, tipo, id.linea, id.columna)) {
            error("S02", "La variable '" + id.lexema + "' ya fue declarada en este bloque", id);
        }
    }

    private String variable(Nodo id) {
        var s = tabla.buscar(id.lexema);
        if (s != null) return s.tipo();
        error("S01", "Variable no declarada: " + id.lexema, id);
        return DESCONOCIDO;
    }

    private boolean compatible(String destino, String origen) {
        if (destino.equals(DESCONOCIDO) || origen.equals(DESCONOCIDO) || destino.equals(origen)) return true;
        if (destino.equals("string") && origen.equals("char")) return true;
        int d = NUMERICOS.indexOf(destino), o = NUMERICOS.indexOf(origen);
        return d >= 0 && o >= 0 && o <= d;
    }

    private void asignar(String destino, String origen, Nodo donde) {
        if (!compatible(destino, origen)) {
            error("S03", "No se puede asignar " + origen + " a " + destino, donde);
        }
    }

    private void condicion(Nodo n) {
        String a = expresion(n.hijos.get(0));
        String b = expresion(n.hijos.get(2));
        Nodo op = n.hijos.get(1);
        boolean valida = op.nombre.equals("OP_IGUAL")
                ? compatible(a, b) || compatible(b, a)
                : esNumero(a) && esNumero(b);
        if (!valida) error("S04", "No se puede comparar " + a + " con " + b, op);
    }

    private boolean esNumero(String tipo) {
        return tipo.equals(DESCONOCIDO) || NUMERICOS.contains(tipo);
    }

    /** Devuelve el tipo de un nodo E, M, Q o F. */
    private String expresion(Nodo n) {
        if (n.nombre.equals("F")) return factor(n);
        if (n.hijos.size() == 1) return expresion(n.hijos.get(0));

        String a = expresion(n.hijos.get(0));
        String b = expresion(n.hijos.get(2));
        if (!esNumero(a) || !esNumero(b)) {
            error("S04", "Operación no válida entre " + a + " y " + b, n.hijos.get(1));
            return DESCONOCIDO;
        }
        if (a.equals(DESCONOCIDO) || b.equals(DESCONOCIDO)) return DESCONOCIDO;
        return NUMERICOS.indexOf(a) >= NUMERICOS.indexOf(b) ? a : b;
    }

    private String factor(Nodo n) {
        Nodo primero = n.hijos.get(0);
        if (primero.nombre.equals("PAR_ABRE")) return expresion(n.hijos.get(1));
        if (n.hijos.size() == 3) {
            // ID.ID o ID->ID: los nodos no declaran campos, su tipo se desconoce
            String tipo = variable(primero);
            if (!tipo.equals("node") && !tipo.equals(DESCONOCIDO)) {
                error("S05", "'" + primero.lexema + "' no es de tipo node", primero);
            }
            return DESCONOCIDO;
        }
        return switch (primero.nombre) {
            case "ID" -> variable(primero);
            case "LIT_ENTERO" -> tipoEntero(Long.parseLong(primero.lexema));
            case "LIT_REAL" -> Float.isFinite(Float.parseFloat(primero.lexema)) ? "float" : "double";
            case "LIT_CADENA" -> esCaracter(primero.lexema) ? "char" : "string";
            default -> "bool";
        };
    }

    // Un entero toma el tipo más pequeño donde cabe
    private String tipoEntero(long v) {
        if (v <= Byte.MAX_VALUE) return "lilint";
        return v <= Integer.MAX_VALUE ? "int" : "biggie";
    }

    private boolean esCaracter(String lexema) {
        String texto = lexema.substring(1, lexema.length() - 1);
        return texto.length() == 1 || texto.length() == 2 && texto.startsWith("\\");
    }

    private void error(String codigo, String mensaje, Nodo n) {
        errores.semantico(codigo, mensaje, n.linea, n.columna);
    }
}
