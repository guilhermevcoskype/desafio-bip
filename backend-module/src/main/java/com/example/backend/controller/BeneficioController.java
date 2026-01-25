package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.service.BeneficioService;
import com.example.ejb.model.Beneficio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Benefícios", description = "Endpoints para realização do CRUD de benefícios e operações de transferência")
@RestController
@RequestMapping("/api/beneficios")
@CrossOrigin("*")
@RequiredArgsConstructor
public class BeneficioController {

    private final BeneficioService beneficioService;

    @Operation(summary = "Lista todos os benefícios ativos",
            description = "Retorna uma lista de benefícios que possuem o status 'ativo' como verdadeiro.")
    @ApiResponse(responseCode = "200", description = "Lista recuperada com sucesso")
    @GetMapping
    public List<BeneficioDTO> findAll() {
        return beneficioService.findByAtivoTrue()
                .stream()
                .map(BeneficioDTO::fromEntity)
                .toList();
    }

    @Operation(summary = "Busca um benefício por ID",
            description = "Verifica se o benefício existe e está ativo antes de retornar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Benefício encontrado"),
            @ApiResponse(responseCode = "404", description = "Benefício não encontrado ou inativo")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BeneficioDTO> find(@Parameter(description = "ID do benefício") @PathVariable Long id) {
        return ResponseEntity.ok(BeneficioDTO.fromEntity(beneficioService.findByIdAndAtivoTrue(id)));
    }

    @Operation(summary = "Cria um novo benefício",
            description = "Persiste um novo benefício no sistema com saldo inicial.")
    @ApiResponse(responseCode = "201", description = "Benefício criado com sucesso")
    @PostMapping
    public ResponseEntity<BeneficioDTO> create(@Valid @RequestBody BeneficioDTO dto) {
        Beneficio saved = beneficioService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(BeneficioDTO.fromEntity(saved));
    }

    @Operation(summary = "Atualiza um benefício existente",
            description = "Realiza a atualização dos dados. Requer o envio da 'version' correta para evitar conflitos (Locking Otimista).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Atualizado com sucesso"),
            @ApiResponse(responseCode = "409", description = "Conflito de concorrência: o registro foi alterado por outro usuário"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<BeneficioDTO> update(
            @Parameter(description = "ID do benefício a ser atualizado") @PathVariable Long id,
            @Valid @RequestBody BeneficioDTO dto) {

        Beneficio updated = beneficioService.update(id, dto);
        return ResponseEntity.ok(BeneficioDTO.fromEntity(updated));
    }

    @Operation(summary = "Inativa um benefício (Soft Delete)",
            description = "Muda o campo 'ativo' para false, mantendo o registro no banco para fins de auditoria.")
    @ApiResponse(responseCode = "204", description = "Benefício inativado com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "ID do benefício a ser inativado") @PathVariable Long id) {
        beneficioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Realiza transferência entre benefícios",
            description = "Operação que debita saldo da conta de origem e credita na conta de destino.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transferência realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Saldo insuficiente ou benefício de destino inválido/inativo")
    })
    @PostMapping("/transferir")
    public ResponseEntity<Void> transfer(
            @Parameter(description = "ID do benefício de origem") @RequestParam Long deId,
            @Parameter(description = "ID do benefício de destino") @RequestParam Long paraId,
            @Parameter(description = "Valor da transferência (deve ser positivo)") @RequestParam BigDecimal valor) {

        beneficioService.transfer(deId, paraId, valor);
        return ResponseEntity.ok().build();
    }
}