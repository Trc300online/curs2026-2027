package aula.dto;

import java.time.LocalDate;

/**
 * El que veu el client. No s'ha de tocar. Sense l'id, que és cosa de MySQL: el client troba els equips pel codi.
 * Sense el preu, que és per a l'inventari del departament.
 */
public record EquipDto(
        String codi,
        String tipus,
        String descripcio,
        boolean disponible,
        LocalDate dataAlta) {
}
