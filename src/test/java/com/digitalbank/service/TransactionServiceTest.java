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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransactionService transactionService;

    private Account sender;
    private Account receiver;

    @BeforeEach
    void setUp() {
        sender = Account.builder()
                .id(1L)
                .name("Alice Silva")
                .balance(new BigDecimal("1000.00"))
                .createdAt(LocalDateTime.now())
                .build();

        receiver = Account.builder()
                .id(2L)
                .name("Bruno Costa")
                .balance(new BigDecimal("500.00"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve realizar transferência com sucesso")
    void shouldTransferSuccessfully() {
        TransactionDTO.TransferRequest request = TransactionDTO.TransferRequest.builder()
                .senderId(1L)
                .receiverId(2L)
                .amount(new BigDecimal("200.00"))
                .build();

        when(accountRepository.findByIdWithLock(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByIdWithLock(2L)).thenReturn(Optional.of(receiver));
        when(accountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Transaction savedTransaction = Transaction.builder()
                .id(1L)
                .sender(sender)
                .receiver(receiver)
                .amount(new BigDecimal("200.00"))
                .status(Transaction.TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(transactionRepository.save(any())).thenReturn(savedTransaction);

        TransactionDTO.Response response = transactionService.transfer(request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(Transaction.TransactionStatus.COMPLETED);
        assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(sender.getBalance()).isEqualByComparingTo(new BigDecimal("800.00"));
        assertThat(receiver.getBalance()).isEqualByComparingTo(new BigDecimal("700.00"));

        verify(notificationService).notifyTransfer(savedTransaction);
    }

    @Test
    @DisplayName("Deve lançar exceção ao transferir para a mesma conta")
    void shouldThrowWhenSameAccount() {
        TransactionDTO.TransferRequest request = TransactionDTO.TransferRequest.builder()
                .senderId(1L)
                .receiverId(1L)
                .amount(new BigDecimal("100.00"))
                .build();

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(SameAccountTransferException.class);

        verifyNoInteractions(accountRepository, transactionRepository, notificationService);
    }

    @Test
    @DisplayName("Deve lançar exceção com saldo insuficiente")
    void shouldThrowWhenInsufficientBalance() {
        TransactionDTO.TransferRequest request = TransactionDTO.TransferRequest.builder()
                .senderId(1L)
                .receiverId(2L)
                .amount(new BigDecimal("9999.00"))
                .build();

        when(accountRepository.findByIdWithLock(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findByIdWithLock(2L)).thenReturn(Optional.of(receiver));

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(InsufficientBalanceException.class);

        verify(transactionRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("Deve lançar exceção quando conta remetente não existe")
    void shouldThrowWhenSenderNotFound() {
        TransactionDTO.TransferRequest request = TransactionDTO.TransferRequest.builder()
                .senderId(99L)
                .receiverId(2L)
                .amount(new BigDecimal("100.00"))
                .build();

        when(accountRepository.findByIdWithLock(2L)).thenReturn(Optional.of(receiver));
        when(accountRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    @DisplayName("Deve retornar histórico de movimentações por conta")
    void shouldReturnTransactionHistoryByAccount() {
        when(accountRepository.existsById(1L)).thenReturn(true);

        Transaction t = Transaction.builder()
                .id(1L)
                .sender(sender)
                .receiver(receiver)
                .amount(new BigDecimal("100.00"))
                .status(Transaction.TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(transactionRepository.findAllByAccountId(1L)).thenReturn(List.of(t));

        List<TransactionDTO.Response> result = transactionService.findByAccountId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar histórico de conta inexistente")
    void shouldThrowWhenAccountNotFoundInHistory() {
        when(accountRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> transactionService.findByAccountId(99L))
                .isInstanceOf(AccountNotFoundException.class);
    }
}
