package com.iispl.dao;

import com.iispl.entity.SettlementBatch;
import java.util.List;

public interface SettlementBatchDAO {
	
	void save(SettlementBatch batch);

	List<SettlementBatch> findAll();

	SettlementBatch findById(String batchId);
}