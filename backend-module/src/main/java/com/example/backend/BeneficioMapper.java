package com.example.backend;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.ejb.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioMapper {

    public Beneficio toEntity(BeneficioRequest request) {
        Beneficio beneficio = new Beneficio();
        beneficio.setNome(request.getNome());
        beneficio.setDescricao(request.getDescricao());
        beneficio.setValor(request.getValor());
        if (request.getAtivo() != null) {
            beneficio.setAtivo(request.getAtivo());
        }
        return beneficio;
    }

    public BeneficioResponse toResponse(Beneficio b) {
        return new BeneficioResponse(b.getId(), b.getNome(), b.getDescricao(), b.getValor(), b.getAtivo());
    }
}
