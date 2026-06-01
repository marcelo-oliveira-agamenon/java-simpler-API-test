package com.digitalbank.dto;

import com.digitalbank.model.Transaction;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {

    @Data
    @Builder
    @Schema(description = "Requisição de transferência")
    public static class TransferRequest {

        @NotNull(message = "O ID do remetente é obrigatório.")
        @Schema(description = "ID da conta de origem", example = "1")
        private Long senderId;

        @NotNull(message = "O ID do destinatário é obrigatório.")
        @Schema(description = "ID da conta de destino", example = "2")
        private Long receiverId;

        @NotNull(message = "O valor é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor mínimo da transferência é R$ 0,01.")
        @Schema(description = "Valor a transferir", example = "150.00")
        private BigDecimal amount;
    }

    @Data
    @Builder
    @Schema(description = "Resultado de uma transferência")
    public static class Response {

        @Schema(description = "ID da transação", example = "10")
        private Long id;

        @Schema(description = "ID do remetente", example = "1")
        private Long senderId;

        @Schema(description = "Nome do remetente", example = "Alice Silva")
        private String senderName;

        @Schema(description = "ID do destinatário", example = "2")
        private Long receiverId;

        @Schema(description = "Nome do destinatário", example = "Bruno Costa")
        private String receiverName;

        @Schema(description = "Valor transferido", example = "150.00")
        private BigDecimal amount;

        @Schema(description = "Status da transação", example = "COMPLETED")
        private Transaction.TransactionStatus status;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Data/hora da transação")
        private LocalDateTime createdAt;

        public static Response from(Transaction t) {
            return Response.builder()
                    .id(t.getId())
                    .senderId(t.getSender().getId())
                    .senderName(t.getSender().getName())
                    .receiverId(t.getReceiver().getId())
                    .receiverName(t.getReceiver().getName())
                    .amount(t.getAmount())
                    .status(t.getStatus())
                    .createdAt(t.getCreatedAt())
                    .build();
        }
    }
}
