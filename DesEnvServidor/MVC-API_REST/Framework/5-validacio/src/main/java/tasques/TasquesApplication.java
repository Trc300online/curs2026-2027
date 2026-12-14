package tasques;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Tota l'aplicació s'engega aquí: Run damunt aquest main.
 * Spring cerca les classes marcades (@RestController, @Service...) dins el paquet tasques
 * i els de dins, en crea un objecte de cada, i engega Tomcat al port 8080.
 */
@SpringBootApplication
public class TasquesApplication {

    public static void main(String[] args) {
        SpringApplication.run(TasquesApplication.class, args);
    }
}
