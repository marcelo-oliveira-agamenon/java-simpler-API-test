package com.digitalbank.service;

import com.digitalbank.dto.AccountDTO;
import com.digitalbank.exception.AccountNotFoundException;
import com.digitalbank.model.Account;
import com.digitalbank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountDTO.Response createAccount(AccountDTO.CreateRequest request) {
        Account account = Account.builder()
                .name(request.getName())
                .balance(request.getInitialBalance())
                .build();
        return AccountDTO.Response.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountDTO.Response> findAll() {
        return accountRepository.findAll()
                .stream()
                .map(AccountDTO.Response::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountDTO.Response findById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return AccountDTO.Response.from(account);
    }
}
