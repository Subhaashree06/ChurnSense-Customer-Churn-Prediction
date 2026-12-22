package com.churnsense.repository;

import com.churnsense.model.RetentionAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RetentionActionRepository extends JpaRepository<RetentionAction, Long> {
    List<RetentionAction> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    Optional<RetentionAction> findTopByCustomerIdOrderByCreatedAtDesc(String customerId);
    List<RetentionAction> findByStatusOrderByCreatedAtDesc(String status);
    long countByStatus(String status);
}
