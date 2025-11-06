package com.example.backend.service;

import com.example.backend.common.BeneficioException;
import com.example.backend.common.TransferenciaException;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.model.Beneficio;
import com.example.backend.repository.BeneficioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o BeneficioService
 * Testa CRUD e a funcionalidade de transferência
 */
@SpringBootTest
@Transactional
class BeneficioServiceTest {

    @Autowired
    private BeneficioService service;

    @Autowired
    private BeneficioRepository repository;

    @Test
    void testCriarBeneficio() {
        // Arrange
        BeneficioDTO beneficio = new BeneficioDTO("Teste", "Descrição Teste", new BigDecimal("100.00"));

        // Act
        Beneficio salvo = service.criar(beneficio).forEntity();

        // Assert
        assertEquals("Teste", salvo.getNome());
        assertEquals(new BigDecimal("100.00"), salvo.getValor());
    }

    @Test
    void testCriarBeneficioComValorNegativo() {
        // Arrange
        BeneficioDTO beneficio = new BeneficioDTO("Teste", "Descrição", new BigDecimal("-100.00"));

        // Act & Assert
        assertThrows(BeneficioException.class, () -> service.criar(beneficio));
    }

    @Test
    void testBuscarPorId() {
        // Arrange
        Beneficio beneficio = new Beneficio("Teste", "Descrição", new BigDecimal("100.00"));
        Beneficio salvo = repository.save(beneficio);

        // Act
        Beneficio encontrado = service.buscarPorId(salvo.getId());

        // Assert
        assertNotNull(encontrado);
        assertEquals(salvo.getId(), encontrado.getId());
    }

    @Test
    void testAtualizar() {
        // Arrange
        Beneficio beneficio = new Beneficio("Original", "Descrição", new BigDecimal("100.00"));
        Beneficio salvo = repository.save(beneficio);

        // Act
        Beneficio atualizado = new Beneficio();
        atualizado.setNome("Atualizado");
        atualizado.setValor(new BigDecimal("200.00"));
        
        Beneficio resultado = service.atualizar(salvo.getId(), atualizado);

        // Assert
        assertEquals("Atualizado", resultado.getNome());
        assertEquals(new BigDecimal("200.00"), resultado.getValor());
    }

    @Test
    void testDeletar() {
        // Arrange
        Beneficio beneficio = new Beneficio("Teste", "Descrição", new BigDecimal("100.00"));
        Beneficio salvo = repository.save(beneficio);

        // Act
        service.deletar(salvo.getId());

        // Assert
        Beneficio deletado = repository.findById(salvo.getId()).orElse(null);
        assertNotNull(deletado);
        assertFalse(deletado.getAtivo()); // Soft delete
    }

    @Test
    void testTransferenciaComSucesso() {
        // Arrange
        Beneficio origem = repository.save(new Beneficio("Origem", "Desc", new BigDecimal("1000.00")));
        Beneficio destino = repository.save(new Beneficio("Destino", "Desc", new BigDecimal("500.00")));
        
        TransferenciaDTO dto = new TransferenciaDTO(origem.getId(), destino.getId(), new BigDecimal("300.00"));

        // Act
        service.transferir(dto);

        // Assert
        Beneficio origemAtualizada = repository.findById(origem.getId()).orElse(null);
        Beneficio destinoAtualizado = repository.findById(destino.getId()).orElse(null);
        
        assertNotNull(origemAtualizada);
        assertNotNull(destinoAtualizado);
        assertEquals(new BigDecimal("700.00"), origemAtualizada.getValor());
        assertEquals(new BigDecimal("800.00"), destinoAtualizado.getValor());
    }

    @Test
    void testTransferenciaSaldoInsuficiente() {
        // Arrange
        Beneficio origem = repository.save(new Beneficio("Origem", "Desc", new BigDecimal("100.00")));
        Beneficio destino = repository.save(new Beneficio("Destino", "Desc", new BigDecimal("500.00")));
        
        TransferenciaDTO dto = new TransferenciaDTO(origem.getId(), destino.getId(), new BigDecimal("200.00"));

        // Act & Assert
        assertThrows(TransferenciaException.class, () -> service.transferir(dto));
    }

    @Test
    void testTransferenciaValorNegativo() {
        // Arrange
        Beneficio origem = repository.save(new Beneficio("Origem", "Desc", new BigDecimal("1000.00")));
        Beneficio destino = repository.save(new Beneficio("Destino", "Desc", new BigDecimal("500.00")));
        
        TransferenciaDTO dto = new TransferenciaDTO(origem.getId(), destino.getId(), new BigDecimal("-100.00"));

        // Act & Assert
        assertThrows(TransferenciaException.class, () -> service.transferir(dto));
    }

    @Test
    void testTransferenciaMesmoBeneficio() {
        // Arrange
        Beneficio beneficio = repository.save(new Beneficio("Teste", "Desc", new BigDecimal("1000.00")));
        
        TransferenciaDTO dto = new TransferenciaDTO(beneficio.getId(), beneficio.getId(), new BigDecimal("100.00"));

        // Act & Assert
        assertThrows(TransferenciaException.class, () -> service.transferir(dto));
    }
}
