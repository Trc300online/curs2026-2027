package tasques.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * L'entitat de 4-dto, igual. No du cap anotació de validació: es valida el TascaPeticio,
 * abans d'arribar aquí. El client rep un TascaDto, i envia un TascaPeticio.
 */
@Entity
public class Tasca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String titol;
    private boolean feta;
    private LocalDate dataLimit;
    private LocalDateTime creada;       // La posa el servidor. El client la pot veure, però no la pot triar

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
