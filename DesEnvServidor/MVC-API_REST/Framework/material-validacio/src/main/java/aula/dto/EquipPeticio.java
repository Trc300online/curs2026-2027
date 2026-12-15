package aula.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * El que pot enviar el client, a POST i a PUT. Ara n'accepta qualsevol valor: un codi en minúscules,
 * un tipus que no existeix, un preu negatiu. Si en falta un d'obligatori, MySQL respon amb un 500.
 * Part 1: les anotacions, aquí.
 */
public record EquipPeticio(
        @NotNull(message = "El codi és obligatori")
        @Pattern(regexp = "^[A-Z]{4}-[0-9]{2}$",
                message = "El codi ha de ser com PORT-01")
        String codi,
        @NotNull(message = "El tipus és obligatori")
        @Pattern(regexp = "^(portatil|projector|tauleta)$",
                message = "El tipus ha de ser portatil, projector o tauleta")
        String tipus,
        @Size(max = 100,
                message = "La descripció no pot passar de 100 caràcters")
        String descripcio,
        @NotNull(message = "El preu és obligatori")
        @Positive(message = "El preu ha de ser positiu")
        @Digits(integer = 5, fraction = 2,
                message = "El preu pot tenir com a molt 5 xifres i 2 decimals")
        BigDecimal preu) {
}
