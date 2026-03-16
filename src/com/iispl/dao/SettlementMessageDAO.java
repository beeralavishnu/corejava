package com.iispl.dao;

import com.iispl.entity.SettlementMessage;
import java.util.List;

public interface SettlementMessageDAO {
	
	void save(SettlementMessage msg);

	List<SettlementMessage> findAll();

	SettlementMessage findByBatchId(String batchId);
}