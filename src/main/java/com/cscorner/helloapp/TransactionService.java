package com.cscorner.helloapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository repository;

    public List<Transaction> getAllTransactions() {
        return repository.findAll();
    }

    public String saveTransaction(Transaction transaction) {
        if (transaction.getAmount() <= 0) {
            return "Amount must be positive!";
        }

        List<Transaction> existingTransactions = repository.findByWalletId(transaction.getWalletId());

        // Wallet ID must be unique per user
        if (!existingTransactions.isEmpty() &&
                !existingTransactions.get(0).getUserName().equals(transaction.getUserName())) {
            return "Wallet ID already belongs to another user!";
        }

        if (transaction.getTransactionType().equals("Debit")) {
            double balance = existingTransactions.stream()
                .mapToDouble(t -> t.getTransactionType().equals("Credit") ? t.getAmount() : -t.getAmount())
                .sum();

            if (transaction.getAmount() > balance) {
                return "Insufficient balance!";
            }
        }

        repository.save(transaction);
        return "success";
    }
}