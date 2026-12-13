package aula.dto;

import java.math.BigDecimal;

public record EquipPeticio(
        String codi,
        String tipus,
        String descripcio,
        BigDecimal preu
) {
}
