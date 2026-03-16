package com.iispl.service;

import com.iispl.entity.SettlementMessage;
import java.time.LocalDate;
import java.util.List;

public interface SettlementSummaryService {
	SettlementMessage getSummaryByBatchId(String batchId);

	List<SettlementMessage> getAllSummaries();

	List<SettlementMessage> getSummariesByDate(LocalDate date);

	void printSummary(SettlementMessage msg);
}