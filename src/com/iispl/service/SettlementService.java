package com.iispl.service;

import com.iispl.entity.SettlementBatch;
import com.iispl.entity.SettlementMessage;
import java.time.LocalDate;
import java.util.List;

public interface SettlementService {
	SettlementBatch createBatch(LocalDate settlementDate);

	List<SettlementBatch> getAllBatches();

	SettlementBatch getBatchById(String batchId);

	SettlementMessage getMessageByBatchId(String batchId);
}