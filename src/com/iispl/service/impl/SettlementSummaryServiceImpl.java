package com.iispl.service.impl;

import com.iispl.dao.SettlementMessageDAO;
import com.iispl.dao.impl.SettlementMessageDAOImpl;
import com.iispl.entity.SettlementMessage;
import com.iispl.exceptions.ServiceException;
import com.iispl.service.SettlementSummaryService;
import com.iispl.utility.DateUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class SettlementSummaryServiceImpl implements SettlementSummaryService {

	private final SettlementMessageDAO msgDAO = new SettlementMessageDAOImpl();

	// ── Get summary for a single batch ───────────────────────────────────

	@Override
	public SettlementMessage getSummaryByBatchId(String batchId) {
		if (batchId == null || batchId.isBlank())
			throw new ServiceException("Batch ID must not be blank");

		SettlementMessage msg = msgDAO.findByBatchId(batchId);
		if (msg == null)
			throw new ServiceException("No settlement summary found for batch: " + batchId);

		return msg;
	}

	// ── Get all summaries ─────────────────────────────────────────────────

	@Override
	public List<SettlementMessage> getAllSummaries() {
		List<SettlementMessage> list = msgDAO.findAll();
		if (list.isEmpty())
			throw new ServiceException("No settlement summaries found");
		return list;
	}

	// ── Get summaries filtered by date ────────────────────────────────────

	@Override
	public List<SettlementMessage> getSummariesByDate(LocalDate date) {
		if (date == null)
			throw new ServiceException("Date must not be null");

		List<SettlementMessage> list = msgDAO.findAll().stream().filter(m -> m.getSettlementDate().equals(date))
				.collect(Collectors.toList());

		if (list.isEmpty())
			throw new ServiceException("No settlement summaries found for date: " + DateUtils.format(date));

		return list;
	}

	// ── Print formatted summary to console ───────────────────────────────

	@Override
	public void printSummary(SettlementMessage msg) {

		String line = "─".repeat(68);
		String dline = "═".repeat(68);

		System.out.println("\n" + dline);
		System.out.println("  SETTLEMENT SUMMARY REPORT");
		System.out.println(dline);

		// ── Header ──────────────────────────────────────────────────────
		System.out.println("  MSG REF          : " + msg.getMsgRef());
		System.out.println("  Batch ID         : " + msg.getBatchId());
		System.out.println("  Settlement Date  : " + DateUtils.format(msg.getSettlementDate()));
		System.out.println("  From Bank        : " + msg.getFromBank());
		System.out.println("  To Bank          : " + msg.getToBank());
		System.out.println(line);

		// ── Transaction counts ───────────────────────────────────────────
		System.out.println("  TRANSACTION COUNT SUMMARY");
		System.out.println(line);
		System.out.printf("  %-30s : %d%n", "Total Transactions", msg.getTotalTxnCount());
		System.out.printf("  %-30s : %d%n", "Success Transactions", msg.getSuccessTxnCount());
		System.out.printf("  %-30s : %d%n", "Failed  Transactions", msg.getFailedTxnCount());
		System.out.println(line);

		// ── DR / CR breakdown ────────────────────────────────────────────
		System.out.println("  DR / CR BREAKDOWN  (SUCCESS transactions only)");
		System.out.println(line);
		System.out.printf("  %-30s : %d%n", "DR Count (Debit)", msg.getDrCount());
		System.out.printf("  %-30s : ₹ %,15.2f%n", "DR Total Amount (Money OUT)", msg.getTotalDrAmount());
		System.out.println();
		System.out.printf("  %-30s : %d%n", "CR Count (Credit)", msg.getCrCount());
		System.out.printf("  %-30s : ₹ %,15.2f%n", "CR Total Amount (Money IN)", msg.getTotalCrAmount());
		System.out.println(line);

		// ── Netting ──────────────────────────────────────────────────────
		System.out.println("  INTER-BANK NETTING");
		System.out.println(line);
		System.out.printf("  Gross %-6s → %-6s     : ₹ %,15.2f%n", msg.getFromBank(), msg.getToBank(),
				msg.getGrossFromAmount());
		System.out.printf("  Gross %-6s → %-6s     : ₹ %,15.2f%n", msg.getToBank(), msg.getFromBank(),
				msg.getGrossToAmount());
		System.out.println(line);

		// ── Net result ───────────────────────────────────────────────────
		BigDecimal net = msg.getNetPayableAmount();
		System.out.printf("  NET PAYABLE            : ₹ %,15.2f%n", net);
		System.out.printf("  NET PAYER              : %s%n", msg.getNetPayerBank());
		System.out.printf("  NET RECEIVER           : %s%n", msg.getNetReceiverBank());
		System.out.println(line);

		// ── Final instruction ────────────────────────────────────────────
		System.out.println("  SETTLEMENT INSTRUCTION");
		System.out.println(line);
		System.out.printf("  %s  MUST PAY  ₹ %,.2f  TO  %s%n", msg.getNetPayerBank(), msg.getNetPayableAmount(),
				msg.getNetReceiverBank());
		System.out.println("  SETTLEMENT STATUS : INITIATED");
		System.out.println(dline);
	}
}