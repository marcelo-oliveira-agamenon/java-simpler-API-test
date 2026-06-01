package com.digitalbank.notification;

import com.digitalbank.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    /**
     * Simulates sending a notification to the customer after a successful transfer.
     * In a real scenario, this would integrate with an email/SMS/push provider.
     */
    public void notifyTransfer(Transaction transaction) {
        String senderName = transaction.getSender().getName();
        String receiverName = transaction.getReceiver().getName();
        String amount = transaction.getAmount().toPlainString();

        log.info("[NOTIFICATION] Remetente '{}' (ID {}): Transferência de R$ {} para '{}' (ID {}) realizada com sucesso. Transação ID: {}",
                senderName,
                transaction.getSender().getId(),
                amount,
                receiverName,
                transaction.getReceiver().getId(),
                transaction.getId());

        log.info("[NOTIFICATION] Destinatário '{}' (ID {}): Você recebeu R$ {} de '{}' (ID {}). Transação ID: {}",
                receiverName,
                transaction.getReceiver().getId(),
                amount,
                senderName,
                transaction.getSender().getId(),
                transaction.getId());
    }
}
