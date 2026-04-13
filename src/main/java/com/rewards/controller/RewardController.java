package com.rewards.controller;

import com.rewards.model.RewardResponse;
import com.rewards.service.RewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Rest controller exposing rest endpoints for reward program
 * Endpoints:
 * GET /api/rewards
 * GET /api/rewards/{customerId}
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RewardController {
    private final RewardService rewardService;

    //Returns reward point summary for all customers
    @GetMapping("/rewards")
    public List<RewardResponse> getRewards(){
        return rewardService.getAllRewards();
    }

    //Returns the reward point summary for single customer
    @GetMapping("/rewards/{customerId}")
    public RewardResponse getRewardsForCustomer(@PathVariable int customerId) {
        return rewardService.getRewardsForCustomer(customerId);
    }
}