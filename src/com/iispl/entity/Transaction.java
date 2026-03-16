package com.iispl.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public final class Transaction {

	private final String txnId;
	private final String fromBank;
	private final String toBank;
	private final Channel channel;
	private final BigDecimal amount;
	private final LocalDate txnDate;
	private final LocalTime txnTime; // auto-generated — not given by user
	private final DrCr drCr;
	private final Status status;
	private final String batchId;

	public Transaction(String txnId, String fromBank, String toBank, Channel channel, BigDecimal amount,
			LocalDate txnDate, LocalTime txnTime, DrCr drCr, Status status, String batchId) {
		this.txnId = requireNonBlank(txnId, "txnId");
		this.fromBank = requireNonBlank(fromBank, "fromBank");
		this.toBank = requireNonBlank(toBank, "toBank");
		this.channel = Objects.requireNonNull(channel, "channel");
		this.amount = requirePositive(amount, "amount");
		this.txnDate = Objects.requireNonNull(txnDate, "txnDate");
		this.txnTime = Objects.requireNonNull(txnTime, "txnTime");
		this.drCr = Objects.requireNonNull(drCr, "drCr");
		this.status = Objects.requireNonNull(status, "status");
		this.batchId = batchId;
	}

	public String getTxnId() {
		return txnId;
	}

	public String getFromBank() {
		return fromBank;
	}

	public String getToBank() {
		return toBank;
	}

	public Channel getChannel() {
		return channel;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public LocalDate getTxnDate() {
		return txnDate;
	}

	public LocalTime getTxnTime() {
		return txnTime;
	}

	public DrCr getDrCr() {
		return drCr;
	}

	public Status getStatus() {
		return status;
	}

	public String getBatchId() {
		return batchId;
	}

	private static String requireNonBlank(String s, String field) {
		if (s == null || s.trim().isEmpty())
			throw new IllegalArgumentException(field + " must be non-blank");
		return s.trim();
	}

	private static BigDecimal requirePositive(BigDecimal v, String field) {
		Objects.requireNonNull(v, field);
		if (v.signum() <= 0)
			throw new IllegalArgumentException(field + " must be > 0");
		return v;
	}

	@Override
	public String toString() {
		return String.format(
				"Transaction{txnId='%s', from='%s', to='%s', "
						+ "channel=%s, amount=%s, date=%s, time=%s, drCr=%s, status=%s}",
				txnId, fromBank, toBank, channel, amount, txnDate, txnTime, drCr, status);
	}

	public enum Channel {
		ATM, UPI, POS, NETBANKING, NEFT, IMPS, RTGS, CARD, CASH
	}

	public enum DrCr {
		DR, CR
	}

	public enum Status {
		PENDING, SUCCESS, FAILED, REVERSED
	}
}