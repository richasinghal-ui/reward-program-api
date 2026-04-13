package com.rewards.service.impl;

import com.rewards.entity.TransactionEntity;
import com.rewards.exception.CustomerNotFoundException;
import com.rewards.model.RewardResponse;
import com.rewards.repository.TransactionRepository;
import com.rewards.service.RewardService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RewardServiceImpl implements RewardService {
    private final TransactionRepository transactionRepo;
    /**
     * Calculates reward points for a given transaction amount.
     *
     * @param amount the purchase amount
     * @return points earned
     */
    public int calculatePoints(double amount){
        int points = 0;
        if (amount>100){
            points = (int) ((amount-100)*2 +50);
        }else if(amount>50){
            points = (int) (amount-50);
        }
        return points;
    }
    /**
     * Returns reward summaries for all customers.
     *
     * @return list of RewardsSummary, one per customer
     */
    public List<RewardResponse> getAllRewards() {
        List<TransactionEntity> listOfTransaction = transactionRepo.findAll();
        Map<Integer, List<TransactionEntity>> byCustomer = listOfTransaction.stream()
                .collect(Collectors.groupingBy(TransactionEntity::getCustomerId));

        return byCustomer.values().stream()
                .map(txns -> {
                    int custId = txns.get(0).getCustomerId();
                    String customerName = txns.get(0).getCustomerName();
                    return getRewardsResponse(custId, txns, customerName);
                }).toList();
    }
    /**
     * Returns reward points per month and total for a specific customer.
     *
     * @param customerId the customer's ID
     * @return RewardsSummary with monthly breakdown and total
     */
    public RewardResponse getRewardsForCustomer(int customerId) {
        List<TransactionEntity> transactions = transactionRepo.findByCustomerId(customerId);
        if (transactions.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }

        String customerName = transactions.get(0).getCustomerName();

        return getRewardsResponse(customerId, transactions, customerName);
    }

    private RewardResponse getRewardsResponse(int customerId, List<TransactionEntity> transactions, String customerName) {
        Map<String, Integer> pointsPerMonth = new TreeMap<>();
        YearMonth cutOffMonth = YearMonth.now().minusMonths(2);
        for (TransactionEntity t : transactions) {
            LocalDate txnDate = t.getTransactionDate().toLocalDate();
            YearMonth txnMonth = YearMonth.from(txnDate);
            if(!txnMonth.isBefore(cutOffMonth)) {
                String month = txnMonth.toString();  // 2026-03
                pointsPerMonth.merge(month, calculatePoints(t.getAmount()), Integer::sum);
            }
        }

        int last3MonthTotal = pointsPerMonth.values().stream().mapToInt(Integer::intValue).sum();
        return new RewardResponse(customerId, customerName, pointsPerMonth, last3MonthTotal);
    }

}
