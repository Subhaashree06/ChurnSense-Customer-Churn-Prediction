package com.churnsense.repository;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerId(String customerId);

    boolean existsByCustomerId(String customerId);

    List<Customer> findByRiskLevel(RiskLevel riskLevel);

    List<Customer> findByChurn(String churn);

    @Query("SELECT c FROM Customer c WHERE " +
           "(:query IS NULL OR LOWER(c.customerId) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(c.customerName) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:riskLevel IS NULL OR c.riskLevel = :riskLevel) AND " +
           "(:contract IS NULL OR c.contract = :contract) AND " +
           "(:churn IS NULL OR c.churn = :churn)")
    Page<Customer> searchCustomers(@Param("query") String query,
                                  @Param("riskLevel") RiskLevel riskLevel,
                                  @Param("contract") String contract,
                                  @Param("churn") String churn,
                                  Pageable pageable);

    long countByChurn(String churn);

    long countByRiskLevel(RiskLevel riskLevel);

    @Query("SELECT AVG(c.monthlyCharges) FROM Customer c")
    Double getAverageMonthlyCharges();

    @Query("SELECT AVG(c.tenure) FROM Customer c")
    Double getAverageTenure();

    @Query("SELECT AVG(c.riskScore) FROM Customer c WHERE c.riskScore IS NOT NULL")
    Double getAverageRiskScore();

    @Query("SELECT c.contract, COUNT(c), SUM(CASE WHEN c.churn = 'Yes' THEN 1 ELSE 0 END) FROM Customer c GROUP BY c.contract")
    List<Object[]> getChurnByContract();

    @Query("SELECT c.internetService, COUNT(c), SUM(CASE WHEN c.churn = 'Yes' THEN 1 ELSE 0 END) FROM Customer c GROUP BY c.internetService")
    List<Object[]> getChurnByInternetService();

    @Query("SELECT c.paymentMethod, COUNT(c), SUM(CASE WHEN c.churn = 'Yes' THEN 1 ELSE 0 END) FROM Customer c GROUP BY c.paymentMethod")
    List<Object[]> getChurnByPaymentMethod();

    @Query("SELECT c.complaints, COUNT(c), SUM(CASE WHEN c.churn = 'Yes' THEN 1 ELSE 0 END) FROM Customer c GROUP BY c.complaints ORDER BY c.complaints ASC")
    List<Object[]> getChurnByComplaints();

    @Query("SELECT CASE " +
           "  WHEN c.tenure <= 12 THEN '0-12 Months' " +
           "  WHEN c.tenure <= 24 THEN '13-24 Months' " +
           "  WHEN c.tenure <= 48 THEN '25-48 Months' " +
           "  ELSE '49+ Months' END AS cohort, " +
           "COUNT(c), " +
           "SUM(CASE WHEN c.churn = 'Yes' THEN 1 ELSE 0 END) " +
           "FROM Customer c GROUP BY " +
           "CASE " +
           "  WHEN c.tenure <= 12 THEN '0-12 Months' " +
           "  WHEN c.tenure <= 24 THEN '13-24 Months' " +
           "  WHEN c.tenure <= 48 THEN '25-48 Months' " +
           "  ELSE '49+ Months' END")
    List<Object[]> getChurnByTenureCohort();

    @Query("SELECT c FROM Customer c WHERE c.riskLevel = com.churnsense.model.RiskLevel.HIGH ORDER BY c.riskScore DESC")
    List<Customer> findTopHighRiskCustomers(Pageable pageable);
}
