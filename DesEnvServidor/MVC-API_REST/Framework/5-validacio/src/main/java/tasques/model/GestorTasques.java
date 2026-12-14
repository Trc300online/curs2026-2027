package tasques.model;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tasques.dto.TascaDto;
import tasques.dto.TascaPeticio;
import tasques.mapper.TascaMapper;
import tasques.repositori.TascaRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * El gestor de 4-dto, sense canvis. No valida res: quan una petició hi arriba, el format ja és bo.
 * Les regles que necessiten consultar MySQL, en canvi, anirien aquí: el DTO no les pot comprovar.
 */
@Service
public class GestorTasques {

    private final TascaRepository tasques;
    private final TascaMapper mapper;

    public GestorTasques(TascaRepository tasques, TascaMapper mapper) {
        this.tasques = tasques;
        this.mapper = mapper;
    }

    /** Totes, o només les fetes o les no fetes. */
    public List<TascaDto> llista(Boolean feta) {
        List<Tasca> llista = feta == null ? tasques.findAll() : tasques.findByFeta(feta);
        return llista.stream().map(mapper::aDto).toList();
    }

    /** Buit si no n'hi ha cap amb aquest id. */
    public Optional<TascaDto> cerca(int id) {
        return tasques.findById(id).map(mapper::aDto);
    }

    /** La guarda amb un id nou i la data d'ara, i la torna. */
    public TascaDto crea(TascaPeticio peticio) {
        Tasca tasca = mapper.aEntitat(peticio);      // Sense id: ja no cal el setId(null)
        tasca.setCreada(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));     // La posa el servidor
        return mapper.aDto(tasques.save(tasca));
    }

    /** Buit si no existeix. Canvia el que du la petició: l'id i creada no. */
    @Transactional
    public Optional<TascaDto> modifica(int id, TascaPeticio peticio) {
        Optional<Tasca> trobada = tasques.findById(id);
        if (trobada.isEmpty()) {
            return Optional.empty();
        }
        Tasca tasca = trobada.get();
        mapper.actualitza(peticio, tasca);
        return Optional.of(mapper.aDto(tasca));     // Cap save: en acabar la transacció, Hibernate fa l'UPDATE
    }

    /** Fals si no existia. */
    @Transactional
    public boolean esborra(int id) {
        if (!tasques.existsById(id)) {
            return false;
        }
        tasques.deleteById(id);
        return true;
    }
}
