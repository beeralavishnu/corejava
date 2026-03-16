package com.iispl.main;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.SettlementMessage;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.ServiceException;
import com.iispl.service.CsvLoaderService;
import com.iispl.service.CsvLoaderService.LoadResult;
import com.iispl.service.SettlementService;
import com.iispl.service.SettlementSummaryService;
import com.iispl.service.TransactionService;
import com.iispl.service.impl.CsvLoaderServiceImpl;
import com.iispl.service.impl.SettlementServiceImpl;
import com.iispl.service.impl.SettlementSummaryServiceImpl;
import com.iispl.service.impl.TransactionServiceImpl;
import com.iispl.utility.DateUtils;

public class ConsoleUI {

	private static final Scanner sc = new Scanner(System.in);
	private static final TransactionService txnService = new TransactionServiceImpl();
	private static final SettlementService batchService = new SettlementServiceImpl();
	private static final SettlementSummaryService summaryService = new SettlementSummaryServiceImpl();
	private static final CsvLoaderService csvService = new CsvLoaderServiceImpl();

	private static final String LINE  = "─".repeat(120);
	private static final String DLINE = "═".repeat(120);
	private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

	// MAIN

	public static void main(String[] args) {

		Runtime.getRuntime().addShutdownHook(new Thread(ConnectionPool::shutdown));

		println(DLINE);
		println("    IISPL Inter-Bank Settlement System");
		println("    Date : " + DateUtils.format(LocalDate.now())
				+ "    Time : " + LocalTime.now().format(TIME_FMT));
		println(DLINE);

		boolean running = true;
		while (running) {
			println("\n" + LINE);
			println("  MAIN MENU");
			println(LINE);
			println("  1.  Transaction");
			println("  2.  Settlement");
			println("  3.  View Batch Summary");
			println("  4.  Settlement Summary Report");
			println("  5.  Load Transactions from CSV File");
			println("  0.  Exit");
			println(LINE);

			switch (read("Enter choice").trim()) {
				case "1" -> transactionMenu();
				case "2" -> settlementMenu();
				case "3" -> viewBatchSummary();
				case "4" -> settlementSummaryMenu();
				case "5" -> loadFromCsv();
				case "0" -> {
					running = false;
					println("\n  Goodbye!");
					println("  System Closed : " + DateUtils.format(LocalDate.now())
							+ "  " + LocalTime.now().format(TIME_FMT));
					println(DLINE);
				}
				default -> println("   Invalid option. Try again.");
			}
		}
		sc.close();
	}

	// 1. TRANSACTION MENU

	private static void transactionMenu() {
		boolean back = false;
		while (!back) {
			println("\n" + LINE);
			println("  1. TRANSACTION");
			println(LINE);
			println("  1.1  Create Transaction");
			println("  1.2  View All Transactions");
			println("  0.   Back to Main Menu");
			println(LINE);
			switch (read("Enter choice").trim()) {
				case "1.1", "1" -> createTransaction();
				case "1.2", "2" -> viewAllTransactions();
				case "0"        -> back = true;
				default         -> println("    Invalid option.");
			}
		}
	}

	// ── 1.1 Create Transaction ────────────────────────────────────────────

