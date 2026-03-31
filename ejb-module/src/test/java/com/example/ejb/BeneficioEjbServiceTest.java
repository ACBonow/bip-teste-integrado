package com.example.ejb;

import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private BeneficioRepository repository;

    @InjectMocks
    private BeneficioEjbService service;

    private Beneficio origem;
    private Beneficio destino;

    @BeforeEach
    void setUp() {
        origem = new Beneficio();
        origem.setId(1L);
        origem.setNome("Beneficio A");
        origem.setValor(new BigDecimal("1000.00"));

        destino = new Beneficio();
        destino.setId(2L);
        destino.setNome("Beneficio B");
        destino.setValor(new BigDecimal("500.00"));
    }

    // --- transfer ---

    @Test
    void transfer_deveSubtrairEAdicionarValores() {
        when(repository.findByIdWithLock(1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(origem);
        when(repository.findByIdWithLock(2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(destino);

        service.transfer(1L, 2L, new BigDecimal("300.00"));

        assertEquals(new BigDecimal("700.00"), origem.getValor());
        assertEquals(new BigDecimal("800.00"), destino.getValor());
        verify(repository).merge(origem);
        verify(repository).merge(destino);
    }

    @Test
    void transfer_deveLancarQuandoFromIdNulo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(null, 2L, new BigDecimal("100.00")));
        assertEquals("fromId, toId e amount são obrigatórios", ex.getMessage());
        verify(repository, never()).findByIdWithLock(any(), any(LockModeType.class));
    }

    @Test
    void transfer_deveLancarQuandoToIdNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, null, new BigDecimal("100.00")));
    }

    @Test
    void transfer_deveLancarQuandoAmountNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 2L, null));
    }

    @Test
    void transfer_deveLancarQuandoAmountZero() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 2L, BigDecimal.ZERO));
        assertEquals("O valor de transferência deve ser positivo", ex.getMessage());
    }

    @Test
    void transfer_deveLancarQuandoAmountNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("-50.00")));
    }

    @Test
    void transfer_deveLancarQuandoOrigemNaoEncontrada() {
        when(repository.findByIdWithLock(99L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(null);
        when(repository.findByIdWithLock(2L,  LockModeType.PESSIMISTIC_WRITE)).thenReturn(destino);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(99L, 2L, new BigDecimal("100.00")));
        assertEquals("Benefício origem não encontrado: 99", ex.getMessage());
    }

    @Test
    void transfer_deveLancarQuandoDestinoNaoEncontrado() {
        when(repository.findByIdWithLock(1L,  LockModeType.PESSIMISTIC_WRITE)).thenReturn(origem);
        when(repository.findByIdWithLock(99L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 99L, new BigDecimal("100.00")));
        assertEquals("Benefício destino não encontrado: 99", ex.getMessage());
    }

    @Test
    void transfer_deveLancarQuandoSaldoInsuficiente() {
        when(repository.findByIdWithLock(1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(origem);
        when(repository.findByIdWithLock(2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(destino);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("9999.00")));
        assertEquals("Saldo insuficiente no benefício 1", ex.getMessage());
        verify(repository, never()).merge(any());
    }

    @Test
    void transfer_devePermitirTransferenciaExataDoSaldo() {
        when(repository.findByIdWithLock(1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(origem);
        when(repository.findByIdWithLock(2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(destino);

        service.transfer(1L, 2L, new BigDecimal("1000.00"));

        assertEquals(BigDecimal.ZERO.setScale(2), origem.getValor().setScale(2));
        assertEquals(new BigDecimal("1500.00"), destino.getValor());
    }

    // --- findAll ---

    @Test
    void findAll_deveRetornarListaDoRepository() {
        List<Beneficio> lista = List.of(origem, destino);
        when(repository.findAll()).thenReturn(lista);

        List<Beneficio> resultado = service.findAll();

        assertEquals(2, resultado.size());
    }

    // --- findById ---

    @Test
    void findById_deveRetornarBeneficio() {
        when(repository.findById(1L)).thenReturn(Optional.of(origem));
        assertEquals(Optional.of(origem), service.findById(1L));
    }

    @Test
    void findById_deveRetornarVazioQuandoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertTrue(service.findById(99L).isEmpty());
    }

    // --- create ---

    @Test
    void create_devePersistirBeneficioNovo() {
        Beneficio novo = new Beneficio();
        novo.setNome("Novo");
        novo.setValor(new BigDecimal("200.00"));

        when(repository.persist(novo)).thenReturn(novo);

        Beneficio resultado = service.create(novo);

        verify(repository).persist(novo);
        assertEquals(novo, resultado);
    }

    // --- update ---

    @Test
    void update_deveMergeQuandoBeneficioExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(origem));
        when(repository.merge(origem)).thenReturn(origem);

        Beneficio resultado = service.update(1L, origem);

        verify(repository).findById(1L);
        verify(repository).merge(origem);
        assertEquals(origem, resultado);
    }

    // --- delete ---

    @Test
    void delete_deveRemoverBeneficioExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(origem));

        service.delete(1L);

        verify(repository).remove(origem);
    }

    @Test
    void delete_deveLancarQuandoNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.delete(99L));
        assertEquals("Benefício não encontrado: 99", ex.getMessage());
    }
}
