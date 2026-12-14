package aula.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * L'entitat de material-mysql, amb dos camps nous: preu i dataAlta. Diu com es guarda un equip a MySQL.
 * No surt mai del gestor: el client rep un EquipDto, i envia un EquipPeticio.
 */
@Entity
public class Equip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;             // La clau primària: la posa MySQL, amb l'AUTO_INCREMENT
    private String codi;            // PORT-01, PROJ-01... És el que identifica l'equip a la URL. A la taula, UNIQUE
    private String tipus;           // portatil, projector o tauleta
    private String descripcio;
    private boolean disponible;     // fals si està prestat
    private BigDecimal preu;        // NOU. El que va costar. A la taula, DECIMAL(7, 2)
    private LocalDate dataAlta;     // NOU. El dia que es va donar d'alta. A la taula, data_alta

    public Equip() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public BigDecimal getPreu() {
        return preu;
    }

    public void setPreu(BigDecimal preu) {
        this.preu = preu;
    }

    public LocalDate getDataAlta() {
        return dataAlta;
    }

    public void setDataAlta(LocalDate dataAlta) {
        this.dataAlta = dataAlta;
    }
}
