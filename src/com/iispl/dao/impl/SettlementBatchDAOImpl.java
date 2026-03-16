package com.iispl.dao.impl;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.dao.SettlementBatchDAO;
import com.iispl.dao.TransactionDAO;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.DAOException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SettlementBatchDAOImpl implements SettlementBatchDAO {

	private final TransactionDAO txnDAO = new TransactionDAOImpl();

	@Override
	public void save(SettlementBatch batch) {
		String insertBatch = """
				INSERT INTO settlement_batch
				  (batch_id, settlement_date, from_bank, to_bank,
				   total_txn_count, gross_from_amount, gross_to_amount,
				   net_payable_amount, net_payer_bank, net_receiver_bank, batch_status)
				VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";
		String linkTxn = "UPDATE transactions SET batch_id = ? WHERE txn_id = ?";

		Connection conn = null;
		try {
			conn = ConnectionPool.getConnection();
			conn.setAutoCommit(false);

			try (PreparedStatement ps = conn.prepareStatement(insertBatch)) {
				ps.setString(1, batch.getBatchId());
				ps.setDate(2, Date.valueOf(batch.getSettlementDate()));
				ps.setString(3, batch.getFromBank());
				ps.setString(4, batch.getToBank());
				ps.setInt(5, batch.getRecordCount());
				ps.setBigDecimal(6, batch.getGrossFromAmount());
				ps.setBigDecimal(7, batch.getGrossToAmount());
				ps.setBigDecimal(8, batch.getNetPayableAmount());
				ps.setString(9, batch.getNetPayerBank());
				ps.setString(10, batch.getNetReceiverBank());
				ps.setString(11, "INITIATED");
				ps.executeUpdate();
			}

			try (PreparedStatement ps = conn.prepareStatement(linkTxn)) {
				for (Transaction t : batch.getTransactions()) {
					ps.setString(1, batch.getBatchId());
					ps.setString(2, t.getTxnId());
					ps.addBatch();
				}
				ps.executeBatch();
			}

			conn.commit();

		} catch (SQLException e) {
			if (conn != null)
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			e.printStackTrace();
			throw new DAOException("Failed to save batch: " + batch.getBatchId(), e);
		} finally {
			ConnectionPool.close(conn);
		}
	}

	@Override
	public List<SettlementBatch> findAll() {
		String sql = """
				SELECT batch_id, settlement_date, from_bank, to_bank,
				       total_txn_count, gross_from_amount, gross_to_amount,
				       net_payable_amount, net_payer_bank, net_receiver_bank
				FROM   settlement_batch
				ORDER  BY settlement_date DESC
				""";
		List<SettlementBatch> list = new ArrayList<>();
		try (Connection conn = ConnectionPool.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				String batchId = rs.getString("batch_id");
				List<Transaction> txns = txnDAO.findByBatchId(batchId);
				list.add(new SettlementBatch(batchId, rs.getDate("settlement_date").toLocalDate(),
						rs.getString("from_bank"), rs.getString("to_bank"), txns, rs.getBigDecimal("gross_from_amount"),
						rs.getBigDecimal("gross_to_amount"), rs.getBigDecimal("net_payable_amount"),
						rs.getString("net_payer_bank"), rs.getString("net_receiver_bank")));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch all batches", e);
		}
		return list;
	}

	@Override
	public SettlementBatch findById(String batchId) {
		String sql = """
				SELECT batch_id, settlement_date, from_bank, to_bank,
				       total_txn_count, gross_from_amount, gross_to_amount,
				       net_payable_amount, net_payer_bank, net_receiver_bank
				FROM   settlement_batch
				WHERE  batch_id = ?
				""";
		try (Connection conn = ConnectionPool.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, batchId);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next())
					return null;
				List<Transaction> txns = txnDAO.findByBatchId(batchId);
				return new SettlementBatch(rs.getString("batch_id"), rs.getDate("settlement_date").toLocalDate(),
						rs.getString("from_bank"), rs.getString("to_bank"), txns, rs.getBigDecimal("gross_from_amount"),
						rs.getBigDecimal("gross_to_amount"), rs.getBigDecimal("net_payable_amount"),
						rs.getString("net_payer_bank"), rs.getString("net_receiver_bank"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("Failed to fetch batch: " + batchId, e);
		}
	}
}