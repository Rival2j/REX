package rex;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import rex.arbol.Nodo;

/** Servidor local: entrega la página y analiza el código que recibe. */
public class Web {
    private static final int LIMITE = 100_000;

    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", puerto), 0);
        servidor.createContext("/", Web::pagina);
        servidor.createContext("/ejemplos", Web::ejemplos);
        servidor.createContext("/analizar", Web::analizar);
        servidor.start();
        System.out.println("REX en http://localhost:" + puerto + "  (Ctrl+C para detener)");
        // exec:java termina al salir de main, así que se espera aquí
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            servidor.stop(0);
        }
    }

    private static void pagina(HttpExchange x) throws IOException {
        try (var in = Web.class.getResourceAsStream("/index.html")) {
            responder(x, 200, "text/html", in.readAllBytes());
        }
    }

    private static void ejemplos(HttpExchange x) throws IOException {
        if (!x.getRequestMethod().equals("GET")) {
            responder(x, 405, "text/plain", new byte[0]);
            return;
        }
        Path carpeta = Path.of("ejemplos");
        String json = "[]";
        if (Files.isDirectory(carpeta)) {
            try (var flujo = Files.list(carpeta)) {
                json = flujo.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().endsWith(".rex"))
                        .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                        .map(Web::ejemploJson)
                        .collect(Collectors.joining(",", "[", "]"));
            }
        }
        responder(x, 200, "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private static String ejemploJson(Path archivo) {
        try {
            String nombre = archivo.getFileName().toString();
            String codigo = Files.readString(archivo, StandardCharsets.UTF_8);
            return "{\"nombre\":" + texto(nombre) + ",\"codigo\":" + texto(codigo) + "}";
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static void analizar(HttpExchange x) throws IOException {
        if (!x.getRequestMethod().equals("POST")) {
            responder(x, 405, "text/plain", new byte[0]);
            return;
        }
        byte[] cuerpo = x.getRequestBody().readNBytes(LIMITE + 1);
        if (cuerpo.length > LIMITE) {
            responder(x, 413, "text/plain", new byte[0]);
            return;
        }
        var r = Analizador.analizar(new String(cuerpo, StandardCharsets.UTF_8));
        String tokens = r.tokens().stream()
                .map(t -> "[" + t.linea() + "," + t.columna() + "," + texto(t.nombre()) + "," + texto(t.lexema()) + "]")
                .collect(Collectors.joining(",", "[", "]"));
        String errores = r.errores().lista().stream()
                .map(e -> "[" + texto(e.tipo()) + "," + texto(e.codigo()) + "," + texto(e.mensaje())
                        + "," + e.linea() + "," + e.columna() + "]")
                .collect(Collectors.joining(",", "[", "]"));
        String simbolos = r.simbolos().stream()
                .map(s -> "[" + texto(s.nombre()) + "," + texto(s.tipo()) + "," + s.ambito() + "," + s.linea() + "]")
                .collect(Collectors.joining(",", "[", "]"));
        String json = "{\"tokens\":" + tokens + ",\"errores\":" + errores
                + ",\"simbolos\":" + simbolos + ",\"arbol\":" + nodo(r.arbol()) + "}";
        responder(x, 200, "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private static String nodo(Nodo n) {
        if (n == null) return "null";
        return "{\"n\":" + texto(n.nombre) + ",\"l\":" + (n.lexema == null ? "null" : texto(n.lexema))
                + ",\"h\":" + n.hijos.stream().map(Web::nodo).collect(Collectors.joining(",", "[", "]")) + "}";
    }

    private static String texto(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 32) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    private static void responder(HttpExchange x, int estado, String tipo, byte[] datos) throws IOException {
        x.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
        x.sendResponseHeaders(estado, datos.length == 0 ? -1 : datos.length);
        try (x; var out = x.getResponseBody()) {
            out.write(datos);
        }
    }
}
