package com.rewards.controller;

import com.rewards.model.RewardResponse;
import com.rewards.service.RewardService;
import com.rewards.exception.CustomerNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RewardControllerTest {

    @Mock
    private RewardService rewardService;

    @InjectMocks
    private RewardController rewardController;
    private Map<String,Integer> monthlyPoints(int p1,int p2,int p3){
        YearMonth now = YearMonth.now();
        return Map.of(
                now.minusMonths(2).toString(), p1,
                now.minusMonths(1).toString(), p2,
                now.toString(), p3
        );
    }
    @Test
    void shouldReturnAllCustomerRewards() {
        YearMonth now = YearMonth.now();
        RewardResponse mockResponse = new RewardResponse(
                1,
                "Richa",
                monthlyPoints(25,380,90),
                495
        );
        when(rewardService.getAllRewards()).thenReturn(List.of(mockResponse));

        List<RewardResponse> result = rewardController.getRewards();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(1);
        assertThat(result.get(0).getCustomerName()).isEqualTo("Richa");
        assertThat(result.get(0).getLast3MonthPoints()).containsKeys(
                now.minusMonths(2).toString(),
                now.minusMonths(1).toString(),
                now.toString()
        );
    }

    @Test
    void shouldReturnSingleCustomerReward() {
        RewardResponse mockResponse = new RewardResponse(
                2,
                "Gopal",
                monthlyPoints(105,150,350),
                605
        );

        when(rewardService.getRewardsForCustomer(2)).thenReturn(mockResponse);

        RewardResponse result = rewardController.getRewardsForCustomer(2);

        assertThat(result.getCustomerId()).isEqualTo(2);
        assertThat(result.getCustomerName()).isEqualTo("Gopal");
        assertThat(result.getLast3MonthTotalRewardPoints()).isEqualTo(605);
    }

    @Test
    void shouldThrowExceptionForInvalidCustomer() {
        when(rewardService.getRewardsForCustomer(99))
                .thenThrow(new CustomerNotFoundException(99));

        assertThatThrownBy(() -> rewardController.getRewardsForCustomer(99))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer with ID 99 not found");
    }
}