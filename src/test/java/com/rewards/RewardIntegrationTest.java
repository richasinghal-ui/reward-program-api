package com.rewards;

import com.rewards.entity.TransactionEntity;
import com.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RewardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;


    private TransactionEntity tx(int customerId, String customerName,
                                 double amount, LocalDateTime date) {
        TransactionEntity t = new TransactionEntity();
        t.setCustomerId(customerId);
        t.setCustomerName(customerName);
        t.setAmount(amount);
        t.setTransactionDate(date);
        return t;
    }
    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
    }
    @Test
    void getAllRewards_returnsAllCustomers() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        transactionRepository.save(tx(1, "Richa", 120.0, now.minusMonths(1)));
        transactionRepository.save(tx(2, "Gopal", 80.0, now.minusMonths(2)));

        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].customerId", containsInAnyOrder(1, 2)));
    }

    @Test
    void getAllRewards_emptyWhenNoTransactions() throws Exception {
        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
    @Test
    void getRewardByCustomerId_found() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        transactionRepository.save(tx(1, "Richa", 120.0, now.minusMonths(1)));
        mockMvc.perform(get("/api/rewards/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Richa"))
                .andExpect(jsonPath("$.last3MonthTotalRewardPoints").value(greaterThan(0)));
    }
    @Test
    void getRewardByCustomerId_notFound() throws Exception {
        mockMvc.perform(get("/api/rewards/999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Customer Not Found"))
                .andExpect(jsonPath("$.message").value(containsString("999")))
                .andExpect(jsonPath("$.timestamp").exists());
    }
    @Test
    void monthlyBreakdown_onlyLast3Months() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        transactionRepository.save(tx(20, "Richa", 120.0, now.minusMonths(1)));
        transactionRepository.save(tx(20, "Richa", 80.0, now.minusMonths(2)));
        // Old transaction – should NOT appear in last3MonthPoints
        transactionRepository.save(tx(20, "Richa", 200.0, now.minusMonths(6)));

        mockMvc.perform(get("/api/rewards/20").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.last3MonthPoints", aMapWithSize(2)))
                .andExpect(jsonPath("$.last3MonthTotalRewardPoints").value(120));
    }
    @Test
    void getReward_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/rewards/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
    }
}