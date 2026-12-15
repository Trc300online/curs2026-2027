package aula.controlador;

import aula.dto.EquipDto;
import aula.dto.EquipPeticio;
import aula.model.GestorMaterial;
import aula.model.ResultatPrestec;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * El controlador de material-dto. Rep un EquipPeticio i torna EquipDto, però encara no comprova la petició.
 * Part 1: el POST i el PUT han de validar-la. Part 2: un 400 que digui què falla. Part 3: el DELETE.
 */
@RestController
@RequestMapping("/api/equips")
public class EquipController {

    private final GestorMaterial gestor;

    public EquipController(GestorMaterial gestor) {
        this.gestor = gestor;
    }

    // ── Llegir ──

    // GET /api/equips, ?tipus=portatil, ?text=armari i ?tipus=portatil&text=armari
    @GetMapping
    public List<EquipDto> llista(@RequestParam(required = false) String tipus,
                              @RequestParam(required = false) String text) {
        return gestor.llista(tipus, text);
    }

    // GET /api/equips/PROJ-01: 200 amb l'equip, o 404
    @GetMapping("/{codi}")
    public ResponseEntity<EquipDto> un(@PathVariable String codi) {
        return ResponseEntity.of(gestor.cerca(codi));
    }

    // GET /api/equips/disponibles: els que es poden prestar ara
    @GetMapping("/disponibles")
    public List<EquipDto> disponibles() {
        return gestor.disponibles();
    }

    // ── Crear, modificar i esborrar ──

    // POST /api/equips: 201 amb l'equip i la capçalera Location, o 409 si el codi ja hi és
    @PostMapping
    public ResponseEntity<EquipDto> crea(@Valid @RequestBody EquipPeticio peticio) {
        Optional<EquipDto> nou = gestor.crea(peticio);
        if (nou.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        URI on = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codi}").buildAndExpand(nou.get().codi()).toUri();
        return ResponseEntity.created(on).body(nou.get());
    }

    // PUT /api/equips/PROJ-01: 200 amb l'equip modificat, o 404
    @PutMapping("/{codi}")
    public ResponseEntity<EquipDto> modifica(@PathVariable String codi, @Valid @RequestBody EquipPeticio peticio) {
        return ResponseEntity.of(gestor.modifica(codi, peticio));
    }

    // DELETE /api/equips/PROJ-01: 204 sense cos, o 404. Part 3: 409 si està prestat
    @DeleteMapping("/{codi}")
    public ResponseEntity<Void> esborra(@PathVariable String codi) {
        return switch (gestor.esborra(codi)) {

            case ESBORRAT ->
                    ResponseEntity.noContent().build();

            case NO_EXISTEIX ->
                    ResponseEntity.notFound().build();

            case PRESTAT ->
                    ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }

    // ── El préstec, un recurs dins l'equip ──

    // POST /api/equips/PORT-01/prestec: crear el préstec. 204, 404, o 409 si ja estava prestat
    @PostMapping("/{codi}/prestec")
    public ResponseEntity<Void> presta(@PathVariable String codi) {
        return resposta(gestor.presta(codi));
    }

    // DELETE /api/equips/PORT-01/prestec: acabar el préstec. 204, 404, o 409 si no estava prestat
    @DeleteMapping("/{codi}/prestec")
    public ResponseEntity<Void> torna(@PathVariable String codi) {
        return resposta(gestor.torna(codi));
    }

    private ResponseEntity<Void> resposta(ResultatPrestec resultat) {
        return switch (resultat) {
            case FET -> ResponseEntity.noContent().build();
            case NO_EXISTEIX -> ResponseEntity.notFound().build();
            case JA_ESTAVA -> ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> gestionaErrorsValidacio(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        return ResponseEntity.badRequest().body(errors);
    }

}
