package aula.controlador;

import aula.model.Equip;
import aula.model.GestorMaterial;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * La solució de la passa 1. Vosaltres hi afegiu POST, PUT i DELETE: vegeu l'enunciat.
 * El gestor ja té crea, modifica i esborra.
 */
@RestController
@RequestMapping("/api/equips")
public class EquipController {

    private final GestorMaterial gestor;

    public EquipController(GestorMaterial gestor) {
        this.gestor = gestor;
    }

    // ── De la passa 1 ──

    @GetMapping
    public List<Equip> llista(@RequestParam(required = false) String tipus) {
        return gestor.llista(tipus);
    }

    @GetMapping("/{codi}")
    public ResponseEntity<Equip> un(@PathVariable String codi) {
        return ResponseEntity.of(gestor.cerca(codi));
    }

    @GetMapping("/disponibles")
    public List<Equip> disponibles() {
        return gestor.disponibles();
    }

    // ── Part 1: crear ──
    // POST /api/equips: 201 amb l'equip i la capçalera Location, o 409 si el codi ja hi és


    // ── Part 2: modificar ──
    // PUT /api/equips/{codi}: 200 amb l'equip modificat, o 404


    // ── Part 3: esborrar ──
    // DELETE /api/equips/{codi}: 204 sense cos, o 404


    // ── Si acabau abans: POST i DELETE /api/equips/{codi}/prestec ──

}
