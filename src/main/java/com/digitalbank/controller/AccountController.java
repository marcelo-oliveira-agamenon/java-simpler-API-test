package com.digitalbank.controller;

import com.digitalbank.dto.AccountDTO;
import com.digitalbank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Contas", description = "Gestão de contas bancárias")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "Criar conta", description = "Cria uma nova conta bancária com saldo inicial.")
    public ResponseEntity<AccountDTO.Response> createAccount(@Valid @RequestBody AccountDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));
    }

    @GetMapping
    @Operation(summary = "Listar contas", description = "Retorna todas as contas cadastradas.")
    public ResponseEntity<List<AccountDTO.Response>> listAccounts() {
        return ResponseEntity.ok(accountService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta", description = "Retorna os dados de uma conta pelo ID.")
    public ResponseEntity<AccountDTO.Response> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.findById(id));
    }
}
