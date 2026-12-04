package proves;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Comprova l'API contra l'aplicació en marxa.
 * Amb MaterialApplication executant-se, clic dret damunt aquesta classe > Run. Es pot executar tantes vegades com vulgueu:
 * l'equip que crea a la part 1 el modifica a la part 2 i l'esborra a la part 3.
 */
public class ProvaApi {

    static final String BASE = "http://localhost:8080/api/equips";
    static final HttpClient CLIENT = HttpClient.newHttpClient();
    static int bones, total;
    static String nou;          // El codi de l'equip que crea la part 1, si s'ha creat

    public static void main(String[] args) throws Exception {
        try {
            peticio("GET", "", null);
        } catch (java.io.IOException e) {
            System.out.println("L'aplicació no respon a " + BASE + ". L'heu engegada? Si no arrenca, mirau el log.");
            return;
        }
        part(1); part1(); fi();
        part(2); part2(); fi();
        part(3); part3(); fi();
        part(4); System.out.println("  (si acabau abans)"); part4(); fi();
    }

    // ── Part 1: crear
    static void part1() throws Exception {
        String codi = "PROVA-" + System.nanoTime() % 1_000_000;
        HttpResponse<String> r = peticio("POST", "", equip(codi, "tauleta", "Creada per ProvaApi", true));
        nou = r.statusCode() == 201 ? codi : null;
        comprova("POST dona 201, en JSON, amb l'equip creat", nou != null && json(r) && r.body().contains(codi));
        String location = r.headers().firstValue("Location").orElse("");
        comprova("la capçalera Location és la URL de l'equip nou", location.endsWith("/api/equips/" + codi));
        comprova("GET de l'equip nou dona 200", peticio("GET", "/" + codi, null).statusCode() == 200);
        int abans = quants();
        r = peticio("POST", "", equip("PORT-01", "portatil", "Repetit", true));
        comprova("POST amb el codi PORT-01, que ja hi és, dona 409", r.statusCode() == 409);
        comprova("i no s'ha creat ni canviat res", quants() == abans && !peticio("GET", "/PORT-01", null).body().contains("Repetit"));
    }

    // ── Part 2: modificar
    static void part2() throws Exception {
        if (nou == null) {
            System.out.println("  Aquesta part necessita la part 1: l'equip que crea és el que modifica.");
        }
        HttpResponse<String> r = nou == null ? null : peticio("PUT", "/" + nou, equip(nou, "tauleta", "Modificada per ProvaApi", false));
        comprova("PUT dona 200, amb l'equip modificat", r != null && r.statusCode() == 200 && json(r) && r.body().contains("Modificada"));
        r = nou == null ? null : peticio("GET", "/" + nou, null);
        comprova("i el canvi s'ha guardat", r != null && r.body().contains("Modificada") && r.body().replace(" ", "").contains("\"disponible\":false"));
        comprova("PUT /api/equips/PORT-99 dona 404", peticio("PUT", "/PORT-99", equip("PORT-99", "portatil", "", true)).statusCode() == 404);
    }

    // ── Part 3: esborrar
    static void part3() throws Exception {
        if (nou == null) {
            System.out.println("  Aquesta part necessita la part 1: l'equip que crea és el que esborra.");
        }
        HttpResponse<String> r = nou == null ? null : peticio("DELETE", "/" + nou, null);
        comprova("DELETE dona 204, sense cos", r != null && r.statusCode() == 204 && r.body().isEmpty());
        comprova("DELETE una altra vegada dona 404", nou != null && peticio("DELETE", "/" + nou, null).statusCode() == 404);
        comprova("i GET dona 404", nou != null && peticio("GET", "/" + nou, null).statusCode() == 404);
    }

    // ── Part 4: si acabau abans. Usa PORT-03, i el deixa disponible
    static void part4() throws Exception {
        peticio("DELETE", "/PORT-03/prestec", null);        // per si una execució anterior l'havia deixat prestat
        HttpResponse<String> r = peticio("POST", "/PORT-03/prestec", null);
        comprova("POST /api/equips/PORT-03/prestec dona 204", r.statusCode() == 204);
        comprova("i ara PORT-03 no està disponible", peticio("GET", "/PORT-03", null).body().replace(" ", "").contains("\"disponible\":false"));
        comprova("prestar-lo una altra vegada dona 409", peticio("POST", "/PORT-03/prestec", null).statusCode() == 409);
        comprova("DELETE /api/equips/PORT-03/prestec dona 204", peticio("DELETE", "/PORT-03/prestec", null).statusCode() == 204);
        comprova("tornar-lo una altra vegada dona 409", peticio("DELETE", "/PORT-03/prestec", null).statusCode() == 409);
        comprova("prestar PORT-99, que no existeix, dona 404", peticio("POST", "/PORT-99/prestec", null).statusCode() == 404);
    }

    // ── Ajudes
    static HttpResponse<String> peticio(String metode, String ruta, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + ruta)).header("Accept", "application/json");
        if (json != null) {
            b.header("Content-Type", "application/json").method(metode, HttpRequest.BodyPublishers.ofString(json));
        } else {
            b.method(metode, HttpRequest.BodyPublishers.noBody());
        }
        return CLIENT.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    static String equip(String codi, String tipus, String descripcio, boolean disponible) {
        return """
                {"codi": "%s", "tipus": "%s", "descripcio": "%s", "disponible": %b}""".formatted(codi, tipus, descripcio, disponible);
    }

    static boolean json(HttpResponse<String> r) {
        return r.headers().firstValue("Content-Type").orElse("").startsWith("application/json");
    }

    static int quants() throws Exception {
        return peticio("GET", "", null).body().split("\"codi\"", -1).length - 1;
    }

    static void part(int n) {
        bones = 0;
        total = 0;
        System.out.println("\nPart " + n);
    }

    static void comprova(String que, boolean be) {
        total++;
        if (be) bones++;
        System.out.println((be ? "  [OK]     " : "  [FALLA]  ") + que);
    }

    static void fi() {
        System.out.println("Part: " + bones + " de " + total);
    }
}
