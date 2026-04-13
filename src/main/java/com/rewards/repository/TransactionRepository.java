package com.rewards.repository;

import com.rewards.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
//Repository for fetching transactions by customer.
public interface TransactionRepository extends JpaRepository<TransactionEntity,Integer> {
    List<TransactionEntity> findByCustomerId(Integer customerId);
}
