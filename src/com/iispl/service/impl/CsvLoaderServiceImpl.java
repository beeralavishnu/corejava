package com.iispl.service.impl;

import com.iispl.dao.TransactionDAO;
import com.iispl.dao.impl.TransactionDAOImpl;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.DAOException;
import com.iispl.service.CsvLoaderService;
import com.iispl.utility.CsvTransactionLoader;
import com.iispl.utility.CsvTransactionLoader.CsvRow;
import com.iispl.utility.DateUtils;
import com.iispl.utility.IdGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CsvLoaderServiceImpl implements CsvLoaderService {

    private final TransactionDAO txnDAO = new TransactionDAOImpl();

    @Override
    public LoadResult loadFromCsv(String filePath) {

        // 1. Read raw rows from CSV
        List<CsvRow> rows = CsvTransactionLoader.loadFromFile(filePath);

        int          totalRows = rows.size();
        int          inserted  = 0;
        int          skipped   = 0;
        List<String> errors    = new ArrayList<>();

        // 2. Validate and insert each row
        for (CsvRow row : rows) {
            try {

                // ── Validate FROM_BANK ─────────────────────────
                if (row.fromBank.isEmpty())
                    throw new IllegalArgumentException("FROM_BANK is empty");

                // ── Validate TO_BANK ───────────────────────────
                if (row.toBank.isEmpty())
                    throw new IllegalArgumentException("TO_BANK is empty");

                if (row.fromBank.equalsIgnoreCase(row.toBank))
                    throw new IllegalArgumentException(
                            "FROM_BANK and TO_BANK cannot be same: " + row.fromBank);

                // ── Validate CHANNEL ───────────────────────────
                Transaction.Channel channel;
                try {
                    channel = Transaction.Channel.valueOf(row.channel.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Invalid CHANNEL: '" + row.channel
                            + "'. Allowed: ATM,UPI,POS,NETBANKING,NEFT,IMPS,RTGS,CARD,CASH");
                }

                // ── Validate AMOUNT ────────────────────────────
                if (row.amount.isEmpty())
                    throw new IllegalArgumentException("AMOUNT is empty");

                BigDecimal amount;
                try {
                    amount = new BigDecimal(row.amount);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Invalid AMOUNT: '" + row.amount + "'");
                }
                if (amount.signum() <= 0)
                    throw new IllegalArgumentException("AMOUNT must be > 0");

                // ── Validate TXN_DATE ──────────────────────────
                if (row.txnDate.isEmpty())
                    throw new IllegalArgumentException("TXN_DATE is empty");

                LocalDate txnDate;
                try {
                    txnDate = DateUtils.parse(row.txnDate);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Invalid TXN_DATE: '" + row.txnDate
                            + "'. Use format DD-MM-YYYY");
                }

                // ── Validate DR_CR ─────────────────────────────
                Transaction.DrCr drCr;
                try {
                    drCr = Transaction.DrCr.valueOf(row.drCr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Invalid DR_CR: '" + row.drCr + "'. Allowed: DR, CR");
                }

                // ── Validate STATUS ────────────────────────────
                Transaction.Status status;
                try {
                    status = Transaction.Status.valueOf(row.status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Invalid STATUS: '" + row.status
                            + "'. Allowed: PENDING,SUCCESS,FAILED,REVERSED");
                }

                // ── Generate TXN ID ────────────────────────────
                String txnId = IdGenerator.nextTxnId(txnDate);

                // ── Build immutable Transaction ────────────────
                Transaction txn = new Transaction(
                        txnId,
                        row.fromBank.toUpperCase(),
                        row.toBank.toUpperCase(),
                        channel,
                        amount,
                        txnDate,
                        LocalTime.now(),    // auto-generated time
                        drCr,
                        status,
                        null                // batchId null at load time
                );

                // ── Insert to DB ───────────────────────────────
                txnDAO.insert(txn);
                inserted++;

                System.out.println(" Row " + row.lineNumber
                        + " inserted : " + txnId
                        + " | " + row.fromBank + " → " + row.toBank
                        + " | " + row.channel
                        + " | RS " + row.amount
                        + " | " + row.drCr
                        + " | " + row.status);

            } catch (IllegalArgumentException e) {
                skipped++;
                String err = "Row " + row.lineNumber + " skipped — " + e.getMessage();
                errors.add(err);
                System.out.println("  " + err);

            } catch (DAOException e) {
                skipped++;
                String err = "Row " + row.lineNumber + " DB error — " + e.getMessage();
                errors.add(err);
                System.out.println("  " + err);
            }
        }

        return new LoadResult(totalRows, inserted, skipped, errors);
    }
}