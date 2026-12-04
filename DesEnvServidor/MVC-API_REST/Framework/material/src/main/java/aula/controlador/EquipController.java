package aula.controlador;

import aula.model.Equip;
import aula.model.GestorMaterial;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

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

    @PostMapping
    public ResponseEntity<Equip> crea(@RequestBody Equip equip) {

        Optional<Equip> nouEquip = gestor.crea(equip);

        if (nouEquip.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        URI on = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codi}")
                .buildAndExpand(nouEquip.get().getCodi())
                .toUri();

        return ResponseEntity.created(on).body(nouEquip.get());
    }

    // ── Part 2: modificar ──
    // PUT /api/equips/{codi}: 200 amb l'equip modificat, o 404

    @PutMapping("/{codi}")
    public ResponseEntity<Equip> modifica(@PathVariable String codi, @RequestBody Equip dades) {

        return gestor.modifica(codi, dades)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ── Part 3: esborrar ──
    // DELETE /api/equips/{codi}: 204 sense cos, o 404

    @DeleteMapping("/{codi}")
    public ResponseEntity<Void> esborra(@PathVariable String codi) {
        if (gestor.esborra(codi)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // ── Si acabau abans: POST i DELETE /api/equips/{codi}/prestec ──

    @PostMapping("/{codi}/prestec")
    public ResponseEntity<Void> presta(@PathVariable String codi) {
        return switch (gestor.presta(codi)) {
            case FET -> ResponseEntity.noContent().build();
            case NO_EXISTEIX -> ResponseEntity.notFound().build();
            case JA_ESTAVA -> ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }

    @DeleteMapping("/{codi}/prestec")
    public ResponseEntity<Void> torna(@PathVariable String codi) {
        return switch (gestor.torna(codi)) {
            case FET -> ResponseEntity.noContent().build();
            case NO_EXISTEIX -> ResponseEntity.notFound().build();
            case JA_ESTAVA -> ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }
}
