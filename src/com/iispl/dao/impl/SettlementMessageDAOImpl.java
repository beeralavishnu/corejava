package com.iispl.dao.impl;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.dao.SettlementMessageDAO;
import com.iispl.entity.SettlementMessage;
import com.iispl.exceptions.DAOException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SettlementMessageDAOImpl implements SettlementMessageDAO {

    @Override
    public void save(SettlementMessage msg) {
        String sql = """
                INSERT INTO settlement_message
                  (msg_ref, batch_id, settlement_date,
                   from_bank, to_bank,
                   total_txn_count, success_txn_count, failed_txn_count,
                   dr_count, dr_total_amount,
                   cr_count, cr_total_amount,
                   gross_from_amount, gross_to_amount,
                   net_payable_amount, net_payer_bank, net_receiver_bank)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,     msg.getMsgRef());
            ps.setString(2,     msg.getBatchId());
            ps.setDate(3,       Date.valueOf(msg.getSettlementDate()));
            ps.setString(4,     msg.getFromBank());
            ps.setString(5,     msg.getToBank());
            ps.setInt(6,        msg.getTotalTxnCount());
            ps.setInt(7,        msg.getSuccessTxnCount());
            ps.setInt(8,        msg.getFailedTxnCount());
            ps.setInt(9,        msg.getDrCount());
            ps.setBigDecimal(10, msg.getTotalDrAmount());
            ps.setInt(11,       msg.getCrCount());
            ps.setBigDecimal(12, msg.getTotalCrAmount());
            ps.setBigDecimal(13, msg.getGrossFromAmount());
            ps.setBigDecimal(14, msg.getGrossToAmount());
            ps.setBigDecimal(15, msg.getNetPayableAmount());
            ps.setString(16,    msg.getNetPayerBank());
            ps.setString(17,    msg.getNetReceiverBank());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("Failed to save settlement message", e);
        }
    }

    @Override
    public List<SettlementMessage> findAll() {
        String sql = """
                SELECT * FROM settlement_message
                ORDER BY settlement_date DESC
                """;
        List<SettlementMessage> list = new ArrayList<>();
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("Failed to fetch settlement messages", e);
        }
        return list;
    }

    @Override
    public SettlementMessage findByBatchId(String batchId) {
        String sql = "SELECT * FROM settlement_message WHERE batch_id = ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, batchId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DAOException("Failed to fetch message for batch: " + batchId, e);
        }
    }

    private SettlementMessage mapRow(ResultSet rs) throws SQLException {
        return new SettlementMessage(
                rs.getString("msg_ref"),
                rs.getString("batch_id"),
                rs.getDate("settlement_date").toLocalDate(),
                rs.getString("from_bank"),
                rs.getString("to_bank"),
                rs.getInt("total_txn_count"),
                rs.getInt("success_txn_count"),
                rs.getInt("failed_txn_count"),
                rs.getBigDecimal("dr_total_amount"),
                rs.getBigDecimal("cr_total_amount"),
                rs.getInt("dr_count"),
                rs.getInt("cr_count"),
                rs.getBigDecimal("gross_from_amount"),
                rs.getBigDecimal("gross_to_amount"),
                rs.getBigDecimal("net_payable_amount"),
                rs.getString("net_payer_bank"),
                rs.getString("net_receiver_bank")
        );
    }
}