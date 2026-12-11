package tasques.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tasques.dto.TascaDto;
import tasques.dto.TascaPeticio;
import tasques.model.Tasca;

/**
 * El mateix mapador, amb MapStruct. Només la interfície: la classe que la implementa,
 * TascaMapStructImpl, l'escriu MapStruct en compilar, i en fa un bean (componentModel = "spring").
 * Copia les propietats que es diuen igual. Si n'hi ha alguna del destí que no sap d'on treure,
 * no compila (unmappedTargetPolicy = ERROR): les que no ha d'omplir, s'han de dir amb ignore.
 *
 * PROVA 3: a GestorTasques, canviau TascaMapper per TascaMapStruct. Els mètodes es diuen igual.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TascaMapStruct {

    TascaDto aDto(Tasca tasca);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creada", ignore = true)       // PROVA 4: comentau aquesta línia, i compilau
    Tasca aEntitat(TascaPeticio peticio);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creada", ignore = true)
    void actualitza(TascaPeticio peticio, @MappingTarget Tasca tasca);
}
