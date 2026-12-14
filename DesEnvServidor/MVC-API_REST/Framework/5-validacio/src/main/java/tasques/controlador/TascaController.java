package tasques.controlador;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tasques.dto.TascaDto;
import tasques.dto.TascaPeticio;
import tasques.model.GestorTasques;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * El controlador de 4-dto, amb dues coses noves: @Valid als dos mètodes que reben una TascaPeticio,
 * i un mètode que converteix els errors de validació en un 400 que diu què falla.
 */
@RestController
@RequestMapping("/api/tasques")
public class TascaController {

    private final GestorTasques gestor;

    public TascaController(GestorTasques gestor) {
        this.gestor = gestor;
    }

    // GET /api/tasques i GET /api/tasques?feta=false: 200, i un array
    @GetMapping
    public List<TascaDto> llista(@RequestParam(required = false) Boolean feta) {
        return gestor.llista(feta);
    }

    // GET /api/tasques/2: 200 amb la tasca, o 404 sense cos
    // PROVA 3: posau @Positive davant int id, i demanau /api/tasques/0
    @GetMapping("/{id}")
    public ResponseEntity<TascaDto> una(@PathVariable int id) {
        return ResponseEntity.of(gestor.cerca(id));
    }

    // POST /api/tasques: 201 i Location. NOU: si la petició no compleix les anotacions de TascaPeticio,
    // el mètode no s'executa: Spring llança MethodArgumentNotValidException
    @PostMapping
    public ResponseEntity<TascaDto> crea(@Valid @RequestBody TascaPeticio peticio) {    // PROVA 1: sense @Valid
        TascaDto nova = gestor.crea(peticio);
        URI on = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(nova.id()).toUri();
        return ResponseEntity.created(on).body(nova);
    }

    // PUT /api/tasques/1: 200, o 404. NOU: també valida. Les anotacions són al DTO, i valen per als dos
    @PutMapping("/{id}")
    public ResponseEntity<TascaDto> modifica(@PathVariable int id, @Valid @RequestBody TascaPeticio peticio) {
        return ResponseEntity.of(gestor.modifica(id, peticio));
    }

    // DELETE /api/tasques/1: 204 sense cos, o 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> esborra(@PathVariable int id) {
        if (gestor.esborra(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // NOU. Si un @Valid d'aquest controlador falla, Spring crida aquest mètode en lloc de l'altre.
    // Torna un 400 amb un camp per error: {"titol": "El títol és obligatori"}. Només serveix per a
    // TascaController: a la passa 6, un sol lloc per a tots els controladors, i per a tots els errors.
    // PROVA 2: comentau aquest mètode, i enviau la segona petició de peticions.http
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> errorsDeValidacio(MethodArgumentNotValidException e) {
        Map<String, String> errors = new TreeMap<>();                    // Ordenats pel nom del camp
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());     // Si un camp en té dos, el primer
        }
        return ResponseEntity.badRequest().body(errors);
    }
}
