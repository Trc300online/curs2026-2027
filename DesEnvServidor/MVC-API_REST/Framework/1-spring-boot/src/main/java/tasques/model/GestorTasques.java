package tasques.model;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * El model, com a Jakarta: les dades i les regles. No sap res d'HTTP ni de JSON.
 * De moment, les tasques són a memòria. Més endavant seran a MySQL, i el controlador no canviarà.
 *
 * @Service: Spring en crea un objecte, només un, i el dona a qui el demani al constructor.
 * A Jakarta, per tenir-ne només un, fèieu un singleton amb getInstance().
 */
@Service    // PROVA 3: llevau aquesta anotació. L'aplicació no arrenca: llegiu l'error
public class GestorTasques {

    private final List<Tasca> tasques = List.of(
            new Tasca(1, "Instal·lar IntelliJ", true, LocalDate.of(2026, 12, 4)),
            new Tasca(2, "Llegir què és REST", false, LocalDate.of(2027, 1, 15)),
            new Tasca(3, "Provar l'API amb el navegador", false, null));

    /** Totes, o només les fetes o les no fetes. */
    public List<Tasca> llista(Boolean feta) {
        if (feta == null) {
            return tasques;
        }
        return tasques.stream().filter(t -> t.isFeta() == feta).toList();
    }

    /** Buit si no n'hi ha cap amb aquest id. */
    public Optional<Tasca> cerca(int id) {
        return tasques.stream().filter(t -> t.getId() == id).findFirst();
    }
}
