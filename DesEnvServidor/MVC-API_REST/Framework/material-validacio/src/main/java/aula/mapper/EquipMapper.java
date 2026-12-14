package aula.mapper;

import aula.dto.EquipDto;
import aula.dto.EquipPeticio;
import aula.model.Equip;
import org.springframework.stereotype.Component;

/** Passa d'entitat a DTO i de DTO a entitat. Un bean: el gestor el rep pel constructor. */
@Component
public class EquipMapper {

    public EquipDto aDto(Equip equip) {
        return new EquipDto(equip.getCodi(), equip.getTipus(), equip.getDescripcio(),
                equip.isDisponible(), equip.getDataAlta());
    }

    // Una entitat nova, sense id: save farà un INSERT
    public Equip aEntitat(EquipPeticio peticio) {
        Equip equip = new Equip();
        equip.setCodi(peticio.codi());
        actualitza(peticio, equip);
        return equip;
    }

    // Copia la petició a una entitat que ja existeix. El codi no: és el de la URL
    public void actualitza(EquipPeticio peticio, Equip equip) {
        equip.setTipus(peticio.tipus());
        equip.setDescripcio(peticio.descripcio());
        equip.setPreu(peticio.preu());
    }
}
