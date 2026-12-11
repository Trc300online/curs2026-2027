package tasques.mapper;

import org.springframework.stereotype.Component;
import tasques.dto.TascaDto;
import tasques.dto.TascaPeticio;
import tasques.model.Tasca;

/**
 * Passa d'entitat a DTO i de DTO a entitat. Escrit a mà: és el que MapStruct escriu tot sol.
 * És un bean, i el gestor el rep pel constructor.
 */
@Component
public class TascaMapper {

    public TascaDto aDto(Tasca tasca) {
        return new TascaDto(tasca.getId(), tasca.getTitol(), tasca.isFeta(), tasca.getDataLimit(),
                tasca.isEndarrerida(), tasca.getCreada());
    }

    /** Una entitat nova, sense id ni data de creació: els posaran MySQL i el gestor. */
    public Tasca aEntitat(TascaPeticio peticio) {
        Tasca tasca = new Tasca();
        actualitza(peticio, tasca);
        return tasca;
    }

    /** Copia les dades de la petició a una entitat que ja existeix. L'id i creada no els toca. */
    public void actualitza(TascaPeticio peticio, Tasca tasca) {
        tasca.setTitol(peticio.titol());
        tasca.setFeta(peticio.feta());
        tasca.setDataLimit(peticio.dataLimit());
    }
}
