package aula.model;

/**
 * Un equip del departament que es pot prestar. Al JSON surt amb els getters.
 * Del JSON d'una petició, Jackson en fa un amb el constructor buit i els setters.
 * El que no du el JSON, queda com estava: null, o false.
 */
public class Equip {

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
}
