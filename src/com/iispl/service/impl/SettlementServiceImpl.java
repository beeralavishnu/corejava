package com.iispl.service.impl;

import com.iispl.dao.SettlementBatchDAO;
import com.iispl.dao.SettlementMessageDAO;
import com.iispl.dao.TransactionDAO;
import com.iispl.dao.impl.SettlementBatchDAOImpl;
import com.iispl.dao.impl.SettlementMessageDAOImpl;
import com.iispl.dao.impl.TransactionDAOImpl;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.SettlementMessage;
import com.iispl.entity.Transaction;
import com.iispl.exceptions.ServiceException;
import com.iispl.service.SettlementService;
import com.iispl.utility.IdGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SettlementServiceImpl implements SettlementService {

    private final TransactionDAO      txnDAO  = new TransactionDAOImpl();
    private final SettlementBatchDAO  batchDAO = new SettlementBatchDAOImpl();
    private final SettlementMessageDAO msgDAO  = new SettlementMessageDAOImpl();

    @Override
    public SettlementBatch createBatch(LocalDate settlementDate) {

        // 1. Fetch only SUCCESS transactions for this date not yet batched
        List<Transaction> txns = txnDAO.findByDate(settlementDate);
        if (txns.isEmpty())
            throw new ServiceException(
                    "No successful un-batched transactions found for: "
                    + settlementDate);

        // 2. Determine bank pair from first transaction
        String bankA = txns.get(0).getFromBank();
        String bankB = txns.get(0).getToBank();

        // 3. Netting calculation
        BigDecimal grossAtoB = BigDecimal.ZERO;   // bankA → bankB
        BigDecimal grossBtoA = BigDecimal.ZERO;   // bankB → bankA

        BigDecimal totalDr   = BigDecimal.ZERO;
        BigDecimal totalCr   = BigDecimal.ZERO;
        int drCount = 0, crCount = 0;
        int successCount = 0, failedCount = 0;

        for (Transaction t : txns) {
            // All fetched are SUCCESS (findByDate filters)
            successCount++;

            // DR/CR totals
            if (t.getDrCr() == Transaction.DrCr.DR) {
                totalDr = totalDr.add(t.getAmount());
                drCount++;
            } else {
                totalCr = totalCr.add(t.getAmount());
                crCount++;
            }

            // Gross direction
            if (t.getFromBank().equals(bankA)) {
                grossAtoB = grossAtoB.add(t.getAmount());
            } else {
                grossBtoA = grossBtoA.add(t.getAmount());
            }
        }

        // Also count failed transactions for message (not included in batch)
        List<Transaction> allTxns = txnDAO.findAll();
        for (Transaction t : allTxns) {
            if (t.getTxnDate().equals(settlementDate)
                    && t.getStatus() == Transaction.Status.FAILED) {
                failedCount++;
            }
        }

        // 4. Net position
        BigDecimal netPayable;
        String netPayer, netReceiver;

        if (grossAtoB.compareTo(grossBtoA) >= 0) {
            netPayable   = grossAtoB.subtract(grossBtoA);
            netPayer     = bankA;
            netReceiver  = bankB;
        } else {
            netPayable   = grossBtoA.subtract(grossAtoB);
            netPayer     = bankB;
            netReceiver  = bankA;
        }

        // 5. Build and save batch
        String batchId = IdGenerator.nextBatchId(settlementDate);
        SettlementBatch batch = new SettlementBatch(
                batchId, settlementDate, bankA, bankB, txns,
                grossAtoB, grossBtoA, netPayable, netPayer, netReceiver);
        batchDAO.save(batch);

        // 6. Build and save settlement message
        String msgRef = IdGenerator.nextMsgRef(settlementDate);
        SettlementMessage msg = new SettlementMessage(
                msgRef, batchId, settlementDate,
                bankA, bankB,
                successCount + failedCount,
                successCount, failedCount,
                totalDr, totalCr, drCount, crCount,
                grossAtoB, grossBtoA, netPayable,
                netPayer, netReceiver);
        msgDAO.save(msg);

        return batch;
    }

    @Override
    public List<SettlementBatch> getAllBatches()             { return batchDAO.findAll();          }

    @Override
    public SettlementBatch getBatchById(String batchId)     { return batchDAO.findById(batchId);  }

    @Override
    public SettlementMessage getMessageByBatchId(String batchId) {
        return msgDAO.findByBatchId(batchId);
    }
}