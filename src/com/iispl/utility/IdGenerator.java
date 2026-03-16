package com.iispl.utility;

import com.iispl.connectionpool.ConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class IdGenerator {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("ddMMyyyy");

    private IdGenerator() {}

    // TXN-11032026-0001
    public static String nextTxnId(LocalDate date) {
        String today  = date.format(DATE_FMT);
        String prefix = "TXN-" + today + "-";
        String sql    = "SELECT MAX(txn_id) FROM transactions WHERE txn_id LIKE ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next() && rs.getString(1) != null) {
                    String maxId = rs.getString(1);
                    next = Integer.parseInt(maxId.substring(maxId.lastIndexOf('-') + 1)) + 1;
                }
                return String.format("%s%04d", prefix, next);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate TXN ID", e);
        }
    }

    // BATCH-11032026-001
    public static String nextBatchId(LocalDate date) {
        String today  = date.format(DATE_FMT);
        String prefix = "BATCH-" + today + "-";
        String sql    = "SELECT MAX(batch_id) FROM settlement_batch WHERE batch_id LIKE ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next() && rs.getString(1) != null) {
                    String maxId = rs.getString(1);
                    next = Integer.parseInt(maxId.substring(maxId.lastIndexOf('-') + 1)) + 1;
                }
                return String.format("%s%03d", prefix, next);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate Batch ID", e);
        }
    }

    // MSG-11032026-001
    public static String nextMsgRef(LocalDate date) {
        String today  = date.format(DATE_FMT);
        String prefix = "MSG-" + today + "-";
        String sql    = "SELECT MAX(msg_ref) FROM settlement_message WHERE msg_ref LIKE ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next() && rs.getString(1) != null) {
                    String maxId = rs.getString(1);
                    next = Integer.parseInt(maxId.substring(maxId.lastIndexOf('-') + 1)) + 1;
                }
                return String.format("%s%03d", prefix, next);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate MSG REF", e);
        }
    }
}