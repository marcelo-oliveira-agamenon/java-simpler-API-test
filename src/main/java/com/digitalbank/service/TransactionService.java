package com.digitalbank.service;

import com.digitalbank.dto.TransactionDTO;
import com.digitalbank.exception.AccountNotFoundException;
import com.digitalbank.exception.InsufficientBalanceException;
import com.digitalbank.exception.SameAccountTransferException;
import com.digitalbank.model.Account;
import com.digitalbank.model.Transaction;
import com.digitalbank.notification.NotificationService;
import com.digitalbank.repository.AccountRepository;
import com.digitalbank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    @Transactional
    public TransactionDTO.Response transfer(TransactionDTO.TransferRequest request) {
        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new SameAccountTransferException();
        }

        // Lock accounts in consistent order to avoid deadlock under high concurrency
        Long firstId = Math.min(request.getSenderId(), request.getReceiverId());
        Long secondId = Math.max(request.getSenderId(), request.getReceiverId());

        Account first = accountRepository.findByIdWithLock(firstId)
                .orElseThrow(() -> new AccountNotFoundException(firstId));
        Account second = accountRepository.findByIdWithLock(secondId)
                .orElseThrow(() -> new AccountNotFoundException(secondId));

        Account sender = first.getId().equals(request.getSenderId()) ? first : second;
        Account receiver = first.getId().equals(request.getReceiverId()) ? first : second;

        try {
            sender.debit(request.getAmount());
            receiver.credit(request.getAmount());
        } catch (IllegalStateException e) {
            throw new InsufficientBalanceException();
        }

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = Transaction.builder()
                .sender(sender)
                .receiver(receiver)
                .amount(request.getAmount())
                .status(Transaction.TransactionStatus.COMPLETED)
                .build();

        Transaction saved = transactionRepository.save(transaction);

        log.info("Transferência concluída: ID={}, de={}, para={}, valor={}",
                saved.getId(), sender.getName(), receiver.getName(), request.getAmount());

        notificationService.notifyTransfer(saved);

        return TransactionDTO.Response.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionDTO.Response> findByAccountId(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return transactionRepository.findAllByAccountId(accountId)
                .stream()
                .map(TransactionDTO.Response::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionDTO.Response> findAll() {
        return transactionRepository.findAll()
                .stream()
                .map(TransactionDTO.Response::from)
                .toList();
    }
}
