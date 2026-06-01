package com.digitalbank.controller;

import com.digitalbank.dto.TransactionDTO;
import com.digitalbank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transferências", description = "Transferências entre contas e histórico de movimentações")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    @Operation(summary = "Realizar transferência", description = "Transfere um valor entre duas contas.")
    public ResponseEntity<TransactionDTO.Response> transfer(@Valid @RequestBody TransactionDTO.TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.transfer(request));
    }

    @GetMapping
    @Operation(summary = "Listar transferências", description = "Retorna todas as transferências registradas.")
    public ResponseEntity<List<TransactionDTO.Response>> listAll() {
        return ResponseEntity.ok(transactionService.findAll());
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Histórico por conta", description = "Retorna o histórico de movimentações de uma conta.")
    public ResponseEntity<List<TransactionDTO.Response>> listByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.findByAccountId(accountId));
    }
}
