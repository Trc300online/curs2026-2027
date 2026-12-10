package aula.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un equip del departament que es pot prestar. Al JSON surt amb els getters.
 * Del JSON d'una petició, Jackson en fa un amb el constructor buit i els setters.
 * El que no du el JSON, queda com estava: null, o false.
 * Part 2: una entitat, amb un camp id per a la clau primària de la taula equip (vegeu schema.sql).
 */
@Entity
public class Equip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String codi;            // PORT-01, PROJ-01... És el que identifica l'equip: va a la URL
    private String tipus;           // portatil, projector o tauleta
    private String descripcio;
    private boolean disponible;     // fals si està prestat

    public Equip() {
    }


    public String getCodi() {
        return codi;
    }

    public void setCodi(String codi) {
        this.codi = codi;
    }

    public String getTipus() {
        return tipus;
    }

    public void setTipus(String tipus) {
        this.tipus = tipus;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
