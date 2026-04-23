package com.finance.app.account.service;

import com.finance.app.account.dto.AccountDto;
import com.finance.app.account.model.Account;
import com.finance.app.account.repository.AccountRepository;
import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountDto.Response createAccount(String email, AccountDto.CreateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Account account = Account.builder()
                .user(user)
                .name(request.getName())
                .type(request.getType())
                .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .description(request.getDescription())
                .build();

        return toResponse(accountRepository.save(account));
    }

    public List<AccountDto.Response> getUserAccounts(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return accountRepository.findByUserIdAndActiveTrue(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public AccountDto.Response getAccount(String email, Long accountId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Account account = accountRepository.findByIdAndUserId(accountId, user.getId())
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.NOT_FOUND));
        return toResponse(account);
    }

    @Transactional
    public AccountDto.Response updateAccount(String email, Long accountId, AccountDto.UpdateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Account account = accountRepository.findByIdAndUserId(accountId, user.getId())
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.NOT_FOUND));

        if (request.getName() != null) account.setName(request.getName());
        if (request.getDescription() != null) account.setDescription(request.getDescription());
        if (request.getActive() != null) account.setActive(request.getActive());

        return toResponse(accountRepository.save(account));
    }

    @Transactional
    public void deleteAccount(String email, Long accountId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Account account = accountRepository.findByIdAndUserId(accountId, user.getId())
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.NOT_FOUND));
        account.setActive(false);
        accountRepository.save(account);
    }

    private AccountDto.Response toResponse(Account account) {
        AccountDto.Response response = new AccountDto.Response();
        response.setId(account.getId());
        response.setName(account.getName());
        response.setType(account.getType());
        response.setBalance(account.getBalance());
        response.setCurrency(account.getCurrency());
        response.setDescription(account.getDescription());
        response.setActive(account.isActive());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }
}
