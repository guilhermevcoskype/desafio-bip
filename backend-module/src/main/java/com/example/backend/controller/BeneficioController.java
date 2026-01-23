package com.example.backend.controller;

import com.example.backend.service.BeneficioService;
import com.example.ejb.model.Beneficio;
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

    @PostMapping("/transferir")
    public ResponseEntity<Void> transfer(
            @RequestParam Long deId,
            @RequestParam Long paraId,
            @RequestParam BigDecimal valor) {

        beneficioService.transfer(deId, paraId, valor);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Beneficio> findAll() {
        return beneficioService.findByAtivoTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficio> find(@PathVariable Long id) {
        return ResponseEntity.ok(beneficioService.findByIdAndAtivoTrue(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Beneficio create(@RequestBody Beneficio beneficio) {
        return beneficioService.save(beneficio);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        beneficioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}