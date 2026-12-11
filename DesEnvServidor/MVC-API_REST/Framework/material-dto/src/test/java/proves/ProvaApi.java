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
import java.time.LocalDate;

/**
 * Comprova l'API contra l'aplicació en marxa, i mira dins MySQL, amb JDBC, el que el JSON ja no mostra.
 * Amb MySQL i MaterialApplication en marxa, clic dret damunt aquesta classe > Run.
 * Es pot executar tantes vegades com vulgueu: en acabar, esborra els equips que ha creat
 * i torna a deixar els cinc de l'inici com eren.
 */
public class ProvaApi {

    static final String BASE = "http://localhost:8080/api/equips";
    static final String BD = "jdbc:mysql://localhost:3307/api_material_dto";
    static final String DADES = """
            INSERT IGNORE INTO equip (id, codi, tipus, descripcio, disponible, preu, data_alta) VALUES
                (1, 'PORT-01', 'portatil', 'Lenovo, aula 204', TRUE, 649.00, '2025-09-01'),
                (2, 'PORT-02', 'portatil', 'Lenovo, aula 204', FALSE, 649.00, '2025-09-01'),
                (3, 'PROJ-01', 'projector', 'Epson, carro 1', TRUE, 420.00, '2024-10-15'),
                (4, 'TAUL-01', 'tauleta', 'iPad, armari del departament', TRUE, 379.00, '2026-01-20'),
                (5, 'PORT-03', 'portatil', 'HP, armari del departament', TRUE, 712.50, '2026-09-07')""";
    static final String CODI = "PROVA-" + System.nanoTime() % 1_000_000;
    static final String AVUI = LocalDate.now().toString();
    static final HttpClient CLIENT = HttpClient.newHttpClient();
    static int bones, total;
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

    // ── Part 1: la resposta. El client veu la data d'alta, i no veu ni l'id ni el preu
    static void part1() throws Exception {
        HttpResponse<String> r = peticio("GET", "", null);
        String b = compacte(r.body());
        comprova("GET /api/equips dona 200, amb els cinc equips de l'inici", r.statusCode() == 200
                && b.contains("PORT-01") && b.contains("PORT-02") && b.contains("PROJ-01") && b.contains("TAUL-01") && b.contains("PORT-03"));
        comprova("cap equip mostra el preu", !b.contains("\"preu\""));
        comprova("cap equip mostra l'id de MySQL", !b.contains("\"id\""));
        comprova("cada equip du la data d'alta", b.contains("\"dataAlta\":\"2025-09-01\"") && b.contains("\"dataAlta\":\"2024-10-15\""));
        r = peticio("GET", "/PROJ-01", null);
        b = compacte(r.body());
        comprova("GET /api/equips/PROJ-01: 200, sense id ni preu, i amb la data d'alta", r.statusCode() == 200
                && b.contains("PROJ-01") && !b.contains("\"preu\"") && !b.contains("\"id\"") && b.contains("\"dataAlta\":\"2024-10-15\""));
        comprova("GET /api/equips/PORT-99 continua donant 404", peticio("GET", "/PORT-99", null).statusCode() == 404);
        b = compacte(peticio("GET", "/disponibles", null).body());
        comprova("GET /api/equips/disponibles: sense PORT-02, i sense preu", b.contains("PORT-01") && !b.contains("PORT-02") && !b.contains("\"preu\""));
        b = compacte(peticio("GET", "?tipus=portatil&text=lenovo", null).body());
        comprova("GET /api/equips?tipus=portatil&text=lenovo continua funcionant: PORT-01 i PORT-02",
                b.contains("PORT-01") && b.contains("PORT-02") && quants(b) == 2);
    }

