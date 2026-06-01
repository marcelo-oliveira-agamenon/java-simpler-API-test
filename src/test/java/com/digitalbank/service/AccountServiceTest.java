package com.digitalbank.service;

import com.digitalbank.dto.AccountDTO;
import com.digitalbank.exception.AccountNotFoundException;
import com.digitalbank.model.Account;
import com.digitalbank.repository.AccountRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    @DisplayName("Deve criar conta com sucesso")
    void shouldCreateAccount() {
        AccountDTO.CreateRequest request = AccountDTO.CreateRequest.builder()
                .name("João da Silva")
                .initialBalance(new BigDecimal("2000.00"))
                .build();

        Account saved = Account.builder()
                .id(1L)
                .name("João da Silva")
                .balance(new BigDecimal("2000.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.save(any())).thenReturn(saved);

        AccountDTO.Response response = accountService.createAccount(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("João da Silva");
        assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("2000.00"));
    }

    @Test
    @DisplayName("Deve retornar todas as contas")
    void shouldReturnAllAccounts() {
        Account a1 = Account.builder().id(1L).name("Alice").balance(BigDecimal.TEN).createdAt(LocalDateTime.now()).build();
        Account a2 = Account.builder().id(2L).name("Bruno").balance(BigDecimal.ONE).createdAt(LocalDateTime.now()).build();

        when(accountRepository.findAll()).thenReturn(List.of(a1, a2));

        List<AccountDTO.Response> result = accountService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Deve retornar conta por ID")
    void shouldReturnAccountById() {
        Account account = Account.builder()
                .id(1L)
                .name("Alice Silva")
                .balance(new BigDecimal("5000.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountDTO.Response response = accountService.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Alice Silva");
    }

    @Test
    @DisplayName("Deve lançar exceção quando conta não encontrada")
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findById(99L))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("99");
    }
}
