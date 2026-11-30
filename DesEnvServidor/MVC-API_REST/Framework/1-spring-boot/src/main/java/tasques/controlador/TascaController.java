package tasques.controlador;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tasques.model.GestorTasques;
import tasques.model.Tasca;

import java.util.List;

/**
 * @RestController: el que torna cada mètode no és una pàgina, és el cos de la resposta.
 * Si és un objecte o una llista, Jackson el converteix a JSON.
 */
@RestController
@RequestMapping("/api/tasques")         // El començament de la URL de tots els mètodes
public class TascaController {

    private final GestorTasques gestor;

    // Injecció de dependències: no hi ha cap new GestorTasques(). El demanam al constructor,
    // i Spring hi passa el que ja ha creat
    public TascaController(GestorTasques gestor) {
        this.gestor = gestor;
    }

    // GET /api/tasques i GET /api/tasques?feta=false. Una llista es converteix en un array JSON
    @GetMapping
    public List<Tasca> llista(@RequestParam(required = false) Boolean feta) {
        return gestor.llista(feta);
    }

    // GET /api/tasques/2. El {id} de la URL arriba al paràmetre id, ja convertit a int
    @GetMapping("/{id}")
    public ResponseEntity<Tasca> una(@PathVariable int id) {
        return ResponseEntity.of(gestor.cerca(id));     // 200 amb la tasca, o 404 si l'Optional és buit
    }

    // PROVA 2: canviau el mètode una per aquest, i demanau /api/tasques/99. Quin codi d'estat torna?
    // @GetMapping("/{id}")
    // public Tasca una(@PathVariable int id) {
    //     return gestor.cerca(id).orElse(null);
    // }

    // PROVA 4: descomentau aquest mètode. Arrenca, però /api/tasques/2 dona un 500:
    // dos mètodes per a la mateixa URL, i Spring no sap quin cridar. Al log: «Ambiguous handler methods»
    // @GetMapping("/{num}")
    // public Tasca altra(@PathVariable int num) {
    //     return null;
    // }
}
