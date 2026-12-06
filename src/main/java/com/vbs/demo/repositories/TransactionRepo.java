package com.vbs.demo.repositories;

import com.vbs.demo.models.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepo extends JpaRepository<Transactions, Integer> {

    List<Transactions> findAllByUserId(int id);

    List<Transactions> findTop10ByUserIdOrderByDateDescIdDesc(int id);

    // Get transactions between two dates for one customer
    List<Transactions> findAllByUserIdAndDateBetweenOrderByDateDescIdDesc(
            int userId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}