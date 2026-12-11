package aula.mapper;

import aula.dto.EquipDto;
import aula.model.Equip;
import org.springframework.stereotype.Component;

@Component
public class EquipMapper {

    public EquipDto aDto(Equip equip) {
        return new EquipDto(equip.getId(), equip.getCodi(), equip.getTipus(),
                equip.getDescripcio(), equip.isDisponible(), equip.getPreu(), equip.getDataAlta());
    }
}
