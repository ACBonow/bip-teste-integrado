package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class BeneficioRepository {

    @PersistenceContext
    private EntityManager em;

    public List<Beneficio> findAll() {
        return em.createQuery("SELECT b FROM Beneficio b", Beneficio.class).getResultList();
    }

    public Optional<Beneficio> findById(Long id) {
        return Optional.ofNullable(em.find(Beneficio.class, id));
    }

    public Beneficio findByIdWithLock(Long id, LockModeType lockMode) {
        return em.find(Beneficio.class, id, lockMode);
    }

    public Beneficio persist(Beneficio beneficio) {
        em.persist(beneficio);
        return beneficio;
    }

    public Beneficio merge(Beneficio beneficio) {
        return em.merge(beneficio);
    }

    public void remove(Beneficio beneficio) {
        em.remove(beneficio);
    }
}
