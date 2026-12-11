package aula.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EquipDto(
        Integer id,
        String codi,
        String tipus,
        String descripcio,
        boolean disponible,
        BigDecimal preu,
        LocalDate dataAlta ) {

}
