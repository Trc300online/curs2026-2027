package tasques.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * El que veu el client: la resposta. Un record és una classe només per dur dades:
 * Java hi posa els camps, el constructor, els getters (titol(), no getTitol()), equals i toString.
 * Jackson els sap convertir a JSON, en l'ordre dels camps.
 * Du l'id perquè és el que va a la URL: /api/tasques/2.
 */
public record TascaDto(
        Integer id,
        String titol,
        boolean feta,
        LocalDate dataLimit,
        boolean endarrerida,        // No és cap columna: la calcula l'entitat
        LocalDateTime creada) {
}