	private static void createTransaction() {
		println("\n  ── Create Transaction ──");

		// From Bank
		String fromBank = read("  From Bank (e.g. SBI)").toUpperCase().trim();

		// To Bank
		String toBank;
		while (true) {
			toBank = read("  To Bank   (e.g. HDFC)").toUpperCase().trim();
			if (toBank.equals(fromBank)) {
				println("   From Bank and To Bank cannot be the same. Try again.");
			} else {
				break;
			}
		}

		// Channel
		println("  Channels : " + Arrays.stream(Transaction.Channel.values())
				.map(Enum::name).collect(Collectors.joining(" | ")));
		String channel = read("  Channel").toUpperCase().trim();

		// Amount
		BigDecimal amount = null;
		while (amount == null) {
			try {
				amount = new BigDecimal(read("  Amount").trim());
				if (amount.signum() <= 0) {
					println("  Amount must be greater than 0.");
					amount = null;
				}
			} catch (NumberFormatException e) {
				println("  Invalid number. Please enter a valid amount.");
			}
		}

		// DR / CR
		println("  ─────────────────────────────────────────────────");
		println("  DR = Debit  → Money going OUT from " + fromBank);
		println("  CR = Credit → Money coming IN  to  " + fromBank);
		println("  ─────────────────────────────────────────────────");
		String drCr = "";
		while (!drCr.equals("DR") && !drCr.equals("CR")) {
			drCr = read("  DR or CR").toUpperCase().trim();
			if (!drCr.equals("DR") && !drCr.equals("CR"))
				println("  ⚠  Enter DR or CR only.");
		}

		// Status
		println("  Status : " + Arrays.stream(Transaction.Status.values())
				.map(Enum::name).collect(Collectors.joining(" | ")));
		String status = read("  Status").toUpperCase().trim();

		// Date — user gives date; time AUTO-GENERATED
		LocalDate txnDate = null;
		while (txnDate == null) {
			try {
				txnDate = DateUtils.parse(read("  Transaction Date (DD-MM-YYYY)"));
			} catch (IllegalArgumentException e) {
				println("   " + e.getMessage());
			}
		}

		try {
			Transaction txn = txnService.createTransaction(
					fromBank, toBank, channel, amount, drCr, status, txnDate);

			println("\n   Transaction Recorded Successfully!");
			println(LINE);
			println("  TXN ID           : " + txn.getTxnId());
			println("  From Bank        : " + txn.getFromBank()
					+ "  →  Money DEBITED  from " + txn.getFromBank());
			println("  To Bank          : " + txn.getToBank()
					+ "  →  Money CREDITED to   " + txn.getToBank());
			println("  Channel          : " + txn.getChannel());
			println("  Amount           : RS " + formatAmt(txn.getAmount()));
			println("  DR / CR          : " + txn.getDrCr()
					+ "  ( " + drCrLabel(txn.getDrCr(), txn.getFromBank()) + " )");
			println("  Status           : " + txn.getStatus());
			println("  Transaction Date : " + DateUtils.format(txn.getTxnDate()));
			println("  Transaction Time : " + txn.getTxnTime().format(TIME_FMT)
					+ "  ← Auto-generated");
			println(LINE);

		} catch (ServiceException e) {
			println("   Error: " + e.getMessage());
		} catch (IllegalArgumentException e) {
			println("   Invalid input: " + e.getMessage());
		}
	}

