package com.iispl.service.impl;

import com.iispl.dao.TransactionDAO;
import com.iispl.dao.impl.TransactionDAOImpl;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.ServiceException;
import com.iispl.service.TransactionService;
import com.iispl.utility.IdGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TransactionServiceImpl implements TransactionService {

	private final TransactionDAO txnDAO = new TransactionDAOImpl();

	@Override
	public Transaction createTransaction(String fromBank, String toBank, String channel, BigDecimal amount, String drCr,
			String status, LocalDate txnDate) {
		try {
			// Time is auto-generated — user only gives date
			String txnId = IdGenerator.nextTxnId(txnDate);

			Transaction txn = new Transaction(txnId, fromBank.toUpperCase(), toBank.toUpperCase(),
					Transaction.Channel.valueOf(channel.toUpperCase()), amount, txnDate, LocalTime.now(), // auto-generated
																											// time
					Transaction.DrCr.valueOf(drCr.toUpperCase()), Transaction.Status.valueOf(status.toUpperCase()), null // batchId
																															// is
			// creation
			// time
			);
			txnDAO.insert(txn);
			return txn;

		} catch (IllegalArgumentException e) {
			throw new ServiceException("Invalid input: " + e.getMessage(), e);
		}
	}

	@Override
	public List<Transaction> getAllTransactions() {
		return txnDAO.findAll();
	}

	@Override
	public List<Transaction> getByDate(LocalDate date) {
		return txnDAO.findByDate(date);
	}

	@Override
	public Transaction getById(String txnId) {
		return txnDAO.findById(txnId);
	}
}