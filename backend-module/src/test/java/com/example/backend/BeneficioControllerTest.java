package com.example.backend;

import com.example.ejb.Beneficio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // --- GET /api/v1/beneficios ---

    @Test
    void list_deveRetornarBeneficiosDoSeed() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome", is("Beneficio A")))
                .andExpect(jsonPath("$[1].nome", is("Beneficio B")));
    }

    // --- GET /api/v1/beneficios/{id} ---

    @Test
    void get_deveRetornarBeneficioPorId() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Beneficio A")))
                .andExpect(jsonPath("$.valor", is(1000.00)));
    }

    @Test
    void get_deveRetornar404QuandoNaoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios/999"))
                .andExpect(status().isNotFound());
    }

    // --- POST /api/v1/beneficios ---

    @Test
    void create_deveCriarBeneficioERetornar201() throws Exception {
        Beneficio novo = new Beneficio();
        novo.setNome("Beneficio C");
        novo.setDescricao("Novo benefício");
        novo.setValor(new BigDecimal("750.00"));

        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome", is("Beneficio C")))
                .andExpect(jsonPath("$.valor", is(750.00)));
    }

    // --- PUT /api/v1/beneficios/{id} ---

    @Test
    void update_deveAtualizarBeneficioExistente() throws Exception {
        Beneficio atualizado = new Beneficio();
        atualizado.setNome("Beneficio A Atualizado");
        atualizado.setValor(new BigDecimal("1200.00"));

        mockMvc.perform(put("/api/v1/beneficios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Beneficio A Atualizado")))
                .andExpect(jsonPath("$.valor", is(1200.00)));
    }

    // --- DELETE /api/v1/beneficios/{id} ---

    @Test
    void delete_deveRemoverBeneficioERetornar204() throws Exception {
        mockMvc.perform(delete("/api/v1/beneficios/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_deveRetornar422QuandoNaoExiste() throws Exception {
        mockMvc.perform(delete("/api/v1/beneficios/999"))
                .andExpect(status().isUnprocessableEntity());
    }

    // --- POST /api/v1/beneficios/transfer ---

    @Test
    void transfer_deveTransferirValorEntrebeneficiosERetornar204() throws Exception {
        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .param("fromId", "1")
                        .param("toId", "2")
                        .param("amount", "200.00"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(jsonPath("$.valor", is(800.00)));

        mockMvc.perform(get("/api/v1/beneficios/2"))
                .andExpect(jsonPath("$.valor", is(700.00)));
    }

    @Test
    void transfer_deveRetornar422QuandoSaldoInsuficiente() throws Exception {
        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .param("fromId", "1")
                        .param("toId", "2")
                        .param("amount", "9999.00"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void transfer_deveRetornar422QuandoOrigemNaoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .param("fromId", "999")
                        .param("toId", "2")
                        .param("amount", "100.00"))
                .andExpect(status().isUnprocessableEntity());
    }
}
