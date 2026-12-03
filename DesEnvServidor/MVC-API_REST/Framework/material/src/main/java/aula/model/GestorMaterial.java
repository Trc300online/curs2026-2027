package aula.model;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Els equips del departament, a memòria. No sap res d'HTTP ni de JSON. */
@Service
public class GestorMaterial {

    private final List<Equip> equips = List.of(
            new Equip("PORT-01", "portatil", "Lenovo, aula 204", true),
            new Equip("PORT-02", "portatil", "Lenovo, aula 204", false),
            new Equip("PROJ-01", "projector", "Epson, carro 1", true),
            new Equip("TAUL-01", "tauleta", "iPad, armari del departament", true),
            new Equip("PORT-03", "portatil", "HP, armari del departament", true));

    /** Tots, o només els d'un tipus si tipus no és null. */
    public List<Equip> llista(String tipus) {
        if (tipus == null) {
            return equips;
        }
        return equips.stream().filter(e -> e.getTipus().equals(tipus)).toList();
    }

    /** Buit si no n'hi ha cap amb aquest codi. */
    public Optional<Equip> cerca(String codi) {
        return equips.stream().filter(e -> e.getCodi().equals(codi)).findFirst();
    }

    /** Només els que es poden prestar ara. */
    public List<Equip> disponibles() {
        return equips.stream().filter(Equip::isDisponible).toList();
    }
}
