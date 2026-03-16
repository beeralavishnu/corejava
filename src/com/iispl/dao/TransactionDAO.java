package com.iispl.dao;

import com.iispl.entity.Transaction;
import java.time.LocalDate;
import java.util.List;

public interface TransactionDAO {
	boolean insert(Transaction txn);

	List<Transaction> findAll();

	List<Transaction> findByDate(LocalDate date);

	List<Transaction> findByBatchId(String batchId);

	Transaction findById(String txnId);

	void updateBatchId(String txnId, String batchId, java.sql.Connection conn) throws java.sql.SQLException;
}