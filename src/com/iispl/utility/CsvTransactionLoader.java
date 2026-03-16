package com.iispl.utility;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads transactions from a CSV file using Core Java only.
 * No external libraries needed.
 *
 * CSV Format (Row 1 = header, data from Row 2):
 * FROM_BANK,TO_BANK,CHANNEL,AMOUNT,TXN_DATE,DR_CR,STATUS
 * SBI,HDFC,UPI,5000,01-03-2026,DR,SUCCESS
 *
 * How to create CSV from Excel:
 *   File → Save As → CSV (Comma delimited) (.csv)
 */
public final class CsvTransactionLoader {

    private CsvTransactionLoader() {}

    /**
     * Reads all data rows from the CSV file.
     * @param filePath full path to the .csv file
     * @return list of CsvRow (one per data row)
     */
    public static List<CsvRow> loadFromFile(String filePath) {
        List<CsvRow> rows = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            int    lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Skip header row
                if (lineNumber == 1) continue;

                // Skip blank lines
                if (line.trim().isEmpty()) continue;

                // Split by comma
                String[] cols = line.split(",", -1);

                // Must have exactly 7 columns
                if (cols.length < 7) {
                    System.out.println("  ⚠  Row " + lineNumber
                            + " skipped — expected 7 columns, found " + cols.length);
                    continue;
                }

                rows.add(new CsvRow(
                        cols[0].trim(),   // FROM_BANK
                        cols[1].trim(),   // TO_BANK
                        cols[2].trim(),   // CHANNEL
                        cols[3].trim(),   // AMOUNT
                        cols[4].trim(),   // TXN_DATE
                        cols[5].trim(),   // DR_CR
                        cols[6].trim(),   // STATUS
                        lineNumber
                ));
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read CSV file: " + filePath + " — " + e.getMessage(), e);
        }

        return rows;
    }

    // ── Inner class — raw row data ────────────────────────────────────────

    public static class CsvRow {
        public final String fromBank;
        public final String toBank;
        public final String channel;
        public final String amount;
        public final String txnDate;
        public final String drCr;
        public final String status;
        public final int    lineNumber;

        public CsvRow(String fromBank, String toBank, String channel,
                      String amount, String txnDate, String drCr,
                      String status, int lineNumber) {
            this.fromBank   = fromBank;
            this.toBank     = toBank;
            this.channel    = channel;
            this.amount     = amount;
            this.txnDate    = txnDate;
            this.drCr       = drCr;
            this.status     = status;
            this.lineNumber = lineNumber;
        }
    }
}