package com.example.ejb;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BeneficioService {
    List<Beneficio> findAll();
    Optional<Beneficio> findById(Long id);
    Beneficio create(Beneficio beneficio);
    Beneficio update(Long id, Beneficio beneficio);
    void delete(Long id);
    void transfer(Long fromId, Long toId, BigDecimal amount);
}
