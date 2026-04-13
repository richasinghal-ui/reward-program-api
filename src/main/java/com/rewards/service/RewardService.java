package com.rewards.service;

import com.rewards.model.RewardResponse;

import java.util.List;

public interface RewardService {

    /**
     * Fetch all rewards available in the system.
     * @return list of rewards
     */
    List<RewardResponse> getAllRewards();

    /**
     * Fetch rewards specific to a given customer.
     * @param customerId the unique identifier of the customer
     * @return reward details for that customer
     */
    RewardResponse getRewardsForCustomer(int customerId);
}