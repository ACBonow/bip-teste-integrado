package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Stateless
@Component
public class BeneficioEjbService implements BeneficioService {

    private final BeneficioRepository repository;

    public BeneficioEjbService(BeneficioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId == null || toId == null || amount == null) {
            throw new IllegalArgumentException("fromId, toId e amount são obrigatórios");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor de transferência deve ser positivo");
        }

        Beneficio from = repository.findByIdWithLock(fromId, LockModeType.PESSIMISTIC_WRITE);
        Beneficio to   = repository.findByIdWithLock(toId,   LockModeType.PESSIMISTIC_WRITE);

        if (from == null) {
            throw new IllegalArgumentException("Benefício origem não encontrado: " + fromId);
        }
        if (to == null) {
            throw new IllegalArgumentException("Benefício destino não encontrado: " + toId);
        }
        if (from.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente no benefício " + fromId);
        }

        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        repository.merge(from);
        repository.merge(to);
    }

    public List<Beneficio> findAll() {
        return repository.findAll();
    }

    public Optional<Beneficio> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Beneficio create(Beneficio beneficio) {
        return repository.persist(beneficio);
    }

    @Transactional
    public Beneficio update(Long id, Beneficio beneficio) {
        Beneficio existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Benefício não encontrado: " + id));
        existing.setNome(beneficio.getNome());
        existing.setDescricao(beneficio.getDescricao());
        existing.setValor(beneficio.getValor());
        if (beneficio.getAtivo() != null) {
            existing.setAtivo(beneficio.getAtivo());
        }
        return repository.merge(existing);
    }

    @Transactional
    public void delete(Long id) {
        Beneficio beneficio = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Benefício não encontrado: " + id));
        repository.remove(beneficio);
    }
}
