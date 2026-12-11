package tasques.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * L'entitat de 3-mysql, amb un camp nou, creada. Diu com es guarda una tasca a MySQL,
 * i ja no surt mai del gestor: el client rep un TascaDto, i envia un TascaPeticio.
 */
@Entity
public class Tasca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    // PROVA 2: canviau el nom d'aquest camp per "nom", amb Shift+F6 (també el getter i el setter),
    // i posau-hi @Column(name = "titol"). TascaMapper continua compilant, però TascaMapStruct no
    // sap d'on treure "titol". Quan ho arregleu, la taula i el JSON són els d'abans
    private String titol;
    private boolean feta;
    private LocalDate dataLimit;
    private LocalDateTime creada;       // NOU. La posa el servidor. El client la pot veure, però no la pot triar

    public Tasca() {
    }

    /** Una regla del model: no està feta, i la data límit ja ha passat. No és cap columna. */
    public boolean isEndarrerida() {
        return !feta && dataLimit != null && dataLimit.isBefore(LocalDate.now());
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitol() {
        return titol;
    }

    public void setTitol(String titol) {
        this.titol = titol;
    }

    public boolean isFeta() {
        return feta;
    }

    public void setFeta(boolean feta) {
        this.feta = feta;
    }

    public LocalDate getDataLimit() {
        return dataLimit;
    }

    public void setDataLimit(LocalDate dataLimit) {
        this.dataLimit = dataLimit;
    }

    public LocalDateTime getCreada() {
        return creada;
    }

    public void setCreada(LocalDateTime creada) {
        this.creada = creada;
    }
}
