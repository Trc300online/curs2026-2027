package tasques.dto;

import java.time.LocalDate;

/**
 * El que pot enviar el client, a POST i a PUT: ni id, ni creada, ni endarrerida.
 * Si el JSON en duu, Jackson els ignora: aquí no hi ha on posar-los.
 */
public record TascaPeticio(
        String titol,
        boolean feta,               // Un boolean: sense "feta" al JSON, un 400
        LocalDate dataLimit) {
}
