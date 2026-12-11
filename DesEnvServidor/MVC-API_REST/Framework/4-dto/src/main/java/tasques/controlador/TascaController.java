package tasques.controlador;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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

/**
 * El controlador de 3-mysql. Només han canviat els tipus: rep un TascaPeticio i torna TascaDto.
 * Ja no importa Tasca: l'entitat no surt del gestor.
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
    @GetMapping("/{id}")
    public ResponseEntity<TascaDto> una(@PathVariable int id) {
        return ResponseEntity.of(gestor.cerca(id));
    }

    // POST /api/tasques, amb la tasca en JSON al cos de la petició: 201, i la capçalera Location
    @PostMapping
    public ResponseEntity<TascaDto> crea(@RequestBody TascaPeticio peticio) {
        TascaDto nova = gestor.crea(peticio);
        URI on = ServletUriComponentsBuilder.fromCurrentRequest()     // http://localhost:8080/api/tasques
                .path("/{id}").buildAndExpand(nova.id()).toUri();      // ... + /4. Un record: id(), no getId()
        return ResponseEntity.created(on).body(nova);
    }

    // PUT /api/tasques/1: el títol, si està feta i la data límit. 200, o 404
    @PutMapping("/{id}")
    public ResponseEntity<TascaDto> modifica(@PathVariable int id, @RequestBody TascaPeticio peticio) {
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
}
