package com.iispl.service;

import com.iispl.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionService {
	Transaction createTransaction(String fromBank, String toBank, String channel, BigDecimal amount, String drCr,
			String status, LocalDate txnDate);

	List<Transaction> getAllTransactions();

	List<Transaction> getByDate(LocalDate date);

	Transaction getById(String txnId);
}