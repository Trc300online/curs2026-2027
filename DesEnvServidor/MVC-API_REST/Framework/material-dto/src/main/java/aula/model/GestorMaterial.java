package aula.model;

import aula.dto.EquipDto;
import aula.dto.EquipPeticio;
import aula.mapper.EquipMapper;
import aula.repositori.EquipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * El gestor de material-mysql. Rep i torna entitats, i el controlador les passa tal qual al client.
 * modifica ara també copia el preu i la data d'alta: el PUT canvia tots els camps, menys el codi i l'id.
 */
@Service
public class GestorMaterial {

    private final EquipRepository equips;
    private final EquipMapper mapper;

    public GestorMaterial(EquipRepository equips, EquipMapper mapper) {
        this.equips = equips;
        this.mapper = mapper;
    }

    // ── Llegir

    /** Tots, o només els d'un tipus, o els que tenen un text a la descripció. */
    public List<EquipDto> llista(String tipus, String text) {
        List<Equip> resultats;

        if (text == null) {
            resultats = tipus == null
                    ? equips.findAll()
                    : equips.findByTipus(tipus);
        } else {
            resultats = tipus == null
                    ? equips.findByDescripcioContainingIgnoreCase(text)
                    : equips.findByTipusAndDescripcioContainingIgnoreCase(tipus, text);
        }

        return resultats.stream()
                .map(mapper::aDto)
                .toList();
    }

    /** Buit si no n'hi ha cap amb aquest codi. */
    public Optional<EquipDto> cerca(String codi) {
        return equips.findByCodi(codi).map(mapper::aDto);
    }

    /** Només els que es poden prestar ara. */
    public List<EquipDto> disponibles() {
        return equips.findByDisponibleTrue()
                .stream()
                .map(mapper::aDto)
                .toList();
    }
    // ── Crear, modificar i esborrar

    /** El guarda i el torna, amb l'id que li ha posat MySQL. Buit si ja n'hi ha un amb el mateix codi. */
    @Transactional
    public Optional<EquipDto> crea(EquipPeticio peticio) {

        if (equips.existsByCodi(peticio.codi())) {
            return Optional.empty();
        }

        Equip equip = mapper.aEntitat(peticio);

        equip.setDisponible(true);
        equip.setDataAlta(LocalDate.now());

        Equip guardat = equips.save(equip);

        return Optional.of(mapper.aDto(guardat));
    }
    /** Buit si no existeix. Canvia tots els camps, menys el codi i l'id. */
    @Transactional
    public Optional<EquipDto> modifica(String codi, EquipPeticio peticio) {
        Optional<Equip> trobat = equips.findByCodi(codi);
        if (trobat.isEmpty()) {
            return Optional.empty();
        }
        Equip equip = trobat.get();
        mapper.actualitza(peticio, equip);
        return Optional.of(mapper.aDto(equip));
    }

    /** Fals si no existia. */
    @Transactional
    public boolean esborra(String codi) {
        Optional<Equip> trobat = equips.findByCodi(codi);
        if (trobat.isEmpty()) {
            return false;
        }
        equips.delete(trobat.get());
        return true;
    }

    // ── Prestar i tornar

    /** Marca l'equip com a prestat, si estava disponible. */
    @Transactional
    public ResultatPrestec presta(String codi) {
        return canviaDisponible(codi, false);
    }

    /** Marca l'equip com a disponible, si estava prestat. */
    @Transactional
    public ResultatPrestec torna(String codi) {
        return canviaDisponible(codi, true);
    }

    private ResultatPrestec canviaDisponible(String codi, boolean disponible) {
        Optional<Equip> trobat = equips.findByCodi(codi);
        if (trobat.isEmpty()) {
            return ResultatPrestec.NO_EXISTEIX;
        }
        Equip equip = trobat.get();
        if (equip.isDisponible() == disponible) {
            return ResultatPrestec.JA_ESTAVA;
        }
        equip.setDisponible(disponible);
        return ResultatPrestec.FET;
    }
}
