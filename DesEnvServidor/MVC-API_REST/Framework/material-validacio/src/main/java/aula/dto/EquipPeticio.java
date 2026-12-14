package aula.dto;


import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * El que pot enviar el client, a POST i a PUT. Ara n'accepta qualsevol valor: un codi en minúscules,
 * un tipus que no existeix, un preu negatiu. Si en falta un d'obligatori, MySQL respon amb un 500.
 * Part 1: les anotacions, aquí.
 */
public record EquipPeticio(
        @NotNull(message = "El codi és obligatori")
        String codi,
        String tipus,
        String descripcio,
        BigDecimal preu) {
}
