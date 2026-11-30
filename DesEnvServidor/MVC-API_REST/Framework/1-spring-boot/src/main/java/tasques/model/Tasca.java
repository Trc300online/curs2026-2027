package tasques.model;

import java.time.LocalDate;

/**
 * Una classe Java normal, com els JavaBeans de Jakarta. No sap res de JSON:
 * Jackson la converteix a JSON cridant els getters.
 */
public class Tasca {

    private final int id;
    private final String titol;
    private final boolean feta;
    private final LocalDate dataLimit;      // Al JSON, "dataLimit": "2027-01-15"

    public Tasca(int id, String titol, boolean feta, LocalDate dataLimit) {
        this.id = id;
        this.titol = titol;
        this.feta = feta;
        this.dataLimit = dataLimit;
    }

    public int getId() {
        return id;
    }

    public String getTitol() {
        return titol;
    }

    public boolean isFeta() {
        return feta;
    }

    public LocalDate getDataLimit() {
        return dataLimit;
    }

    // PROVA 1: descomentau aquest mètode. Surt al JSON, i no és cap camp
    // public boolean isEndarrerida() {
    //     return !feta && dataLimit != null && dataLimit.isBefore(LocalDate.now());
    // }
}
