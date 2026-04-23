package com.finance.app.transaction.service;

import com.finance.app.account.model.Account;
import com.finance.app.account.repository.AccountRepository;
import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.common.exception.ApiException;
import com.finance.app.kafka.event.TransactionCreatedEvent;
import com.finance.app.kafka.producer.FinanceEventProducer;
import com.finance.app.transaction.dto.TransactionDto;
import com.finance.app.transaction.model.Transaction;
import com.finance.app.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final FinanceEventProducer eventProducer;

    @Transactional
    public TransactionDto.Response createTransaction(String email, TransactionDto.CreateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Account account = accountRepository.findByIdAndUserId(request.getAccountId(), user.getId())
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.NOT_FOUND));

        Transaction transaction = Transaction.builder()
                .user(user)
                .account(account)
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .description(request.getDescription())
                .transactionDate(request.getTransactionDate())
                .merchantName(request.getMerchantName())
                .currency(request.getCurrency())
                .build();

        // Update account balance
        if (request.getType() == Transaction.TransactionType.INCOME) {
            account.setBalance(account.getBalance().add(request.getAmount()));
        } else if (request.getType() == Transaction.TransactionType.EXPENSE) {
            account.setBalance(account.getBalance().subtract(request.getAmount()));
        }
        accountRepository.save(account);

        Transaction saved = transactionRepository.save(transaction);

        // Publish enriched Kafka event
        eventProducer.publishTransactionCreated(new TransactionCreatedEvent(
                saved.getId(), user.getId(), user.getEmail(), user.getFullName(),
                saved.getAmount(), saved.getType().name(),
                saved.getCategory(), saved.getDescription()));

        return toResponse(saved);
    }

    public Page<TransactionDto.Response> getTransactions(String email, Long accountId, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Page<Transaction> transactions = accountId != null
                ? transactionRepository.findByUserIdAndAccountIdOrderByTransactionDateDesc(user.getId(), accountId, pageable)
                : transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId(), pageable);

        return transactions.map(this::toResponse);
    }

    public TransactionDto.Response getTransaction(String email, Long txnId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Transaction txn = transactionRepository.findByIdAndUserId(txnId, user.getId())
                .orElseThrow(() -> new ApiException("Transaction not found", HttpStatus.NOT_FOUND));
        return toResponse(txn);
    }

    @Transactional
    public void deleteTransaction(String email, Long txnId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Transaction txn = transactionRepository.findByIdAndUserId(txnId, user.getId())
                .orElseThrow(() -> new ApiException("Transaction not found", HttpStatus.NOT_FOUND));

        Account account = txn.getAccount();
        if (txn.getType() == Transaction.TransactionType.INCOME) {
            account.setBalance(account.getBalance().subtract(txn.getAmount()));
        } else if (txn.getType() == Transaction.TransactionType.EXPENSE) {
            account.setBalance(account.getBalance().add(txn.getAmount()));
        }
        accountRepository.save(account);
        transactionRepository.delete(txn);
    }

    private TransactionDto.Response toResponse(Transaction t) {
        TransactionDto.Response r = new TransactionDto.Response();
        r.setId(t.getId());
        r.setAccountId(t.getAccount().getId());
        r.setAccountName(t.getAccount().getName());
        r.setAmount(t.getAmount());
        r.setType(t.getType());
        r.setCategory(t.getCategory());
        r.setDescription(t.getDescription());
        r.setTransactionDate(t.getTransactionDate());
        r.setMerchantName(t.getMerchantName());
        r.setCurrency(t.getCurrency());
        r.setRecurring(t.isRecurring());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
