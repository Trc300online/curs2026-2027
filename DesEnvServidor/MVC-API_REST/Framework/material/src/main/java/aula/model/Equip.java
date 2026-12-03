package aula.model;

/** Un equip del departament que es pot prestar. Al JSON surt amb els getters. */
public class Equip {

    private final String codi;            // PORT-01, PROJ-01... No n'hi pot haver dos d'iguals
    private final String tipus;           // portatil, projector o tauleta
    private final String descripcio;
    private final boolean disponible;     // fals si està prestat

    public Equip(String codi, String tipus, String descripcio, boolean disponible) {
        this.codi = codi;
        this.tipus = tipus;
        this.descripcio = descripcio;
        this.disponible = disponible;
    }

    public String getCodi() {
        return codi;
    }

    public String getTipus() {
        return tipus;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
