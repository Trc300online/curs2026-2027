package aula.model;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Els equips del departament, a memòria, en un Map per codi. Si reiniciau l'aplicació, tornen els cinc de l'inici.
 * No sap res d'HTTP: diu si una cosa existeix o si es pot fer, i el controlador ho tradueix a un codi d'estat.
 * Hi ha un sol gestor per a totes les peticions, i en poden arribar dues alhora: per això els mètodes són synchronized.
 */
@Service
public class GestorMaterial {

    private final Map<String, Equip> equips = new LinkedHashMap<>();

    public GestorMaterial() {
        afegeix("PORT-01", "portatil", "Lenovo, aula 204", true);
        afegeix("PORT-02", "portatil", "Lenovo, aula 204", false);
        afegeix("PROJ-01", "projector", "Epson, carro 1", true);
        afegeix("TAUL-01", "tauleta", "iPad, armari del departament", true);
        afegeix("PORT-03", "portatil", "HP, armari del departament", true);
    }

    /** Els cinc equips de l'inici. */
    private void afegeix(String codi, String tipus, String descripcio, boolean disponible) {
        Equip equip = new Equip();
        equip.setCodi(codi);
        equip.setTipus(tipus);
        equip.setDescripcio(descripcio);
        equip.setDisponible(disponible);
        equips.put(codi, equip);
    }

    /** Tots, o només els d'un tipus si tipus no és null. */
    public synchronized List<Equip> llista(String tipus) {
        return equips.values().stream()
                .filter(e -> tipus == null || e.getTipus().equals(tipus))
                .toList();
    }

    /** Buit si no n'hi ha cap amb aquest codi. */
    public synchronized Optional<Equip> cerca(String codi) {
        return Optional.ofNullable(equips.get(codi));
    }

    /** Només els que es poden prestar ara. */
    public synchronized List<Equip> disponibles() {
        return equips.values().stream().filter(Equip::isDisponible).toList();
    }

    /** El guarda i el torna. Buit si ja n'hi ha un amb el mateix codi: llavors no guarda res. */
    public synchronized Optional<Equip> crea(Equip equip) {
        if (equips.containsKey(equip.getCodi())) {
            return Optional.empty();
        }
        equips.put(equip.getCodi(), equip);
        return Optional.of(equip);
    }

    /** Buit si no existeix. Canvia tots els camps, menys el codi: el codi és el de la URL. */
    public synchronized Optional<Equip> modifica(String codi, Equip dades) {
        Equip equip = equips.get(codi);
        if (equip == null) {
            return Optional.empty();
        }
        equip.setTipus(dades.getTipus());
        equip.setDescripcio(dades.getDescripcio());
        equip.setDisponible(dades.isDisponible());
        return Optional.of(equip);
    }

    /** Fals si no existia. */
    public synchronized boolean esborra(String codi) {
        return equips.remove(codi) != null;
    }

    /** Si acabau abans. Marca l'equip com a prestat, si estava disponible. */
    public synchronized ResultatPrestec presta(String codi) {
        return canviaDisponible(codi, false);
    }

    /** Si acabau abans. Marca l'equip com a disponible, si estava prestat. */
    public synchronized ResultatPrestec torna(String codi) {
        return canviaDisponible(codi, true);
    }

    private ResultatPrestec canviaDisponible(String codi, boolean disponible) {
        Equip equip = equips.get(codi);
        if (equip == null) {
            return ResultatPrestec.NO_EXISTEIX;
        }
        if (equip.isDisponible() == disponible) {
            return ResultatPrestec.JA_ESTAVA;
        }
        equip.setDisponible(disponible);
        return ResultatPrestec.FET;
    }
}
