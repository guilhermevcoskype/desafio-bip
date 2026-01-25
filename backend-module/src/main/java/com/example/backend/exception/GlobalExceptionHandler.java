package com.example.backend.exception;

import com.example.backend.dto.ErrorDTO;
import com.example.ejb.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Captura erros de validação (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(new ErrorDTO(msg, 400, System.currentTimeMillis()));
    }

    // Captura erro de Locking Otimista (Versão errada)
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorDTO> handleConcurrency(ObjectOptimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorDTO(
                "Este registro foi alterado por outro usuário. Por favor, recarregue os dados.",
                409, System.currentTimeMillis()
        ));
    }

    // Captura erro de negócio (Como valores inválidos e saldo insuficiente)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorDTO> handleRuntime(BusinessException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDTO(
                ex.getMessage(),
                400, System.currentTimeMillis()
        ));
    }

    // Captura suas RuntimeExceptions personalizadas (como o "não encontrado")
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDTO> handleRuntime(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorDTO(
                ex.getMessage(),
                400, System.currentTimeMillis()
        ));
    }
}