package proves;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Comprova l'API contra l'aplicació en marxa, i mira dins MySQL, amb JDBC, què s'ha guardat.
 * Amb MySQL i MaterialApplication en marxa, clic dret damunt aquesta classe > Run.
 * Es pot executar tantes vegades com vulgueu, encara que l'API no validi res: en acabar,
 * deixa la taula equip com la deixa data.sql, amb els cinc equips de l'inici i cap més.
 */
public class ProvaApi {

    static final String BASE = "http://localhost:8080/api/equips";
    static final String BD = "jdbc:mysql://localhost:3307/api_material_val";
    static final String DADES = """
            INSERT IGNORE INTO equip (id, codi, tipus, descripcio, disponible, preu, data_alta) VALUES
                (1, 'PORT-01', 'portatil', 'Lenovo, aula 204', TRUE, 649.00, '2025-09-01'),
                (2, 'PORT-02', 'portatil', 'Lenovo, aula 204', FALSE, 649.00, '2025-09-01'),
                (3, 'PROJ-01', 'projector', 'Epson, carro 1', TRUE, 420.00, '2024-10-15'),
                (4, 'TAUL-01', 'tauleta', 'iPad, armari del departament', TRUE, 379.00, '2026-01-20'),
                (5, 'PORT-03', 'portatil', 'HP, armari del departament', TRUE, 712.50, '2026-09-07')""";
    static final HttpClient CLIENT = HttpClient.newHttpClient();
    static int bones, total, seguent = 10;
    static Connection bd;

    public static void main(String[] args) throws Exception {
        try {
            peticio("GET", "", null);
        } catch (IOException e) {
            System.out.println("L'aplicació no respon a " + BASE + ". L'heu engegada? Si no arrenca, mirau el log.");
            return;
        }
        try {
            bd = DriverManager.getConnection(BD, "dwes", "dwes");
        } catch (SQLException e) {
            System.out.println("No es pot obrir " + BD + ": " + e.getMessage().lines().findFirst().orElse(""));
            System.out.println("Si diu Communications link failure, MySQL no està en marxa: docker compose up -d mysql, dins la base");
            return;
        }
        try {
            neteja();
            part(1); part1(); fi();
            part(2); part2(); fi();
            part(3); part3(); fi();
        } finally {
            neteja();
            bd.close();
        }
    }

    // ── Part 1: les anotacions i @Valid. Les dades dolentes són un 400, i no arriben a MySQL
    static void part1() throws Exception {
        comprova("POST {} dona 400, i no 500", peticio("POST", "", "{}").statusCode() == 400);
        String codi = codi();
        comprova("un codi com port-1 dona 400", peticio("POST", "", equip("port-1", "portatil", "", "100")).statusCode() == 400);
        comprova("el tipus mòbil dona 400", peticio("POST", "", equip(codi, "mòbil", "", "100")).statusCode() == 400);
        comprova("un preu negatiu dona 400", peticio("POST", "", equip(codi, "tauleta", "", "-5")).statusCode() == 400);
        comprova("un preu amb tres decimals dona 400", peticio("POST", "", equip(codi, "tauleta", "", "12.345")).statusCode() == 400);
        comprova("una descripció de 101 caràcters dona 400",
                peticio("POST", "", equip(codi, "tauleta", "x".repeat(101), "100")).statusCode() == 400);
        comprova("i cap d'aquests no és a la taula", "0".equals(valor("SELECT COUNT(*) FROM equip WHERE codi IN (?, 'port-1')", codi)));
        codi = codi();
        comprova("un equip correcte, amb els valors màxims, dona 201: " + codi + ", 100 caràcters i 99999.99",
                peticio("POST", "", equip(codi, "tauleta", "x".repeat(100), "99999.99")).statusCode() == 201);
        comprova("el PUT també valida: PUT /api/equips/PORT-02 amb el preu a 0 dona 400, i PORT-02 no canvia",
                peticio("PUT", "/PORT-02", equip("PORT-02", "portatil", "Lenovo, aula 204", "0")).statusCode() == 400
                        && "649.00".equals(valor("SELECT preu FROM equip WHERE codi = 'PORT-02'")));
    }