    // ── Part 2: la petició, i crear. El client no tria ni l'id, ni si està disponible, ni la data d'alta
    static void part2() throws Exception {
        HttpResponse<String> r = peticio("POST", "", """
                {"id": 1, "codi": "%s", "tipus": "tauleta", "descripcio": "Creada per ProvaApi", "preu": 199.90,
                 "disponible": false, "dataAlta": "2020-01-01"}""".formatted(CODI));
        String b = compacte(r.body());
        comprova("POST dona 201, i Location acaba amb /api/equips/" + CODI, r.statusCode() == 201
                && r.headers().firstValue("Location").orElse("").endsWith("/api/equips/" + CODI));
        comprova("la resposta no du ni l'id ni el preu", r.statusCode() == 201 && !b.contains("\"id\"") && !b.contains("\"preu\""));
        comprova("la resposta du \"disponible\": true i la data d'avui, encara que el JSON deia false i 2020-01-01",
                b.contains("\"disponible\":true") && b.contains("\"dataAlta\":\"" + AVUI + "\""));
        comprova("a la taula: el preu 199.90, disponible i la data d'avui",
                "199.90".equals(valor("SELECT preu FROM equip WHERE codi = ?", CODI))
                        && "1".equals(valor("SELECT disponible FROM equip WHERE codi = ?", CODI))
                        && AVUI.equals(valor("SELECT data_alta FROM equip WHERE codi = ?", CODI)));
        comprova("el \"id\": 1 del JSON no ha tocat PORT-01, que continua a la taula amb l'id 1",
                "PORT-01".equals(valor("SELECT codi FROM equip WHERE id = 1")));
        r = peticio("POST", "", """
                {"codi": "PORT-01", "tipus": "portatil", "descripcio": "Repetit", "preu": 100.00}""");
        comprova("POST amb el codi PORT-01, que ja hi és, continua donant 409", r.statusCode() == 409
                && !"Repetit".equals(valor("SELECT descripcio FROM equip WHERE codi = 'PORT-01'")));
    }

    // ── Part 3: modificar. El PUT canvia el tipus, la descripció i el preu, i res més
    static void part3() throws Exception {
        HttpResponse<String> r = peticio("PUT", "/PORT-02", """
                {"codi": "PORT-22", "tipus": "portatil", "descripcio": "Modificat per ProvaApi", "preu": 599.00,
                 "disponible": true, "dataAlta": "2020-01-01"}""");
        String b = compacte(r.body());
        comprova("PUT /api/equips/PORT-02 dona 200, amb la descripció nova, i sense id ni preu", r.statusCode() == 200
                && r.body().contains("Modificat per ProvaApi") && !b.contains("\"id\"") && !b.contains("\"preu\""));
        comprova("PORT-02 continua prestat, i amb la seva data d'alta: el PUT no les canvia",
                b.contains("\"disponible\":false") && b.contains("\"dataAlta\":\"2025-09-01\""));
        comprova("a la taula: el preu nou, 599.00, i ni disponible ni data_alta han canviat",
                "599.00".equals(valor("SELECT preu FROM equip WHERE codi = 'PORT-02'"))
                        && "0".equals(valor("SELECT disponible FROM equip WHERE codi = 'PORT-02'"))
                        && "2025-09-01".equals(valor("SELECT data_alta FROM equip WHERE codi = 'PORT-02'")));
        comprova("el codi del JSON, PORT-22, no canvia el de l'equip: el codi és el de la URL",
                b.contains("\"codi\":\"PORT-02\"") && "PORT-02".equals(valor("SELECT codi FROM equip WHERE id = 2")));
        comprova("PUT /api/equips/PORT-99 continua donant 404", peticio("PUT", "/PORT-99", """
                {"codi": "PORT-99", "tipus": "portatil", "descripcio": "", "preu": 1.00}""").statusCode() == 404);
        comprova("prestar i tornar PORT-03 continua funcionant: 204 i 204",
                peticio("POST", "/PORT-03/prestec", null).statusCode() == 204
                        && peticio("DELETE", "/PORT-03/prestec", null).statusCode() == 204);
        comprova("DELETE /api/equips/" + CODI + " dona 204", peticio("DELETE", "/" + CODI, null).statusCode() == 204);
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

    static int quants(String json) {
        return json.split("\"codi\"", -1).length - 1;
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

    /** Esborra el que han creat les proves, i deixa els cinc equips de l'inici com eren. */
    static void neteja() throws SQLException {
        sql("DELETE FROM equip WHERE codi LIKE 'PROVA-%'");
        sql("DELETE FROM equip WHERE id <= 5 AND codi NOT IN ('PORT-01', 'PORT-02', 'PROJ-01', 'TAUL-01', 'PORT-03')");
        sql("UPDATE equip SET descripcio = 'Lenovo, aula 204', disponible = FALSE, preu = 649.00, data_alta = '2025-09-01' WHERE codi = 'PORT-02'");
        sql("UPDATE equip SET disponible = TRUE WHERE codi = 'PORT-03'");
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
