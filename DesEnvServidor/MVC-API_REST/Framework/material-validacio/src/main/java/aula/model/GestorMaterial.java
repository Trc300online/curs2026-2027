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
 * El gestor de material-dto. Rep i torna DTO. Les regles que necessiten consultar MySQL són aquí:
 * un codi que ja hi és, prestar un equip prestat... Part 3: esborrar un equip prestat.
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
        List<Equip> llista;
        if (text == null) {
            llista = tipus == null ? equips.findAll() : equips.findByTipus(tipus);
        } else {
            llista = tipus == null
                    ? equips.findByDescripcioContainingIgnoreCase(text)
                    : equips.findByTipusAndDescripcioContainingIgnoreCase(tipus, text);
        }
        return llista.stream().map(mapper::aDto).toList();
    }

    /** Buit si no n'hi ha cap amb aquest codi. */
    public Optional<EquipDto> cerca(String codi) {
        return equips.findByCodi(codi).map(mapper::aDto);
    }

    /** Només els que es poden prestar ara. */
    public List<EquipDto> disponibles() {
        return equips.findByDisponibleTrue().stream().map(mapper::aDto).toList();
    }

    // ── Crear

    /** El guarda i el torna. Buit si ja n'hi ha un amb el mateix codi. */
    @Transactional
    public Optional<EquipDto> crea(EquipPeticio peticio) {
        if (equips.existsByCodi(peticio.codi())) {
            return Optional.empty();
        }
        Equip equip = mapper.aEntitat(peticio);     // Sense id: ja no cal el setId(null)
        equip.setDisponible(true);                  // Ho decideix el servidor: un equip nou es pot prestar
        equip.setDataAlta(LocalDate.now());
        return Optional.of(mapper.aDto(equips.save(equip)));
    }

    // ── Modificar

    /** Buit si no existeix. Canvia el tipus, la descripció i el preu: el que du la petició. */
    @Transactional
    public Optional<EquipDto> modifica(String codi, EquipPeticio peticio) {
        Optional<Equip> trobat = equips.findByCodi(codi);
        if (trobat.isEmpty()) {
            return Optional.empty();
        }
        Equip equip = trobat.get();
        mapper.actualitza(peticio, equip);
        return Optional.of(mapper.aDto(equip));     // Cap save: en acabar la transacció, Hibernate fa l'UPDATE
    }

    // ── Esborrar

    /** Fals si no existia. Ara esborra l'equip encara que estigui prestat. */
    @Transactional
    public ResultatEsborrat esborra(String codi) {
        Optional<Equip> trobat = equips.findByCodi(codi);

        if (trobat.isEmpty()) {
            return ResultatEsborrat.NO_EXISTEIX;
        }

        Equip equip = trobat.get();

        if (!equip.isDisponible()) {
            return ResultatEsborrat.PRESTAT;
        }

        equips.deleteByCodi(codi);

        return ResultatEsborrat.ESBORRAT;
    }

    // ── El préstec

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
