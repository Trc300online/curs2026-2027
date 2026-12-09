package tasques.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

/**
 * La Tasca de 2-crud, ara una entitat: les anotacions de JPA, les mateixes que a Jakarta.
 * Continua essent un JavaBean: Jackson en fa una del JSON amb el constructor buit i els setters,
 * i Hibernate, d'una fila de la taula.
 * No du @Table: la taula es diu com la classe, tasca.
 */
@Entity
public class Tasca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     // l'id el posa MySQL, amb l'AUTO_INCREMENT
    private Integer id;
    private String titol;               // PROVA 5: canviau-li el nom per nom (amb el getter i el setter)
    private boolean feta;
    private LocalDate dataLimit;        // A la taula, data_limit. Al JSON, "dataLimit": "2027-01-15"

    public Tasca() {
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
}
