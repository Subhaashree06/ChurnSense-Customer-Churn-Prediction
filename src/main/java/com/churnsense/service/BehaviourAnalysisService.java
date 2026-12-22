package com.churnsense.service;

import com.churnsense.model.Customer;
import com.churnsense.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BehaviourAnalysisService {

    private final CustomerRepository customerRepository;

    public BehaviourAnalysisService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Analyse spending patterns across customers.
     */
    public SpendingAnalysis getSpendingAnalysis() {
        List<Customer> all = customerRepository.findAll();
        if (all.isEmpty()) {
            return new SpendingAnalysis(0.0, 0.0, 0.0, 0, 0, 0, Collections.emptyMap());
        }

        double totalMonthly = 0.0;
        double minMonthly = Double.MAX_VALUE;
        double maxMonthly = Double.MIN_VALUE;

        int lowSpenders = 0;   // < $35
        int mediumSpenders = 0;// $35 - $70
        int highSpenders = 0;  // > $70

        Map<String, Double> spendByTenure = new LinkedHashMap<>();
        Map<String, Integer> countByTenure = new LinkedHashMap<>();
        spendByTenure.put("0-12 M", 0.0);
        spendByTenure.put("13-24 M", 0.0);
        spendByTenure.put("25-48 M", 0.0);
        spendByTenure.put("49-72 M", 0.0);

        countByTenure.put("0-12 M", 0);
        countByTenure.put("13-24 M", 0);
        countByTenure.put("25-48 M", 0);
        countByTenure.put("49-72 M", 0);

        for (Customer c : all) {
            double mc = c.getMonthlyCharges() != null ? c.getMonthlyCharges() : 0.0;
            totalMonthly += mc;
            if (mc < minMonthly) minMonthly = mc;
            if (mc > maxMonthly) maxMonthly = mc;

            if (mc < 35.0) lowSpenders++;
            else if (mc <= 70.0) mediumSpenders++;
            else highSpenders++;

            int tenure = c.getTenure() != null ? c.getTenure() : 0;
            String band;
            if (tenure <= 12) band = "0-12 M";
            else if (tenure <= 24) band = "13-24 M";
            else if (tenure <= 48) band = "25-48 M";
            else band = "49-72 M";

            spendByTenure.put(band, spendByTenure.get(band) + mc);
            countByTenure.put(band, countByTenure.get(band) + 1);
        }

        Map<String, Double> avgSpendByTenure = new LinkedHashMap<>();
        for (String k : spendByTenure.keySet()) {
            int cnt = countByTenure.get(k);
            avgSpendByTenure.put(k, cnt > 0 ? Math.round((spendByTenure.get(k) / cnt) * 100.0) / 100.0 : 0.0);
        }

        double avgMonthly = Math.round((totalMonthly / all.size()) * 100.0) / 100.0;

        return new SpendingAnalysis(avgMonthly, minMonthly, maxMonthly, lowSpenders, mediumSpenders, highSpenders, avgSpendByTenure);
    }

    /**
     * Analyse subscription duration and complaints correlation with churn.
     */
    public SubscriptionAndComplaintsAnalysis getSubscriptionAndComplaintsAnalysis() {
        List<Object[]> churnByTenure = customerRepository.getChurnByTenureCohort();
        List<Object[]> churnByComplaints = customerRepository.getChurnByComplaints();

        List<CohortRate> tenureRates = new ArrayList<>();
        for (Object[] row : churnByTenure) {
            String cohort = (String) row[0];
            long total = ((Number) row[1]).longValue();
            long churned = ((Number) row[2]).longValue();
            double rate = total > 0 ? Math.round((churned * 100.0 / total) * 10.0) / 10.0 : 0.0;
            tenureRates.add(new CohortRate(cohort, total, churned, rate));
        }

        List<ComplaintRate> complaintRates = new ArrayList<>();
        for (Object[] row : churnByComplaints) {
            int comp = row[0] != null ? ((Number) row[0]).intValue() : 0;
            long total = ((Number) row[1]).longValue();
            long churned = ((Number) row[2]).longValue();
            double rate = total > 0 ? Math.round((churned * 100.0 / total) * 10.0) / 10.0 : 0.0;
            complaintRates.add(new ComplaintRate(comp + " Complaints", comp, total, churned, rate));
        }

        return new SubscriptionAndComplaintsAnalysis(tenureRates, complaintRates);
    }

    /**
     * Behaviour trends across contract, internet service, and payment method.
     */
    public BehaviourTrends getBehaviourTrends() {
        List<Object[]> contractData = customerRepository.getChurnByContract();
        List<Object[]> internetData = customerRepository.getChurnByInternetService();
        List<Object[]> paymentData = customerRepository.getChurnByPaymentMethod();

        List<TrendItem> contractTrends = mapToTrendItems(contractData);
        List<TrendItem> internetTrends = mapToTrendItems(internetData);
        List<TrendItem> paymentTrends = mapToTrendItems(paymentData);

        return new BehaviourTrends(contractTrends, internetTrends, paymentTrends);
    }

    private List<TrendItem> mapToTrendItems(List<Object[]> rows) {
        List<TrendItem> list = new ArrayList<>();
        for (Object[] r : rows) {
            String category = r[0] != null ? r[0].toString() : "Unknown";
            long total = ((Number) r[1]).longValue();
            long churned = ((Number) r[2]).longValue();
            long retained = total - churned;
            double churnRate = total > 0 ? Math.round((churned * 100.0 / total) * 10.0) / 10.0 : 0.0;
            list.add(new TrendItem(category, total, churned, retained, churnRate));
        }
        return list;
    }

    // DTOs
    public static class SpendingAnalysis {
        private final double avgMonthlySpend;
        private final double minMonthlySpend;
        private final double maxMonthlySpend;
        private final int lowSpenders;
        private final int mediumSpenders;
        private final int highSpenders;
        private final Map<String, Double> avgSpendByTenure;

        public SpendingAnalysis(double avgMonthlySpend, double minMonthlySpend, double maxMonthlySpend,
                                int lowSpenders, int mediumSpenders, int highSpenders, Map<String, Double> avgSpendByTenure) {
            this.avgMonthlySpend = avgMonthlySpend;
            this.minMonthlySpend = minMonthlySpend;
            this.maxMonthlySpend = maxMonthlySpend;
            this.lowSpenders = lowSpenders;
            this.mediumSpenders = mediumSpenders;
            this.highSpenders = highSpenders;
            this.avgSpendByTenure = avgSpendByTenure;
        }

        public double getAvgMonthlySpend() { return avgMonthlySpend; }
        public double getMinMonthlySpend() { return minMonthlySpend; }
        public double getMaxMonthlySpend() { return maxMonthlySpend; }
        public int getLowSpenders() { return lowSpenders; }
        public int getMediumSpenders() { return mediumSpenders; }
        public int getHighSpenders() { return highSpenders; }
        public Map<String, Double> getAvgSpendByTenure() { return avgSpendByTenure; }
    }

    public static class SubscriptionAndComplaintsAnalysis {
        private final List<CohortRate> tenureCohorts;
        private final List<ComplaintRate> complaintRates;

        public SubscriptionAndComplaintsAnalysis(List<CohortRate> tenureCohorts, List<ComplaintRate> complaintRates) {
            this.tenureCohorts = tenureCohorts;
            this.complaintRates = complaintRates;
        }

        public List<CohortRate> getTenureCohorts() { return tenureCohorts; }
        public List<ComplaintRate> getComplaintRates() { return complaintRates; }
    }

    public static class CohortRate {
        private final String cohort;
        private final long total;
        private final long churned;
        private final double churnRate;

        public CohortRate(String cohort, long total, long churned, double churnRate) {
            this.cohort = cohort;
            this.total = total;
            this.churned = churned;
            this.churnRate = churnRate;
        }

        public String getCohort() { return cohort; }
        public long getTotal() { return total; }
        public long getChurned() { return churned; }
        public double getChurnRate() { return churnRate; }
    }

    public static class ComplaintRate {
        private final String label;
        private final int complaintCount;
        private final long total;
        private final long churned;
        private final double churnRate;

        public ComplaintRate(String label, int complaintCount, long total, long churned, double churnRate) {
            this.label = label;
            this.complaintCount = complaintCount;
            this.total = total;
            this.churned = churned;
            this.churnRate = churnRate;
        }

        public String getLabel() { return label; }
        public int getComplaintCount() { return complaintCount; }
        public long getTotal() { return total; }
        public long getChurned() { return churned; }
        public double getChurnRate() { return churnRate; }
    }

    public static class BehaviourTrends {
        private final List<TrendItem> contractTrends;
        private final List<TrendItem> internetTrends;
        private final List<TrendItem> paymentTrends;

        public BehaviourTrends(List<TrendItem> contractTrends, List<TrendItem> internetTrends, List<TrendItem> paymentTrends) {
            this.contractTrends = contractTrends;
            this.internetTrends = internetTrends;
            this.paymentTrends = paymentTrends;
        }

        public List<TrendItem> getContractTrends() { return contractTrends; }
        public List<TrendItem> getInternetTrends() { return internetTrends; }
        public List<TrendItem> getPaymentTrends() { return paymentTrends; }
    }

    public static class TrendItem {
        private final String category;
        private final long total;
        private final long churned;
        private final long retained;
        private final double churnRate;

        public TrendItem(String category, long total, long churned, long retained, double churnRate) {
            this.category = category;
            this.total = total;
            this.churned = churned;
            this.retained = retained;
            this.churnRate = churnRate;
        }

        public String getCategory() { return category; }
        public long getTotal() { return total; }
        public long getChurned() { return churned; }
        public long getRetained() { return retained; }
        public double getChurnRate() { return churnRate; }
    }
}
