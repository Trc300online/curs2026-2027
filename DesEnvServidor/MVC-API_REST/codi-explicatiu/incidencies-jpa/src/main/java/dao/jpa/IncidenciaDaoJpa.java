package dao.jpa;

import dao.IncidenciaDao;
import model.Incidencia;

import java.util.List;

/**
 * Aquesta és la vostra classe. Teniu un exemple a codi-explicatiu/6-jpa: TallerDaoJpaImpl, al paquet
 * cat.politecnicllevant.jpa.dao.jpa. Com allà, sense cap try-catch.
 */
public class IncidenciaDaoJpa implements IncidenciaDao {

    @Override
    public List<Incidencia> totes() {

        return Persistencia.fabrica().callInTransaction(em -> {
            return em.createQuery(
                    "SELECT i FROM Incidencia i ORDER BY i.id",
                    Incidencia.class
            ).getResultList();
        });
    }

    @Override
    public void insereix(Incidencia incidencia) {
        Persistencia.fabrica().runInTransaction(em -> {
            em.persist(incidencia);
        });
    }

    @Override
    public boolean resol(int id) {
        return Persistencia.fabrica().callInTransaction(em -> {
            Incidencia incidencia = em.find(Incidencia.class, id);

            if (incidencia == null) {
                return false;
            }

            incidencia.setResolta(true);

            return true;
        });
    }
}
