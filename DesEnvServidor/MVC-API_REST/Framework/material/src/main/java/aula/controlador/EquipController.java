package aula.controlador;

import aula.model.Equip;
import aula.model.GestorMaterial;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equips")
public class EquipController {

    private final GestorMaterial gestor;

    public EquipController(GestorMaterial gestor) {
        this.gestor = gestor;
    }

    @GetMapping
    public List<Equip> llista(@RequestParam(required = false) String tipus) { //required = false fa que el parametre sigui opcional
        return gestor.llista(tipus);
    }

    @GetMapping("/{codi}")
    public ResponseEntity<Equip> cerca(@PathVariable String codi) {
        return gestor.cerca(codi)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
