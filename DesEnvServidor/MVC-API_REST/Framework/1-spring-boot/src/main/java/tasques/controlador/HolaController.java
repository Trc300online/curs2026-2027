package tasques.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * El controlador més petit. Ningú no fa new HolaController(): Spring en crea un, només un,
 * i el crida quan arriba un GET /hola. Com Tomcat amb els Servlets.
 */
@RestController
public class HolaController {

    private int visites = 0;

    // GET /hola. Un String es torna tal qual, com a text: Content-Type: text/plain
    @GetMapping("/hola")
    public String hola() {
        visites++;
        return "Hola, Spring Boot! Visita número " + visites;
    }
}
