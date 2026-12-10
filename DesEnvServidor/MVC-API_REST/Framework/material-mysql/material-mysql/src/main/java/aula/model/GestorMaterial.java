package aula.model;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import aula.repositori.EquipRepository;

/**
 * Els equips del departament, encara a memòria, en un Map per codi: si reiniciau l'aplicació, tornen els cinc de l'inici.
 * És la classe que heu de canviar. Al final, en lloc del Map, rebrà un EquipRepository pel constructor,
 * i cada mètode el farà servir. Els mètodes públics no canvien: ni el nom, ni els paràmetres, ni el que tornen.
 * Els cinc equips de l'inici ja són a data.sql.
 */
@Service
public class GestorMaterial {

    private final EquipRepository repositori;

    public GestorMaterial(EquipRepository repositori) {
        this.repositori = repositori;
    }

    /** Els cinc equips de l'inici. */


    /** Tots, o només els d'un tipus si tipus no és null. */
    public List<Equip> llista(String tipus) {

        if (tipus == null) {
            return repositori.findAll();
        }

        return repositori.findEquipByTipus(tipus);
    }

    /** Buit si no n'hi ha cap amb aquest codi. */
    public Optional<Equip> cerca(String codi) {
        return repositori.findByCodi(codi);
    }

    /** Només els que es poden prestar ara. */
    public List<Equip> disponibles() {
        return repositori.findByDisponibleTrue();
    }

    /** El guarda i el torna. Buit si ja n'hi ha un amb el mateix codi: llavors no guarda res. */
    public Optional<Equip> crea(Equip equip) {

        if (repositori.existsByCodi(equip.getCodi())) {
            return Optional.empty();
        }

        equip.setId(null);

        return Optional.of(repositori.save(equip));
    }

    /** Buit si no existeix. Canvia tots els camps, menys el codi: el codi és el de la URL. */
    @Transactional
    public Optional<Equip> modifica(String codi, Equip dades) {
        Equip equip = repositori.findByCodi(codi).orElse(null);
        if (equip == null) {
            return Optional.empty();
        }
        equip.setTipus(dades.getTipus());
        equip.setDescripcio(dades.getDescripcio());
        equip.setDisponible(dades.isDisponible());
        return Optional.of(equip);
    }

    /** Fals si no existia. */
    @Transactional
    public boolean esborra(String codi) {
        return repositori.deleteByCodi(codi) > 0;
    }


    /** Si acabau abans. Marca l'equip com a prestat, si estava disponible. */
    @Transactional
    public ResultatPrestec presta(String codi) {
        return canviaDisponible(codi, false);
    }

    /** Si acabau abans. Marca l'equip com a disponible, si estava prestat. */
    @Transactional
    public ResultatPrestec torna(String codi) {
        return canviaDisponible(codi, true);
    }

    private ResultatPrestec canviaDisponible(String codi, boolean disponible) {
        Equip equip = repositori.findByCodi(codi).orElse(null);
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
