package com.iispl.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class SettlementMessage {

	private final String msgRef;
	private final String batchId;
	private final LocalDate settlementDate;
	private final String fromBank;
	private final String toBank;

	// Transaction counts
	private final int totalTxnCount;
	private final int successTxnCount;
	private final int failedTxnCount;

	// DR / CR totals (only SUCCESS transactions)
	private final BigDecimal totalDrAmount;
	private final BigDecimal totalCrAmount;
	private final int drCount;
	private final int crCount;

	// Netting result
	private final BigDecimal grossFromAmount;
	private final BigDecimal grossToAmount;
	private final BigDecimal netPayableAmount;
	private final String netPayerBank;
	private final String netReceiverBank;

	public SettlementMessage(String msgRef, String batchId, LocalDate settlementDate, String fromBank, String toBank,
			int totalTxnCount, int successTxnCount, int failedTxnCount, BigDecimal totalDrAmount,
			BigDecimal totalCrAmount, int drCount, int crCount, BigDecimal grossFromAmount, BigDecimal grossToAmount,
			BigDecimal netPayableAmount, String netPayerBank, String netReceiverBank) {
		this.msgRef = msgRef;
		this.batchId = batchId;
		this.settlementDate = settlementDate;
		this.fromBank = fromBank;
		this.toBank = toBank;
		this.totalTxnCount = totalTxnCount;
		this.successTxnCount = successTxnCount;
		this.failedTxnCount = failedTxnCount;
		this.totalDrAmount = totalDrAmount;
		this.totalCrAmount = totalCrAmount;
		this.drCount = drCount;
		this.crCount = crCount;
		this.grossFromAmount = grossFromAmount;
		this.grossToAmount = grossToAmount;
		this.netPayableAmount = netPayableAmount;
		this.netPayerBank = netPayerBank;
		this.netReceiverBank = netReceiverBank;
	}

	public String getMsgRef() {
		return msgRef;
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

	public int getTotalTxnCount() {
		return totalTxnCount;
	}

	public int getSuccessTxnCount() {
		return successTxnCount;
	}

	public int getFailedTxnCount() {
		return failedTxnCount;
	}

	public BigDecimal getTotalDrAmount() {
		return totalDrAmount;
	}

	public BigDecimal getTotalCrAmount() {
		return totalCrAmount;
	}

	public int getDrCount() {
		return drCount;
	}

	public int getCrCount() {
		return crCount;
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