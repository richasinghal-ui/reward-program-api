package com.rewards.service;

import com.rewards.entity.TransactionEntity;
import com.rewards.exception.CustomerNotFoundException;
import com.rewards.model.RewardResponse;
import com.rewards.repository.TransactionRepository;
import com.rewards.service.impl.RewardServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class RewardServiceTests {

	@Mock
	private TransactionRepository transactionRepo;
	@InjectMocks
	private RewardServiceImpl rewardService;

	//helper
	private TransactionEntity tx(int customerId, String name,
								 double amount, LocalDateTime date) {
		TransactionEntity t = new TransactionEntity();
		t.setCustomerId(customerId);
		t.setCustomerName(name);
		t.setAmount(amount);
		t.setTransactionDate(date);
		return t;
	}

	//Test Reward point calculations
	@ParameterizedTest
	@CsvSource({
			"0.0, 0",
			"49.99, 0",
			"50.0, 0",
			"50.01, 0", // fractional – typically floor, so 0
			"75.0, 25", // (75-50)*1
			"99.99, 49", // floor: (99-50)*1
			"100.0, 50", // (100-50)*1
			"100.01,50", // floor of fractional
			"120.0, 90", // (100-50)*1 + (120-100)*2
			"200.0, 250", // (100-50)*1 + (200-100)*2
			"150.0, 150", // (100-50)*1 + (150-100)*2 = 50+100
	})
	void calculatePoints_rewardPoints(double amount, int expectedPoints) {
		assertThat(rewardService.calculatePoints(amount)).isEqualTo(expectedPoints);
	}

	//Test Get all rewards
	@Test
	void noTransactions_returnEmptyList(){
		when(transactionRepo.findAll()).thenReturn(Collections.emptyList());
		List<RewardResponse> result = rewardService.getAllRewards();
		assertThat(result).isEmpty();
	}
	@Test
	void getAllRewards_groupsTransactionsByCustomer() {
		LocalDateTime now = LocalDateTime.now();
		when(transactionRepo.findAll()).thenReturn(List.of(
				tx(1, "Richa", 120.0, now),
				tx(1,"Richa",130.0,now.minusMonths(1)),
				tx(2, "Gopal", 110.0, now))
		);

		assertThat(rewardService.getAllRewards()).hasSize(2);
	}

	@Test
	void getAllRewards_transactionsOlderThan3Months() {
		when(transactionRepo.findAll()).thenReturn(List.of(
				tx(1, "Richa", 120.0,LocalDateTime.now().minusMonths(4))));

		RewardResponse response = rewardService.getAllRewards().get(0);

		assertThat(response.getLast3MonthPoints()).isEmpty();
		assertThat(response.getLast3MonthTotalRewardPoints()).isEqualTo(0);
	}

	//Test get rewards for single customer
	@Test
	void getRewardsForCustomer_whenCustomerNotFound_throwsException() {
		when(transactionRepo.findByCustomerId(99)).thenReturn(List.of());

		assertThrows(CustomerNotFoundException.class,
				() -> rewardService.getRewardsForCustomer(99));
	}
	@Test
	void getRewardsForCustomer_validCustomer_returnsCorrectTotals() {
		when(transactionRepo.findByCustomerId(1)).thenReturn(List.of(
				tx(1, "Richa", 120.0, LocalDateTime.now().minusMonths(2)),  // 90 pts
				tx(1, "Richa", 200.0, LocalDateTime.now().minusMonths(1)),  // 250 pts
				tx(1, "Richa", 315.0, LocalDateTime.now())                  // 480 pts
		));

		RewardResponse response = rewardService.getRewardsForCustomer(1);

		assertThat(response.getCustomerName()).isEqualTo("Richa");
		assertThat(response.getLast3MonthTotalRewardPoints()).isEqualTo(820); // 90+250+480
	}
	@Test
	void singleTransaction120_returns90Points() {
		when(transactionRepo.findByCustomerId(1))
				.thenReturn(List.of(tx(1, "Richa", 120.0, LocalDateTime.now().minusMonths(1))));

		RewardResponse response = rewardService.getRewardsForCustomer(1);

		assertThat(response.getLast3MonthTotalRewardPoints()).isEqualTo(90);
	}
	@Test
	void singleTransaction75_returns25Points() {
		when(transactionRepo.findByCustomerId(1))
				.thenReturn(List.of(tx(1, "Richa", 75.0, LocalDateTime.now().minusMonths(1))));

		RewardResponse response = rewardService.getRewardsForCustomer(1);

		assertThat(response.getLast3MonthTotalRewardPoints()).isEqualTo(25);
	}
	@Test
	void multipleTransactions_cumulativeTotal() {
		LocalDateTime now = LocalDateTime.now();
		// 120 → 90 pts, 75 → 25 pts, 200 → 250 pts
		when(transactionRepo.findByCustomerId(1)).thenReturn(List.of(
				tx(1, "Richa", 120.0, now),
				tx(1, "Richa", 75.0, now.minusMonths(1)),
				tx(1, "Richa", 200.0, now.minusMonths(2))
		));

		RewardResponse response = rewardService.getRewardsForCustomer(1);

		assertThat(response.getLast3MonthTotalRewardPoints()).isEqualTo(365); // 90+25+250
	}
	@Test
	void repositoryCalledOnce() {
		when(transactionRepo.findByCustomerId(1))
				.thenReturn(List.of(tx(1, "Richa", 120.0, LocalDateTime.now().minusMonths(1))));

		rewardService.getRewardsForCustomer(1);

		verify(transactionRepo, times(1)).findByCustomerId(1);
		verifyNoMoreInteractions(transactionRepo);
	}
}
