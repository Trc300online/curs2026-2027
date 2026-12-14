package tasques.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * El TascaPeticio de 4-dto, amb les regles de format. Les anotacions no fan res soles:
 * les comprova Spring quan el paràmetre del controlador du @Valid.
 * Cada message és el que rebrà el client.
 */
public record TascaPeticio(

        @NotBlank(message = "El títol és obligatori")                     // Ni null, ni "", ni "   "
        @Size(max = 100, message = "El títol no pot passar de 100 caràcters")     // La columna és VARCHAR(100)
        String titol,

        // Boolean, i no boolean com a 4-dto: així pot ser null, i @NotNull ho diu amb el nostre missatge.
        // PROVA 4: tornau-lo a boolean, sense @NotNull, i enviau una tasca sense "feta"
        @NotNull(message = "Cal dir si està feta")
        Boolean feta,

        @FutureOrPresent(message = "La data límit no pot ser passada")    // null és vàlid: no és obligatòria
        LocalDate dataLimit) {
}
