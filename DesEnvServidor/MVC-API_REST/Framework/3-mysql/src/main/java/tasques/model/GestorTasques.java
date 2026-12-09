package tasques.model;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tasques.repositori.TascaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Els mateixos mètodes que a 2-crud, i el controlador no ha canviat ni una línia.
 * Ara, en lloc d'un Map, el gestor rep un repositori pel constructor, i les tasques són a MySQL:
 * sobreviuen a un reinici. Ja no cal synchronized: de dues peticions alhora se n'encarrega MySQL.
 */
@Service
public class GestorTasques {

    private final TascaRepository tasques;

    public GestorTasques(TascaRepository tasques) {
        this.tasques = tasques;
    }

    /** Totes, o només les fetes o les no fetes. */
    public List<Tasca> llista(Boolean feta) {
        return feta == null ? tasques.findAll() : tasques.findByFeta(feta);
    }

    /** Buit si no n'hi ha cap amb aquest id. */
    public Optional<Tasca> cerca(int id) {
        return tasques.findById(id);
    }

    /** La guarda amb un id nou, i la torna. */
    public Tasca crea(Tasca tasca) {
        // L'id el posa MySQL. Si el client n'envia un, fora: save amb un id fa un UPDATE.
        // PROVA 3: comentau aquesta línia, i enviau un POST amb "id": 1
        tasca.setId(null);
        return tasques.save(tasca);         // INSERT, i la torna amb l'id que ha posat MySQL
    }

    /** Buit si no existeix. Canvia tots els camps, menys l'id. */
    @Transactional                          // PROVA 4: sense @Transactional
    public Optional<Tasca> modifica(int id, Tasca dades) {
        Optional<Tasca> trobada = tasques.findById(id);
        if (trobada.isEmpty()) {
            return Optional.empty();
        }
        Tasca tasca = trobada.get();
        tasca.setTitol(dades.getTitol());
        tasca.setFeta(dades.isFeta());
        tasca.setDataLimit(dades.getDataLimit());
        return Optional.of(tasca);          // Cap save: en acabar la transacció, Hibernate fa l'UPDATE tot sol
    }

    /** Fals si no existia. */
    @Transactional                          // Les dues consultes, a la mateixa transacció
    public boolean esborra(int id) {
        if (!tasques.existsById(id)) {
            return false;
        }
        tasques.deleteById(id);
        return true;
    }
}
