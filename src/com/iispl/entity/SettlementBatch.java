package com.iispl.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class SettlementBatch {

	private final String batchId;
	private final LocalDate settlementDate;
	private final String fromBank;
	private final String toBank;
	private final List<Transaction> transactions;

	// Netting fields
	private final BigDecimal grossFromAmount; // fromBank → toBank total
	private final BigDecimal grossToAmount; // toBank → fromBank total
	private final BigDecimal netPayableAmount; // after netting
	private final String netPayerBank;
	private final String netReceiverBank;

	public SettlementBatch(String batchId, LocalDate settlementDate, String fromBank, String toBank,
			List<Transaction> transactions, BigDecimal grossFromAmount, BigDecimal grossToAmount,
			BigDecimal netPayableAmount, String netPayerBank, String netReceiverBank) {
		this.batchId = Objects.requireNonNull(batchId);
		this.settlementDate = Objects.requireNonNull(settlementDate);
		this.fromBank = Objects.requireNonNull(fromBank);
		this.toBank = Objects.requireNonNull(toBank);
		this.transactions = List.copyOf(Objects.requireNonNull(transactions));
		this.grossFromAmount = grossFromAmount;
		this.grossToAmount = grossToAmount;
		this.netPayableAmount = netPayableAmount;
		this.netPayerBank = netPayerBank;
		this.netReceiverBank = netReceiverBank;
	}

	public String getBatchId() {
		return batchId;
	}

	public LocalDate getSettlementDate() {
		return settlementDate;
	}

	public String getFromBank() {
		return fromBank;
	}

	public String getToBank() {
		return toBank;
	}

	public List<Transaction> getTransactions() {
		return transactions;
	}

	public int getRecordCount() {
		return transactions.size();
	}

	public BigDecimal getGrossFromAmount() {
		return grossFromAmount;
	}

	public BigDecimal getGrossToAmount() {
		return grossToAmount;
	}

	public BigDecimal getNetPayableAmount() {
		return netPayableAmount;
	}

	public String getNetPayerBank() {
		return netPayerBank;
	}

	public String getNetReceiverBank() {
		return netReceiverBank;
	}
}