package com.example.library.repository;

import com.example.library.Model.entity.BorrowingTransaction;
import com.example.library.Model.enums.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface TransactionRepository extends JpaRepository<BorrowingTransaction , Long> {

    long countByClient_ClientIdAndStatus(Long clientId, BorrowStatus status);

}
