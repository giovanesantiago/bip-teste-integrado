package com.example.backend;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.model.Beneficio;
import com.example.backend.service.BeneficioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller REST para gerenciar Benefícios
 * Endpoints: GET, POST, PUT, DELETE e POST /transferir
 */
@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*") // Permitir requisições do Angular
@RequiredArgsConstructor
public class BeneficioController {

    private final BeneficioService service;

    /**
     * GET /api/v1/beneficios - Lista todos os benefícios
     */
    @GetMapping
    public ResponseEntity<List<Beneficio>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    /**
     * GET /api/v1/beneficios/{id} - Busca benefício por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Beneficio> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * POST /api/v1/beneficios - Cria novo benefício
     */
    @PostMapping
    // Suprime o aviso de XSS porque a validação já está implementada no BeneficioDTO
    // com @Pattern(regexp = "^[^<>]*$") que bloqueia caracteres HTML (<, >)
    @SuppressWarnings(value = "XSSVulnerability")
    public ResponseEntity<BeneficioDTO> criar(@Valid @RequestBody BeneficioDTO beneficioDTO) {
        BeneficioDTO beneficio = service.criar(beneficioDTO);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(beneficio);

    }

    /**
     * PUT /api/v1/beneficios/{id} - Atualiza benefício existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Beneficio> atualizar(
            @PathVariable Long id,
            @RequestBody Beneficio beneficio) {

        return ResponseEntity.ok(service.atualizar(id, beneficio));

    }

    /**
     * DELETE /api/v1/beneficios/{id} - Deleta benefício (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {

        service.deletar(id);
        return ResponseEntity.noContent().build();

    }

    /**
     * POST /api/v1/beneficios/transferir - Realiza transferência entre benefícios
     */
    @PostMapping("/transferir")
    public ResponseEntity<String> transferir(@RequestBody TransferenciaDTO dto) {

        service.transferir(dto);
        return ResponseEntity.ok("Transferência realizada com sucesso");

    }
}
