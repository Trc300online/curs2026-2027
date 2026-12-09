package tasques.repositori;

import org.springframework.data.jpa.repository.JpaRepository;
import tasques.model.Tasca;

import java.util.List;

/**
 * El DAO de les tasques. Ningú no l'implementa: Spring Data en crea la classe en arrencar, i en fa un bean.
 * De JpaRepository ja ve findAll, findById, save, existsById, deleteById, count...
 * Tasca: l'entitat. Integer: el tipus del seu @Id.
 */
public interface TascaRepository extends JpaRepository<Tasca, Integer> {

    // SELECT ... FROM tasca WHERE feta = ?   La consulta la fa Spring Data a partir del nom
    List<Tasca> findByFeta(boolean feta);

    // PROVA 1: descomentau aquest mètode, que ningú no crida, i compilau
    // List<Tasca> findByFetaa(boolean feta);
}
