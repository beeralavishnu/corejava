package com.iispl.dao.impl;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.dao.TransactionDAO;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.DAOException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TransactionDAOImpl implements TransactionDAO {

	@Override
	public boolean insert(Transaction txn) {
		String sql = """
				INSERT INTO transactions
				  (txn_id, from_bank, to_bank, channel, amount,
				   txn_date, txn_time, dr_cr, status, batch_id)
				VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";
		try (Connection conn = ConnectionPool.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, txn.getTxnId());
			ps.setString(2, txn.getFromBank());
			ps.setString(3, txn.getToBank());
			ps.setString(4, txn.getChannel().name());
			ps.setBigDecimal(5, txn.getAmount());
			ps.setDate(6, Date.valueOf(txn.getTxnDate()));
			ps.setTime(7, Time.valueOf(txn.getTxnTime()));
			ps.setString(8, txn.getDrCr().name());
			ps.setString(9, txn.getStatus().name());
			ps.setNull(10, Types.VARCHAR);

			return ps.executeUpdate() == 1;

		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to insert transaction: " + txn.getTxnId(), e);
		}
	}

	@Override
	public List<Transaction> findAll() {
		String sql = """
				SELECT txn_id, from_bank, to_bank, channel, amount,
				       txn_date, txn_time, dr_cr, status, batch_id
				FROM   transactions
				ORDER  BY txn_date DESC, txn_time DESC
				""";
		try (Connection conn = ConnectionPool.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			return mapRows(rs);
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch all transactions", e);
		}
	}

	@Override
	public List<Transaction> findByDate(LocalDate date) {
		String sql = """
				SELECT txn_id, from_bank, to_bank, channel, amount,
				       txn_date, txn_time, dr_cr, status, batch_id
				FROM   transactions
				WHERE  txn_date = ?
				AND    batch_id IS NULL
				AND    status   = 'SUCCESS'
				ORDER  BY txn_time
				""";
		try (Connection conn = ConnectionPool.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setDate(1, Date.valueOf(date));
			try (ResultSet rs = ps.executeQuery()) {
				return mapRows(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch transactions for date: " + date, e);
		}
	}

	@Override
	public List<Transaction> findByBatchId(String batchId) {
		if (batchId == null || batchId.isBlank())
			return Collections.emptyList();
		String sql = """
				SELECT txn_id, from_bank, to_bank, channel, amount,
				       txn_date, txn_time, dr_cr, status, batch_id
				FROM   transactions
				WHERE  batch_id = ?
				ORDER  BY txn_time
				""";
		try (Connection conn = ConnectionPool.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, batchId);
			try (ResultSet rs = ps.executeQuery()) {
				return mapRows(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch transactions for batch: " + batchId, e);
		}
	}

	@Override
	public Transaction findById(String txnId) {
		String sql = """
				SELECT txn_id, from_bank, to_bank, channel, amount,
				       txn_date, txn_time, dr_cr, status, batch_id
				FROM   transactions
				WHERE  txn_id = ?
				""";
		try (Connection conn = ConnectionPool.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, txnId);
			try (ResultSet rs = ps.executeQuery()) {
				List<Transaction> list = mapRows(rs);
				return list.isEmpty() ? null : list.get(0);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch transaction: " + txnId, e);
		}
	}

	@Override
	public void updateBatchId(String txnId, String batchId, Connection conn) throws SQLException {
		String sql = "UPDATE transactions SET batch_id = ? WHERE txn_id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, batchId);
			ps.setString(2, txnId);
			ps.executeUpdate();
		}
	}

	private List<Transaction> mapRows(ResultSet rs) throws SQLException {
		List<Transaction> result = new ArrayList<>();
		while (rs.next()) {
			result.add(new Transaction(rs.getString("txn_id"), rs.getString("from_bank"), rs.getString("to_bank"),
					Transaction.Channel.valueOf(rs.getString("channel")), rs.getBigDecimal("amount"),
					rs.getDate("txn_date").toLocalDate(), rs.getTime("txn_time").toLocalTime(),
					Transaction.DrCr.valueOf(rs.getString("dr_cr")), Transaction.Status.valueOf(rs.getString("status")),
					rs.getString("batch_id")));
		}
		return result;
	}
}