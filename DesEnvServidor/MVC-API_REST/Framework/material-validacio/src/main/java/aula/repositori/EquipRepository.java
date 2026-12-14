package aula.repositori;

import aula.model.Equip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * El de material-mysql. No l'heu de tocar. Torna entitats: només el fa servir el gestor.
 * Integer és el tipus de l'@Id. Però a l'API, un equip el busca el codi, i no l'id: per això
 * findById i deleteById no els fa servir ningú, i hi ha les versions per codi.
 */
public interface EquipRepository extends JpaRepository<Equip, Integer> {

    Optional<Equip> findByCodi(String codi);            // WHERE codi = ?   Un sol equip, o cap: el codi és UNIQUE

    List<Equip> findByTipus(String tipus);              // WHERE tipus = ?

    List<Equip> findByDisponibleTrue();                 // WHERE disponible = TRUE

    boolean existsByCodi(String codi);                  // Si n'hi ha cap amb aquest codi

    long deleteByCodi(String codi);                     // Quants n'ha esborrat: 0 o 1. Necessita una transacció

    List<Equip> findByDescripcioContainingIgnoreCase(String text);                      // WHERE descripcio LIKE '%text%'

    List<Equip> findByTipusAndDescripcioContainingIgnoreCase(String tipus, String text);
}
