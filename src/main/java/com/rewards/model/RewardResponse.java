package com.rewards.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;
/** Reward response dto class */
@Data
@AllArgsConstructor
public class RewardResponse {
    private int customerId;
    private String customerName;
    private Map<String, Integer> last3MonthPoints;
    private int last3MonthTotalRewardPoints;
}
