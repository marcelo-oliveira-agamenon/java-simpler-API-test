package com.digitalbank.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long id) {
        super("Conta não encontrada com ID: " + id);
    }
}
