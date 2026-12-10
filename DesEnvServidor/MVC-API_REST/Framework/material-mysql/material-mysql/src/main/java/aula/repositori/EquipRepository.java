package aula.repositori;

import aula.model.Equip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipRepository extends JpaRepository<Equip, Integer> {

    Optional<Equip> findByCodi (String codi);

    List<Equip> findEquipByTipus (String tipus);

    List<Equip> findByDisponibleTrue();

    boolean existsByCodi(String codi);

    long deleteByCodi(String codi);
}
