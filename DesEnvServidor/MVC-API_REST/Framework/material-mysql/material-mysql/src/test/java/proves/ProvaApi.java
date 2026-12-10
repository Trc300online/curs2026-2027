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
 * Comprova l'API contra l'aplicació en marxa, i mira dins MySQL, amb JDBC, si les dades hi són de veres.
 * Amb MySQL i MaterialApplication en marxa, clic dret damunt aquesta classe > Run.
 * Es pot executar tantes vegades com vulgueu: en acabar, esborra els equips que ha creat
 * i torna a posar els cinc de l'inici, si n'hi falta cap.
 */
public class ProvaApi {

    static final String BASE = "http://localhost:8080/api/equips";
    static final String BD = "jdbc:mysql://localhost:3307/api_material";
    static final String DADES = """
            INSERT IGNORE INTO equip (id, codi, tipus, descripcio, disponible) VALUES
                (1, 'PORT-01', 'portatil', 'Lenovo, aula 204', TRUE),
                (2, 'PORT-02', 'portatil', 'Lenovo, aula 204', FALSE),
                (3, 'PROJ-01', 'projector', 'Epson, carro 1', TRUE),
                (4, 'TAUL-01', 'tauleta', 'iPad, armari del departament', TRUE),
                (5, 'PORT-03', 'portatil', 'HP, armari del departament', TRUE)""";
    static final String SUFIX = String.valueOf(System.nanoTime() % 1_000_000);
    static final HttpClient CLIENT = HttpClient.newHttpClient();
    static int bones, total;
    static Connection bd;           // La connexió amb MySQL, si la part 1 l'ha poguda obrir

    public static void main(String[] args) throws Exception {
        try {
            peticio("GET", "", null);
        } catch (IOException e) {
            System.out.println("L'aplicació no respon a " + BASE + ". L'heu engegada? Si no arrenca, mirau el log.");
            return;
        }
        part(1);
        boolean taula = part1();
        fi();
        if (!taula) {
            System.out.println("\nSense la taula equip, les altres parts no es poden comprovar.");
            return;
        }
        try {
            neteja();
            part(2); part2(); fi();
            part(3); part3(); fi();
            part(4); part4(); fi();
            part(5); System.out.println("  (si acabau abans)"); part5(); fi();
        } finally {
            neteja();
            bd.close();
        }
    }