	// ── 1.2 View All Transactions
	private static void viewAllTransactions() {
		println("\n  ── All Transactions (including FAILED) ──");

		List<Transaction> list = txnService.getAllTransactions();
		if (list.isEmpty()) {
			println("  (no transactions found)");
			return;
		}

		println(LINE);
		println(String.format("  %-22s  %-11s  %15s  %-4s  %-12s  %-8s",
				"TXN ID", "CHANNEL", "AMOUNT", "D/C", "DATE", "TIME"));
		println(LINE);

		for (Transaction t : list) {
			println(String.format("  %-22s  %-11s  %15s  %-4s  %-12s  %-8s",
					t.getTxnId(),
					t.getChannel(),
					"RS " + formatAmt(t.getAmount()),
					t.getDrCr(),
					DateUtils.format(t.getTxnDate()),
					t.getTxnTime().format(TIME_FMT)));
		}
		println(LINE);

		// Count summary
		long total    = list.size();
		long success  = list.stream().filter(t -> t.getStatus() == Transaction.Status.SUCCESS).count();
		long failed   = list.stream().filter(t -> t.getStatus() == Transaction.Status.FAILED).count();
		long pending  = list.stream().filter(t -> t.getStatus() == Transaction.Status.PENDING).count();
		long reversed = list.stream().filter(t -> t.getStatus() == Transaction.Status.REVERSED).count();

		// DR/CR totals for SUCCESS only
		BigDecimal totalDr = list.stream()
				.filter(t -> t.getStatus() == Transaction.Status.SUCCESS
						  && t.getDrCr() == Transaction.DrCr.DR)
				.map(Transaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal totalCr = list.stream()
				.filter(t -> t.getStatus() == Transaction.Status.SUCCESS
						  && t.getDrCr() == Transaction.DrCr.CR)
				.map(Transaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		println(String.format(
				"  Total : %d  |  Success : %d  |  Failed : %d  |  Pending : %d  |  Reversed : %d",
				total, success, failed, pending, reversed));
		println(String.format(
				"  Total DR (Money OUT) : RS %s  |  Total CR (Money IN) : RS %s",
				formatAmt(totalDr), formatAmt(totalCr)));
	}

	// 2. SETTLEMENT MENU

	private static void settlementMenu() {
		boolean back = false;
		while (!back) {
			println("\n" + LINE);
			println("  2. SETTLEMENT");
			println(LINE);
			println("  2.1  Create Settlement Batch");
			println("  2.2  View All Batch-wise Transactions");
			println("  0.   Back to Main Menu");
			println(LINE);
			switch (read("Enter choice").trim()) {
				case "2.1", "1" -> createSettlementBatch();
				case "2.2", "2" -> viewBatchWiseTransactions();
				case "0"        -> back = true;
				default         -> println("  ⚠  Invalid option.");
			}
		}
	}

	// ── 2.1 Create Settlement Batch 
	private static void createSettlementBatch() {
		println("\n  ── Create Settlement Batch ──");

		LocalDate settlementDate = null;
		while (settlementDate == null) {
			try {
				settlementDate = DateUtils.parse(read("  Settlement Date (DD-MM-YYYY)"));
			} catch (IllegalArgumentException e) {
				println("  ⚠  " + e.getMessage());
			}
		}

		try {
			println("\n  Fetching SUCCESS transactions for : "
					+ DateUtils.format(settlementDate) + " ...");

			SettlementBatch batch = batchService.createBatch(settlementDate);
			SettlementMessage msg = batchService.getMessageByBatchId(batch.getBatchId());

			println("  Transactions found : " + batch.getRecordCount());

			// Netting breakdown box
			println("\n  ┌──────────────────────────────────────────────────────────────┐");
			println("  │   INTER-BANK NETTING CALCULATION                             │");
			println("  │   Settlement Date : " + DateUtils.format(settlementDate)
					+ "                              │");
			println("  └──────────────────────────────────────────────────────────────┘");

			println("\n  Bank Pair : " + batch.getFromBank() + "  ↔  " + batch.getToBank());
			println(LINE);

			for (Transaction t : batch.getTransactions()) {
				println(String.format("  %-8s → %-8s  RS %12s  ( %s | %s | %s | %s )",
						t.getFromBank(),
						t.getToBank(),
						formatAmt(t.getAmount()),
						t.getTxnId(),
						t.getChannel(),
						t.getTxnTime().format(TIME_FMT),
						drCrLabel(t.getDrCr(), t.getFromBank())));
			}

			println(LINE);
			println(String.format("  Gross %-8s → %-8s  :  RS %12s",
					batch.getFromBank(), batch.getToBank(),
					formatAmt(batch.getGrossFromAmount())));
			println(String.format("  Gross %-8s → %-8s  :  RS %12s",
					batch.getToBank(), batch.getFromBank(),
					formatAmt(batch.getGrossToAmount())));
			println(LINE);
			println("  NET POSITION  (After Netting Applied)");
			println(LINE);
			println(String.format("  NET PAYABLE by %-8s  :  RS %12s  →  TO  %s",
					batch.getNetPayerBank(),
					formatAmt(batch.getNetPayableAmount()),
					batch.getNetReceiverBank()));
			println(LINE);

			// Batch result
			println("\n Settlement Batch Created Successfully!");
			println(LINE);
			println("  Batch ID         : " + batch.getBatchId());
			println("  Settlement Date  : " + DateUtils.format(batch.getSettlementDate()));
			println("  Bank Pair        : " + batch.getFromBank() + " ↔ " + batch.getToBank());
			println("  Total Txns       : " + batch.getRecordCount());
			println("  Gross " + batch.getFromBank() + " → " + batch.getToBank()
					+ "  :  RS " + formatAmt(batch.getGrossFromAmount()));
			println("  Gross " + batch.getToBank() + " → " + batch.getFromBank()
					+ "  :  RS " + formatAmt(batch.getGrossToAmount()));
			println("  Net Payable      : RS " + formatAmt(batch.getNetPayableAmount()));
			println("  Net Payer        : " + batch.getNetPayerBank());
			println("  Net Receiver     : " + batch.getNetReceiverBank());
			println(LINE);

			if (msg != null)
				printSettlementMessageBox(msg);

		} catch (ServiceException e) {
			println("" + e.getMessage());
		}
	}

	// ── Settlement Message Box ────────────────────────────────────────────

	private static void printSettlementMessageBox(SettlementMessage msg) {
		println("\n  ╔══════════════════════════════════════════════════════════════════╗");
		println("  ║         SETTLEMENT PAYMENT MESSAGE                              ║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║                                                                  ║");
		println("  ║  MSG REF          : " + pad(msg.getMsgRef(), 47)                         + "║");
		println("  ║  SETTLEMENT DATE  : " + pad(DateUtils.format(msg.getSettlementDate()), 47) + "║");
		println("  ║  FROM BANK        : " + pad(msg.getFromBank(), 47)                        + "║");
		println("  ║  TO BANK          : " + pad(msg.getToBank(), 47)                          + "║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  TRANSACTION COUNT SUMMARY                                      ║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  Total Txn Count  : " + pad(String.valueOf(msg.getTotalTxnCount()), 47)   + "║");
		println("  ║  Success Count    : " + pad(String.valueOf(msg.getSuccessTxnCount()), 47) + "║");
		println("  ║  Failed  Count    : " + pad(String.valueOf(msg.getFailedTxnCount()), 47)  + "║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  DR / CR BREAKDOWN  (SUCCESS transactions only)                 ║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  DR Count         : " + pad(String.valueOf(msg.getDrCount()), 47)         + "║");
		println("  ║  DR Total Amount  : " + pad("RS " + formatAmt(msg.getTotalDrAmount()), 47)+ "║");
		println("  ║  CR Count         : " + pad(String.valueOf(msg.getCrCount()), 47)         + "║");
		println("  ║  CR Total Amount  : " + pad("RS " + formatAmt(msg.getTotalCrAmount()), 47)+ "║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  NETTING                                                        ║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  Gross " + msg.getFromBank() + " → " + msg.getToBank()
				+ "    : " + pad("RS " + formatAmt(msg.getGrossFromAmount()), 41) + "║");
		println("  ║  Gross " + msg.getToBank() + " → " + msg.getFromBank()
				+ "    : " + pad("RS " + formatAmt(msg.getGrossToAmount()), 41)   + "║");
		println("  ║  NET PAYABLE      : " + pad("RS " + formatAmt(msg.getNetPayableAmount()), 47) + "║");
		println("  ║  NET PAYER        : " + pad(msg.getNetPayerBank(), 47)                    + "║");
		println("  ║  NET RECEIVER     : " + pad(msg.getNetReceiverBank(), 47)                 + "║");
		println("  ╠══════════════════════════════════════════════════════════════════╣");
		println("  ║  INSTRUCTION : " + pad(msg.getNetPayerBank() + " TO PAY  RS "
				+ formatAmt(msg.getNetPayableAmount())
				+ "  TO " + msg.getNetReceiverBank(), 52) + "║");
		println("  ║  STATUS      : " + pad("SETTLEMENT INITIATED", 52)                       + "║");
		println("  ╚══════════════════════════════════════════════════════════════════╝");
	}

	// ── 2.2 View Batch-wise Transactions

	private static void viewBatchWiseTransactions() {
		println("\n  ── Batch-wise Transactions ──");

		List<SettlementBatch> batches = batchService.getAllBatches();
		if (batches.isEmpty()) {
			println("  (no batches found)");
			return;
		}

		println(LINE);
		println(String.format("  %-26s  %-12s  %-17s  %5s  %14s",
				"Batch ID", "Date", "Bank Pair", "Txns", "Net Payable"));
		println(LINE);
		for (SettlementBatch b : batches) {
			println(String.format("  %-26s  %-12s  %-8s ↔ %-8s  %5d  RS %12s",
					b.getBatchId(),
					DateUtils.format(b.getSettlementDate()),
					b.getFromBank(), b.getToBank(),
					b.getRecordCount(),
					formatAmt(b.getNetPayableAmount())));
		}
		println(LINE);

		String batchId = read("\n  Enter Batch ID to view transactions (0 to go back)");
		if (batchId.trim().equals("0")) return;

		SettlementBatch batch = batchService.getBatchById(batchId.trim());
		if (batch == null) {
			println("   Batch not found : " + batchId);
			return;
		}

		println("\n  Batch   : " + batch.getBatchId());
		println("  Date    : " + DateUtils.format(batch.getSettlementDate()));
		println("  Banks   : " + batch.getFromBank() + " ↔ " + batch.getToBank());
		println(LINE);
		println(String.format("  %-22s  %-10s  %-10s  %-11s  %15s  %-4s  %-10s  %-8s",
				"TXN ID", "FROM", "TO", "CHANNEL", "AMOUNT", "D/C", "STATUS", "TIME"));
		println(LINE);
		for (Transaction t : batch.getTransactions()) {
			println(String.format("  %-22s  %-10s  %-10s  %-11s  %15s  %-4s  %-10s  %-8s",
					t.getTxnId(),
					t.getFromBank(),
					t.getToBank(),
					t.getChannel(),
					"RS " + formatAmt(t.getAmount()),
					t.getDrCr(),
					t.getStatus(),
					t.getTxnTime().format(TIME_FMT)));
		}
		println(LINE);
		println("  Gross " + batch.getFromBank() + " → " + batch.getToBank()
				+ "  :  RS " + formatAmt(batch.getGrossFromAmount()));
		println("  Gross " + batch.getToBank() + " → " + batch.getFromBank()
				+ "  :  RS " + formatAmt(batch.getGrossToAmount()));
		println("  Net Payable ( " + batch.getNetPayerBank() + " )  :  RS "
				+ formatAmt(batch.getNetPayableAmount())
				+ "  →  " + batch.getNetReceiverBank());
	}

	
	// 3. VIEW BATCH SUMMARY
	

	private static void viewBatchSummary() {
		println("\n  ── Batch Summary ──");

		List<SettlementBatch> batches = batchService.getAllBatches();
		if (batches.isEmpty()) {
			println("  (no batches found)");
			return;
		}

		println(LINE);
		println(String.format("  %-26s  %-12s  %-19s  %5s  %13s  %13s  %14s",
				"Batch ID", "Date", "Bank Pair", "Txns",
				"Gross →", "Gross ←", "Net Payable"));
		println(LINE);
		for (SettlementBatch b : batches) {
			println(String.format("  %-26s  %-12s  %-8s ↔ %-8s  %5d  RS%10s  RS%10s  RS%12s",
					b.getBatchId(),
					DateUtils.format(b.getSettlementDate()),
					b.getFromBank(), b.getToBank(),
					b.getRecordCount(),
					formatAmt(b.getGrossFromAmount()),
					formatAmt(b.getGrossToAmount()),
					formatAmt(b.getNetPayableAmount())));
			println(String.format("  %50s Net Payer : %-10s → %s",
					"", b.getNetPayerBank(), b.getNetReceiverBank()));
		}
		println(LINE);
		println("  Total Batches : " + batches.size());
	}

	
	// 4. SETTLEMENT SUMMARY REPORT MENU
	

	private static void settlementSummaryMenu() {
		boolean back = false;
		while (!back) {
			println("\n" + LINE);
			println("  4. SETTLEMENT SUMMARY REPORT");
			println(LINE);
			println("  4.1  Summary by Batch ID");
			println("  4.2  All Summaries");
			println("  4.3  Summary by Date");
			println("  0.   Back to Main Menu");
			println(LINE);
			switch (read("Enter choice").trim()) {
				case "4.1", "1" -> summaryByBatchId();
				case "4.2", "2" -> allSummaries();
				case "4.3", "3" -> summaryByDate();
				case "0"        -> back = true;
				default         -> println("  ⚠  Invalid option.");
			}
		}
	}

	// ── 4.1 Summary by Batch ID 

	private static void summaryByBatchId() {
		String batchId = read("  Enter Batch ID").trim();
		try {
			SettlementMessage msg = summaryService.getSummaryByBatchId(batchId);
			summaryService.printSummary(msg);
		} catch (ServiceException e) {
			println("" + e.getMessage());
		}
	}

	// ── 4.2 All Summaries ─────────────────────────────────────────────────

	private static void allSummaries() {
		try {
			List<SettlementMessage> list = summaryService.getAllSummaries();

			if (list.isEmpty()) {
				println("  (no summaries found)");
				return;
			}

			println("\n  ── All Settlement Summaries ──");
			println(LINE);
			println(String.format("  %-20s  %-26s  %-12s  %7s  %8s  %15s  %8s  %15s  %15s",
					"MSG REF", "BATCH ID", "DATE",
					"TOTAL", "DR COUNT", "DR AMOUNT",
					"CR COUNT", "CR AMOUNT", "NET PAYABLE"));
			println(LINE);

			for (SettlementMessage m : list) {
				println(String.format("  %-20s  %-26s  %-12s  %7d  %8d  %15s  %8d  %15s  %15s",
						m.getMsgRef(),
						m.getBatchId(),
						DateUtils.format(m.getSettlementDate()),
						m.getTotalTxnCount(),
						m.getDrCount(),
						"RS " + formatAmt(m.getTotalDrAmount()),
						m.getCrCount(),
						"RS " + formatAmt(m.getTotalCrAmount()),
						"RS " + formatAmt(m.getNetPayableAmount())));
			}

			println(LINE);

			// ── Column totals 
			int        totalTxns    = list.stream().mapToInt(SettlementMessage::getTotalTxnCount).sum();
			int        totalDrCount = list.stream().mapToInt(SettlementMessage::getDrCount).sum();
			int        totalCrCount = list.stream().mapToInt(SettlementMessage::getCrCount).sum();
			BigDecimal totalDrAmt   = list.stream()
					.map(SettlementMessage::getTotalDrAmount)
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal totalCrAmt   = list.stream()
					.map(SettlementMessage::getTotalCrAmount)
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal totalNet     = list.stream()
					.map(SettlementMessage::getNetPayableAmount)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			println(String.format("  %-20s  %-26s  %-12s  %7d  %8d  %15s  %8d  %15s  %15s",
					"── TOTAL ──", "", "",
					totalTxns,
					totalDrCount,
					"RS " + formatAmt(totalDrAmt),
					totalCrCount,
					"RS " + formatAmt(totalCrAmt),
					"RS " + formatAmt(totalNet)));

			println(LINE);
			println("  Total Summaries : " + list.size());

			// ── Detail view option 
			String choice = read("\n  Enter MSG REF for detail view (0 to skip)").trim();
			if (!choice.equals("0")) {
				list.stream()
						.filter(m -> m.getMsgRef().equalsIgnoreCase(choice))
						.findFirst()
						.ifPresentOrElse(
								summaryService::printSummary,
								() -> println("   MSG REF not found : " + choice));
			}

		} catch (ServiceException e) {
			println("" + e.getMessage());
		}
	}

	// ── 4.3 Summary by Date 
	private static void summaryByDate() {
		LocalDate date = null;
		while (date == null) {
			try {
				date = DateUtils.parse(read("  Enter Date (DD-MM-YYYY)"));
			} catch (IllegalArgumentException e) {
				println("  ⚠  " + e.getMessage());
			}
		}
		try {
			List<SettlementMessage> list = summaryService.getSummariesByDate(date);
			if (list.isEmpty()) {
				println("  (no summaries found for " + DateUtils.format(date) + ")");
				return;
			}
			println("\n  Summaries for : " + DateUtils.format(date));
			for (SettlementMessage m : list) {
				summaryService.printSummary(m);
			}
		} catch (ServiceException e) {
			println(" " + e.getMessage());
		}
	}

	// 5. LOAD TRANSACTIONS FROM CSV FILE

	private static void loadFromCsv() {
		println("\n  ── Load Transactions from CSV File ──");
		println(LINE);
		println("  CSV Column Format Required:");
		println("  FROM_BANK,TO_BANK,CHANNEL,AMOUNT,TXN_DATE,DR_CR,STATUS");
		println(LINE);
		println("  VALID VALUES:");
		println("  CHANNEL  : ATM | UPI | POS | NETBANKING | NEFT | IMPS | RTGS | CARD | CASH");
		println("  DR_CR    : DR | CR");
		println("  STATUS   : PENDING | SUCCESS | FAILED | REVERSED");
		println("  TXN_DATE : DD-MM-YYYY  (e.g. 11-03-2026)");
		println("  Note     : Time is AUTO-GENERATED — do NOT add a time column");
		println(LINE);
		println("  A file chooser window will open. Select your .csv file.");
		println(LINE);

		read("  Press ENTER to open the file chooser...").trim();

		// ── Apply system look and feel ────────────────────────────────────
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) {}

		// ── Open JFileChooser on Event Dispatch Thread ────────────────────
		final String[] selectedPath = { null };

		try {
			SwingUtilities.invokeAndWait(() -> {
				JFileChooser chooser = new JFileChooser();
				chooser.setDialogTitle("Select CSV Transaction File");
				chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
				chooser.setMultiSelectionEnabled(false);

				// Show CSV files only — user can still switch to All Files
				FileNameExtensionFilter csvFilter =
						new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
				chooser.addChoosableFileFilter(csvFilter);
				chooser.setFileFilter(csvFilter);

				int result = chooser.showOpenDialog(null);

				if (result == JFileChooser.APPROVE_OPTION) {
					selectedPath[0] = chooser.getSelectedFile().getAbsolutePath();
				}
			});
		} catch (Exception e) {
			// Headless fallback — ask for path manually
			println("   File chooser could not open : " + e.getMessage());
			println("  Falling back to manual path entry.");
			String fallback = read("  Enter full CSV file path").trim();
			if (fallback.isEmpty()) {
				println(" File path cannot be empty. Returning to menu.");
				return;
			}
			selectedPath[0] = fallback;
		}

		// User cancelled the dialog
		if (selectedPath[0] == null) {
			println("  ⚠  No file selected. Returning to menu.");
			return;
		}

		String filePath = selectedPath[0];

		// Validate file 
		if (!filePath.toLowerCase().endsWith(".csv")) {
			println("  Selected file is not a CSV file.");
			println("  Tip : In Excel → File → Save As → CSV (Comma delimited)");
			return;
		}

		File file = new File(filePath);
		if (!file.exists() || !file.isFile()) {
			println("   File not found : " + filePath);
			return;
		}

		// Confirm 
		println("\n  File selected : " + file.getName());
		println("  Full path     : " + file.getAbsolutePath());
		println("  File size     : " + file.length() + " bytes");
		println(LINE);

		String confirm = read("  Proceed with loading? (Y/N)").trim().toUpperCase();
		if (!confirm.equals("Y")) {
			println("  Load cancelled. Returning to menu.");
			return;
		}

		//Load and insert 
		try {
			println("\n  Loading transactions...");
			println(LINE);

			LoadResult result = csvService.loadFromCsv(filePath);

			println(LINE);
			println("\n  ── Load Complete ──");
			println(LINE);
			println("  File             : " + file.getName());
			println("  Total Rows Read  : " + result.totalRows);
			println("  Inserted         : " + result.inserted);
			println("  Skipped / Errors : " + result.skipped);
			println(LINE);

			if (!result.errors.isEmpty()) {
				println("  ERROR DETAILS:");
				for (String err : result.errors) {
					println("" + err);
				}
				println(LINE);
			}

			if (result.inserted > 0) {
				println("   " + result.inserted
						+ " transaction(s) successfully loaded into database.");
			} else {
				println("   No transactions were loaded. Check the error details above.");
			}

		} catch (RuntimeException e) {
			println("   Failed to read file : " + e.getMessage());
			println("  Make sure:");
			println("    1. The file is a valid CSV");
			println("    2. The file is not currently open in Excel");
		}
	}

	// HELPERS

	private static String drCrLabel(Transaction.DrCr drCr, String bank) {
		return drCr == Transaction.DrCr.DR
				? "Debit  — Money OUT from " + bank
				: "Credit — Money IN  to   " + bank;
	}

	private static String formatAmt(BigDecimal amt) {
		if (amt == null) return "0.00";
		return String.format("%,.2f", amt);
	}

	private static String pad(String s, int width) {
		if (s == null) s = "";
		if (s.length() >= width) return s.substring(0, width);
		return s + " ".repeat(width - s.length());
	}

	private static void println(String s) {
		System.out.println(s);
	}

	private static String read(String prompt) {
		System.out.print(prompt + ": ");
		return sc.nextLine();
	}
}