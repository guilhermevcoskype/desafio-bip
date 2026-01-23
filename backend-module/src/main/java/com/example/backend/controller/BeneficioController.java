package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.service.BeneficioService;
import com.example.ejb.model.Beneficio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/beneficios")
@CrossOrigin("*")
@RequiredArgsConstructor
public class BeneficioController {

    private final BeneficioService beneficioService;

    @GetMapping
    public List<BeneficioDTO> findAll() {
        return beneficioService.findByAtivoTrue()
                .stream()
                .map(BeneficioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficioDTO> find(@PathVariable Long id) {
        return ResponseEntity.ok(BeneficioDTO.fromEntity(beneficioService.findByIdAndAtivoTrue(id)));
    }

    @PostMapping
    public ResponseEntity<BeneficioDTO> create(@Valid @RequestBody BeneficioDTO dto) {
        Beneficio saved = beneficioService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(BeneficioDTO.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BeneficioDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BeneficioDTO dto) {

        Beneficio updated = beneficioService.update(id, dto);
        return ResponseEntity.ok(BeneficioDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        beneficioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transferir")
    public ResponseEntity<Void> transfer(
            @RequestParam Long deId,
            @RequestParam Long paraId,
            @RequestParam BigDecimal valor) {

        beneficioService.transfer(deId, paraId, valor);
        return ResponseEntity.ok().build();
    }

}