    // ── Part 1: la connexió. Torna fals si no es pot mirar dins la taula
    static boolean part1() {
        boolean driver;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driver = true;
        } catch (ClassNotFoundException e) {
            driver = false;
        }
        comprova("el pom.xml du mysql-connector-j (si l'acabau d'afegir, recarregau Maven)", driver);
        if (driver) {
            try {
                bd = DriverManager.getConnection(BD, "dwes", "dwes");
            } catch (SQLException e) {
                System.out.println("  MySQL diu: " + e.getMessage().lines().findFirst().orElse(""));
                System.out.println("  Si diu Communications link failure, MySQL no està en marxa: docker compose up -d mysql, dins la base");
            }
        }
        comprova("la base de dades api_material existeix: l'aplicació la crea en arrencar", bd != null);
        boolean taula = bd != null && "5".equals(valor(
                "SELECT COUNT(*) FROM equip WHERE codi IN ('PORT-01', 'PORT-02', 'PROJ-01', 'TAUL-01', 'PORT-03')"));
        comprova("la taula equip té els cinc equips de data.sql", taula);
        return taula;
    }

    // ── Part 2: llegir de MySQL. Posa un equip directament a la taula, i l'ha de trobar l'API
    static void part2() throws Exception {
        String codi = "PROVA-M" + SUFIX;
        sql("INSERT INTO equip (codi, tipus, descripcio, disponible) VALUES (?, 'tauleta', 'Inserida per ProvaApi', TRUE)", codi);
        HttpResponse<String> r = peticio("GET", "/" + codi, null);
        comprova("un equip que només és a la taula: GET /api/equips/" + codi + " dona 200", r.statusCode() == 200 && r.body().contains(codi));
        comprova("també surt a GET /api/equips?tipus=tauleta", peticio("GET", "?tipus=tauleta", null).body().contains(codi));
        String disponibles = peticio("GET", "/disponibles", null).body();
        comprova("i a GET /api/equips/disponibles, sense PORT-02, que està prestat", disponibles.contains(codi) && !disponibles.contains("PORT-02"));
        comprova("cada equip du el seu id de MySQL: PORT-01 té l'id 1", compacte(peticio("GET", "/PORT-01", null).body()).matches(".*\"id\":1[,}].*"));
        sql("DELETE FROM equip WHERE codi = ?", codi);
    }

    // ── Part 3: crear, modificar i esborrar, i mirar a la taula que s'ha fet
    static void part3() throws Exception {
        String codi = "PROVA-" + SUFIX;
        HttpResponse<String> r = peticio("POST", "", equip(codi, "tauleta", "Creada per ProvaApi", true, ""));
        comprova("POST dona 201, amb l'equip creat", r.statusCode() == 201 && r.body().contains(codi));
        comprova("i l'equip és a la taula equip", codi.equals(valor("SELECT codi FROM equip WHERE codi = ?", codi)));
        String abans = valor("SELECT COUNT(*) FROM equip");
        r = peticio("POST", "", equip("PORT-01", "portatil", "Repetit", true, ""));
        comprova("POST amb el codi PORT-01, que ja hi és, dona 409, i la taula no canvia",
                r.statusCode() == 409 && abans != null && abans.equals(valor("SELECT COUNT(*) FROM equip"))
                        && !"Repetit".equals(valor("SELECT descripcio FROM equip WHERE codi = 'PORT-01'")));
        String altre = "PROVA-I" + SUFIX;
        r = peticio("POST", "", equip(altre, "tauleta", "Amb un id", true, "\"id\": 1, "));
        comprova("POST amb \"id\": 1 crea un equip nou, i PORT-01 continua a la taula, amb l'id 1",
                r.statusCode() == 201 && altre.equals(valor("SELECT codi FROM equip WHERE codi = ?", altre))
                        && "PORT-01".equals(valor("SELECT codi FROM equip WHERE id = 1")));
        sql("DELETE FROM equip WHERE codi = ?", altre);    // Si ha trepitjat PORT-01, el torna a posar
        sql(DADES);

        r = peticio("PUT", "/" + codi, equip(codi, "tauleta", "Modificada per ProvaApi", false, ""));
        comprova("PUT dona 200, amb l'equip modificat", r.statusCode() == 200 && r.body().contains("Modificada"));
        comprova("i el canvi és a la taula. Si no hi és, mirau @Transactional",
                "Modificada per ProvaApi".equals(valor("SELECT descripcio FROM equip WHERE codi = ?", codi))
                        && "0".equals(valor("SELECT disponible FROM equip WHERE codi = ?", codi)));
        comprova("PUT /api/equips/PORT-99 dona 404", peticio("PUT", "/PORT-99", equip("PORT-99", "portatil", "", true, "")).statusCode() == 404);

        r = peticio("DELETE", "/" + codi, null);
        if (r.statusCode() == 500) {
            System.out.println("  El DELETE ha donat un 500. La causa és al log de l'aplicació, al final del missatge d'error");
        }
        comprova("DELETE dona 204, i l'equip ja no és a la taula",
                r.statusCode() == 204 && valor("SELECT codi FROM equip WHERE codi = ?", codi) == null);
        comprova("DELETE una altra vegada dona 404", peticio("DELETE", "/" + codi, null).statusCode() == 404);
    }

    // ── Part 4: prestar i tornar. Usa PORT-03, i el deixa disponible
    static void part4() throws Exception {
        sql("UPDATE equip SET disponible = TRUE WHERE codi = 'PORT-03'");     // per si una execució anterior l'havia deixat prestat
        HttpResponse<String> r = peticio("POST", "/PORT-03/prestec", null);
        comprova("POST /api/equips/PORT-03/prestec dona 204, i a la taula PORT-03 ja no està disponible",
                r.statusCode() == 204 && "0".equals(valor("SELECT disponible FROM equip WHERE codi = 'PORT-03'")));
        comprova("prestar-lo una altra vegada dona 409", peticio("POST", "/PORT-03/prestec", null).statusCode() == 409);
        r = peticio("DELETE", "/PORT-03/prestec", null);
        comprova("DELETE /api/equips/PORT-03/prestec dona 204, i a la taula torna a estar disponible",
                r.statusCode() == 204 && "1".equals(valor("SELECT disponible FROM equip WHERE codi = 'PORT-03'")));
        comprova("tornar-lo una altra vegada dona 409", peticio("DELETE", "/PORT-03/prestec", null).statusCode() == 409);
        comprova("prestar PORT-99, que no existeix, dona 404", peticio("POST", "/PORT-99/prestec", null).statusCode() == 404);
        sql("UPDATE equip SET disponible = TRUE WHERE codi = 'PORT-03'");
    }

    // ── Part 5: si acabau abans. Cercar per la descripció
    static void part5() throws Exception {
        String b = peticio("GET", "?text=ARMARI", null).body();
        comprova("GET /api/equips?text=ARMARI: TAUL-01 i PORT-03, i cap més", b.contains("TAUL-01") && b.contains("PORT-03") && quants(b) == 2);
        b = peticio("GET", "?tipus=portatil&text=lenovo", null).body();
        comprova("GET /api/equips?tipus=portatil&text=lenovo: PORT-01 i PORT-02, i cap més", b.contains("PORT-01") && b.contains("PORT-02") && quants(b) == 2);
        b = peticio("GET", "?tipus=projector", null).body();
        comprova("GET /api/equips?tipus=projector continua funcionant", b.contains("PROJ-01") && !b.contains("PORT-"));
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

    static String equip(String codi, String tipus, String descripcio, boolean disponible, String abans) {
        return """
                {%s"codi": "%s", "tipus": "%s", "descripcio": "%s", "disponible": %b}""".formatted(abans, codi, tipus, descripcio, disponible);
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

    /** Esborra el que han creat les proves, i torna a posar els equips de l'inici que faltin. */
    static void neteja() throws SQLException {
        sql("DELETE FROM equip WHERE codi LIKE 'PROVA-%'");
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