    // ── Part 2: la resposta d'error. Un objecte JSON amb un missatge per cada camp que falla
    static void part2() throws Exception {
        HttpResponse<String> r = peticio("POST", "", "{}");
        String b = compacte(r.body());
        comprova("POST {}: un 400 amb un JSON", r.statusCode() == 400
                && r.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        comprova("amb \"codi\": \"El codi és obligatori\"", diu(b, "codi", "El codi és obligatori"));
        comprova("amb \"tipus\": \"El tipus és obligatori\"", diu(b, "tipus", "El tipus és obligatori"));
        comprova("amb \"preu\": \"El preu és obligatori\"", diu(b, "preu", "El preu és obligatori"));
        comprova("i res de la descripció, que no és obligatòria", !b.contains("descripcio"));
        b = compacte(peticio("POST", "", equip("proj3", "mòbil", "", "-10")).body());
        comprova("un codi mal escrit: \"El codi ha de ser com PORT-01\"", diu(b, "codi", "El codi ha de ser com PORT-01"));
        comprova("un tipus que no hi és: \"El tipus ha de ser portatil, projector o tauleta\"",
                diu(b, "tipus", "El tipus ha de ser portatil, projector o tauleta"));
        comprova("un preu negatiu: \"El preu ha de ser positiu\"", diu(b, "preu", "El preu ha de ser positiu"));
        b = compacte(peticio("POST", "", equip(codi(), "tauleta", "x".repeat(101), "12.345")).body());
        comprova("massa decimals: \"El preu pot tenir com a molt 5 xifres i 2 decimals\"",
                diu(b, "preu", "El preu pot tenir com a molt 5 xifres i 2 decimals"));
        comprova("una descripció massa llarga: \"La descripció no pot passar de 100 caràcters\"",
                diu(b, "descripcio", "La descripció no pot passar de 100 caràcters"));
    }

    // ── Part 3: una regla del servei. Un equip prestat no es pot esborrar
    static void part3() throws Exception {
        comprova("DELETE /api/equips/PORT-02, que està prestat, dona 409", peticio("DELETE", "/PORT-02", null).statusCode() == 409);
        comprova("i PORT-02 continua a la taula", "1".equals(valor("SELECT COUNT(*) FROM equip WHERE codi = 'PORT-02'")));
        String codi = codi();
        peticio("POST", "", equip(codi, "projector", "Creat per ProvaApi", "300"));
        peticio("POST", "/" + codi + "/prestec", null);
        comprova("un equip nou, " + codi + ", que acabam de prestar: DELETE dona 409",
                peticio("DELETE", "/" + codi, null).statusCode() == 409);
        peticio("DELETE", "/" + codi + "/prestec", null);
        comprova("quan es torna, DELETE dona 204, i ja no és a la taula", peticio("DELETE", "/" + codi, null).statusCode() == 204
                && "0".equals(valor("SELECT COUNT(*) FROM equip WHERE codi = ?", codi)));
        comprova("DELETE /api/equips/PORT-99 continua donant 404", peticio("DELETE", "/PORT-99", null).statusCode() == 404);
        comprova("POST amb el codi PORT-01, que ja hi és, continua donant 409",
                peticio("POST", "", equip("PORT-01", "portatil", "Repetit", "100")).statusCode() == 409);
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

    /** Un codi que no és de cap equip: PROV-10, PROV-11... */
    static String codi() {
        return "PROV-" + seguent++;
    }

    static String equip(String codi, String tipus, String descripcio, String preu) {
        return """
                {"codi": "%s", "tipus": "%s", "descripcio": "%s", "preu": %s}""".formatted(codi, tipus, descripcio, preu);
    }

    /** Si el JSON du aquest camp amb aquest missatge. */
    static boolean diu(String json, String camp, String missatge) {
        return json.contains(compacte("\"" + camp + "\":\"" + missatge + "\""));
    }

    static String compacte(String json) {
        return json.replace(" ", "");
    }

    /** Un INSERT, UPDATE o DELETE directe a MySQL. */
    static void sql(String sql, Object... parametres) throws SQLException {
        try (PreparedStatement ps = bd.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            ps.executeUpdate();
        }
    }

    /** La primera columna de la primera fila. Null si no n'hi ha cap, o si la consulta falla. */
    static String valor(String sql, Object... parametres) {
        try (PreparedStatement ps = bd.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    /** Deixa la taula com la deixa data.sql: els cinc equips de l'inici, com eren, i cap més. */
    static void neteja() throws SQLException {
        sql("DELETE FROM equip");
        sql(DADES);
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
