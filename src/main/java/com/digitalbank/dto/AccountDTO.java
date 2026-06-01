package com.digitalbank.dto;

import com.digitalbank.model.Account;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDTO {

    @Data
    @Builder
    @Schema(description = "Requisição para criação de conta")
    public static class CreateRequest {

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
        @Schema(description = "Nome do titular", example = "João da Silva")
        private String name;

        @NotNull(message = "O saldo inicial é obrigatório.")
        @DecimalMin(value = "0.0", inclusive = true, message = "O saldo inicial não pode ser negativo.")
        @Schema(description = "Saldo inicial da conta", example = "1000.00")
        private BigDecimal initialBalance;
    }

    @Data
    @Builder
    @Schema(description = "Dados de uma conta")
    public static class Response {
        @Schema(description = "ID da conta", example = "1")
        private Long id;

        @Schema(description = "Nome do titular", example = "Alice Silva")
        private String name;

        @Schema(description = "Saldo atual", example = "5000.00")
        private BigDecimal balance;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Data de criação")
        private LocalDateTime createdAt;

        public static Response from(Account account) {
            return Response.builder()
                    .id(account.getId())
                    .name(account.getName())
                    .balance(account.getBalance())
                    .createdAt(account.getCreatedAt())
                    .build();
        }
    }
}
