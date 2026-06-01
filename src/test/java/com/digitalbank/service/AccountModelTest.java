package com.digitalbank.service;

import com.digitalbank.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountModelTest {

    @Test
    @DisplayName("Deve debitar valor corretamente")
    void shouldDebitCorrectly() {
        Account account = Account.builder()
                .id(1L)
                .name("Alice")
                .balance(new BigDecimal("1000.00"))
                .build();

        account.debit(new BigDecimal("300.00"));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("700.00"));
    }

    @Test
    @DisplayName("Deve creditar valor corretamente")
    void shouldCreditCorrectly() {
        Account account = Account.builder()
                .id(1L)
                .name("Bruno")
                .balance(new BigDecimal("500.00"))
                .build();

        account.credit(new BigDecimal("250.00"));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("750.00"));
    }

    @Test
    @DisplayName("Deve lançar exceção ao debitar com saldo insuficiente")
    void shouldThrowOnInsufficientDebit() {
        Account account = Account.builder()
                .id(1L)
                .name("Alice")
                .balance(new BigDecimal("100.00"))
                .build();

        assertThatThrownBy(() -> account.debit(new BigDecimal("500.00")))
                .isInstanceOf(IllegalStateException.class);
    }
}
