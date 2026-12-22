package com.churnsense.service;

import com.churnsense.model.Customer;
import com.churnsense.repository.CustomerRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class DataImportExportService {

    private static final Logger log = LoggerFactory.getLogger(DataImportExportService.class);

    private final CustomerRepository customerRepository;
    private final ExplainabilityAndRetentionService explainabilityService;

    public DataImportExportService(CustomerRepository customerRepository,
                                  ExplainabilityAndRetentionService explainabilityService) {
        this.customerRepository = customerRepository;
        this.explainabilityService = explainabilityService;
    }

    /**
     * Parse CSV stream and import/update customer records.
     */
    @Transactional
    public ImportResult importCustomersFromCsv(InputStream inputStream) throws IOException {
        int imported = 0;
        int updated = 0;
        int failed = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build())) {

            List<Customer> batchToSave = new ArrayList<>();

            for (CSVRecord record : csvParser) {
                try {
                    String customerId = getField(record, "customerID", "id", "customer_id");
                    if (customerId == null || customerId.isEmpty()) {
                        customerId = "CS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    }

                    Optional<Customer> existingOpt = customerRepository.findByCustomerId(customerId);
                    Customer c = existingOpt.orElseGet(Customer::new);
                    boolean isUpdate = existingOpt.isPresent();

                    c.setCustomerId(customerId);
                    c.setCustomerName(getField(record, "customerName", "name", "customer_name", "FullName"));
                    if (c.getCustomerName() == null || c.getCustomerName().isEmpty()) {
                        c.setCustomerName("Client " + customerId);
                    }

                    c.setGender(getField(record, "gender", "Sex"));
                    if (c.getGender() == null) c.setGender("Female");

                    String senior = getField(record, "SeniorCitizen", "senior_citizen");
                    c.setSeniorCitizen("1".equals(senior) || "Yes".equalsIgnoreCase(senior) ? "Yes" : "No");

                    c.setPartner(defaultIfNull(getField(record, "Partner"), "No"));
                    c.setDependents(defaultIfNull(getField(record, "Dependents"), "No"));

                    String tenureStr = getField(record, "tenure", "TenureMonths", "duration");
                    c.setTenure(tenureStr != null ? Integer.parseInt(tenureStr.trim()) : 12);

                    c.setPhoneService(defaultIfNull(getField(record, "PhoneService"), "Yes"));
                    c.setMultipleLines(defaultIfNull(getField(record, "MultipleLines"), "No"));
                    c.setInternetService(defaultIfNull(getField(record, "InternetService"), "Fiber optic"));
                    c.setOnlineSecurity(defaultIfNull(getField(record, "OnlineSecurity"), "No"));
                    c.setOnlineBackup(defaultIfNull(getField(record, "OnlineBackup"), "No"));
                    c.setDeviceProtection(defaultIfNull(getField(record, "DeviceProtection"), "No"));
                    c.setTechSupport(defaultIfNull(getField(record, "TechSupport"), "No"));
                    c.setStreamingTV(defaultIfNull(getField(record, "StreamingTV"), "No"));
                    c.setStreamingMovies(defaultIfNull(getField(record, "StreamingMovies"), "No"));

                    c.setContract(defaultIfNull(getField(record, "Contract"), "Month-to-month"));
                    c.setPaperlessBilling(defaultIfNull(getField(record, "PaperlessBilling"), "Yes"));
                    c.setPaymentMethod(defaultIfNull(getField(record, "PaymentMethod"), "Electronic check"));

                    String mcStr = getField(record, "MonthlyCharges", "monthly_charges");
                    c.setMonthlyCharges(mcStr != null && !mcStr.isEmpty() ? Double.parseDouble(mcStr.trim()) : 65.0);

                    String tcStr = getField(record, "TotalCharges", "total_charges");
                    if (tcStr != null && !tcStr.trim().isEmpty() && !" ".equals(tcStr.trim())) {
                        c.setTotalCharges(Double.parseDouble(tcStr.trim()));
                    } else {
                        c.setTotalCharges(Math.round(c.getMonthlyCharges() * c.getTenure() * 100.0) / 100.0);
                    }

                    String compStr = getField(record, "complaints", "Complaints", "support_complaints");
                    if (compStr != null && !compStr.isEmpty()) {
                        c.setComplaints(Integer.parseInt(compStr.trim()));
                    } else {
                        String ch = getField(record, "Churn", "churn");
                        if ("Yes".equalsIgnoreCase(ch)) {
                            c.setComplaints((int) (Math.random() * 3) + 1);
                        } else {
                            c.setComplaints((int) (Math.random() * 1.3));
                        }
                    }

                    c.setChurn(defaultIfNull(getField(record, "Churn", "churn"), "No"));

                    // Pure Java rule evaluation
                    explainabilityService.assessCustomerRiskAndRetention(c);

                    batchToSave.add(c);
                    if (isUpdate) updated++; else imported++;

                } catch (Exception recEx) {
                    failed++;
                    if (errors.size() < 10) {
                        errors.add("Row " + record.getRecordNumber() + ": " + recEx.getMessage());
                    }
                }
            }

            customerRepository.saveAll(batchToSave);
        }

        return new ImportResult(imported, updated, failed, errors);
    }

    /**
     * Export all customers to CSV format.
     */
    public byte[] exportCustomersToCsv() throws IOException {
        List<Customer> list = customerRepository.findAll();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8), CSVFormat.DEFAULT
                .builder()
                .setHeader("CustomerID", "CustomerName", "Gender", "SeniorCitizen", "Partner", "Dependents",
                           "Tenure", "PhoneService", "MultipleLines", "InternetService", "OnlineSecurity",
                           "OnlineBackup", "DeviceProtection", "TechSupport", "StreamingTV", "StreamingMovies",
                           "Contract", "PaperlessBilling", "PaymentMethod", "MonthlyCharges", "TotalCharges",
                           "Complaints", "HistoricalChurn", "RiskScore", "RiskCategory",
                           "ContributingRiskFactors", "RetentionStrategy")
                .build())) {

            for (Customer c : list) {
                printer.printRecord(
                        c.getCustomerId(),
                        c.getCustomerName(),
                        c.getGender(),
                        c.getSeniorCitizen(),
                        c.getPartner(),
                        c.getDependents(),
                        c.getTenure(),
                        c.getPhoneService(),
                        c.getMultipleLines(),
                        c.getInternetService(),
                        c.getOnlineSecurity(),
                        c.getOnlineBackup(),
                        c.getDeviceProtection(),
                        c.getTechSupport(),
                        c.getStreamingTV(),
                        c.getStreamingMovies(),
                        c.getContract(),
                        c.getPaperlessBilling(),
                        c.getPaymentMethod(),
                        c.getMonthlyCharges(),
                        c.getTotalCharges(),
                        c.getComplaints(),
                        c.getChurn(),
                        c.getRiskScore(),
                        c.getRiskLevel() != null ? c.getRiskLevel().name() : "",
                        c.getRiskFactors(),
                        c.getRetentionRecommendation()
                );
            }
        }

        return out.toByteArray();
    }

    /**
     * Generates and seeds realistic customer sample data evaluated with the Java Rule Engine.
     */
    @Transactional
    public int seedSampleTelcoData(int count) {
        String[] firstNames = {"James", "Mary", "Robert", "Patricia", "John", "Jennifer", "Michael", "Linda",
                               "William", "Elizabeth", "David", "Barbara", "Richard", "Susan", "Joseph", "Jessica",
                               "Thomas", "Sarah", "Charles", "Karen", "Christopher", "Nancy", "Daniel", "Lisa",
                               "Matthew", "Betty", "Anthony", "Margaret", "Mark", "Sandra", "Donald", "Ashley"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
                              "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas",
                              "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson", "White", "Harris"};

        String[] contracts = {"Month-to-month", "One year", "Two year"};
        String[] internet = {"DSL", "Fiber optic", "No"};
        String[] payments = {"Electronic check", "Mailed check", "Bank transfer (automatic)", "Credit card (automatic)"};

        Random rand = new Random(101);
        List<Customer> list = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            Customer c = new Customer();
            c.setCustomerId(String.format("TELCO-%05d", i));
            String fn = firstNames[rand.nextInt(firstNames.length)];
            String ln = lastNames[rand.nextInt(lastNames.length)];
            c.setCustomerName(fn + " " + ln);

            c.setGender(rand.nextBoolean() ? "Male" : "Female");
            c.setSeniorCitizen(rand.nextDouble() < 0.16 ? "Yes" : "No");
            c.setPartner(rand.nextBoolean() ? "Yes" : "No");
            c.setDependents(rand.nextDouble() < 0.30 ? "Yes" : "No");

            double rContract = rand.nextDouble();
            String contract;
            if (rContract < 0.55) {
                contract = "Month-to-month";
                c.setTenure(rand.nextInt(30) + 1);
            } else if (rContract < 0.76) {
                contract = "One year";
                c.setTenure(rand.nextInt(40) + 12);
            } else {
                contract = "Two year";
                c.setTenure(rand.nextInt(48) + 24);
            }
            c.setContract(contract);

            c.setPhoneService(rand.nextDouble() < 0.90 ? "Yes" : "No");
            c.setMultipleLines(c.getPhoneService().equals("Yes") ? (rand.nextBoolean() ? "Yes" : "No") : "No phone service");

            double rNet = rand.nextDouble();
            String net = rNet < 0.44 ? "Fiber optic" : (rNet < 0.78 ? "DSL" : "No");
            c.setInternetService(net);

            if ("No".equals(net)) {
                c.setOnlineSecurity("No internet service");
                c.setOnlineBackup("No internet service");
                c.setDeviceProtection("No internet service");
                c.setTechSupport("No internet service");
                c.setStreamingTV("No internet service");
                c.setStreamingMovies("No internet service");
                c.setMonthlyCharges(Math.round((18.0 + rand.nextDouble() * 10.0) * 100.0) / 100.0);
            } else if ("Fiber optic".equals(net)) {
                c.setOnlineSecurity(rand.nextDouble() < 0.28 ? "Yes" : "No");
                c.setOnlineBackup(rand.nextDouble() < 0.40 ? "Yes" : "No");
                c.setDeviceProtection(rand.nextDouble() < 0.42 ? "Yes" : "No");
                c.setTechSupport(rand.nextDouble() < 0.29 ? "Yes" : "No");
                c.setStreamingTV(rand.nextDouble() < 0.55 ? "Yes" : "No");
                c.setStreamingMovies(rand.nextDouble() < 0.53 ? "Yes" : "No");
                c.setMonthlyCharges(Math.round((70.0 + rand.nextDouble() * 45.0) * 100.0) / 100.0);
            } else { // DSL
                c.setOnlineSecurity(rand.nextDouble() < 0.36 ? "Yes" : "No");
                c.setOnlineBackup(rand.nextDouble() < 0.37 ? "Yes" : "No");
                c.setDeviceProtection(rand.nextDouble() < 0.36 ? "Yes" : "No");
                c.setTechSupport(rand.nextDouble() < 0.37 ? "Yes" : "No");
                c.setStreamingTV(rand.nextDouble() < 0.32 ? "Yes" : "No");
                c.setStreamingMovies(rand.nextDouble() < 0.33 ? "Yes" : "No");
                c.setMonthlyCharges(Math.round((45.0 + rand.nextDouble() * 30.0) * 100.0) / 100.0);
            }

            c.setPaperlessBilling(rand.nextDouble() < 0.60 ? "Yes" : "No");
            
            if ("Month-to-month".equals(contract)) {
                c.setPaymentMethod(rand.nextDouble() < 0.60 ? "Electronic check" : payments[rand.nextInt(payments.length)]);
            } else {
                c.setPaymentMethod(rand.nextDouble() < 0.70 ? (rand.nextBoolean() ? "Bank transfer (automatic)" : "Credit card (automatic)") : "Mailed check");
            }

            c.setTotalCharges(Math.round(c.getMonthlyCharges() * c.getTenure() * 100.0) / 100.0);

            // Realistic complaint frequency
            int comp;
            if ("Month-to-month".equals(contract) && rand.nextDouble() < 0.60) {
                comp = rand.nextInt(4) + 1;
            } else {
                comp = rand.nextDouble() < 0.20 ? 1 : 0;
            }
            c.setComplaints(comp);

            // Historical churn ground truth
            boolean isChurn = ("Month-to-month".equals(contract) && (comp >= 2 || c.getTenure() < 6));
            c.setChurn(isChurn ? "Yes" : "No");

            // Evaluate customer risk using Java Rule Engine
            explainabilityService.assessCustomerRiskAndRetention(c);

            list.add(c);
        }

        customerRepository.saveAll(list);
        return list.size();
    }

    private String getField(CSVRecord record, String... headerAliases) {
        for (String alias : headerAliases) {
            if (record.isMapped(alias)) {
                String val = record.get(alias);
                if (val != null && !val.trim().isEmpty()) {
                    return val.trim();
                }
            }
        }
        return null;
    }

    private String defaultIfNull(String val, String def) {
        return (val == null || val.trim().isEmpty()) ? def : val.trim();
    }

    public static class ImportResult {
        private final int importedCount;
        private final int updatedCount;
        private final int failedCount;
        private final List<String> errorMessages;

        public ImportResult(int importedCount, int updatedCount, int failedCount, List<String> errorMessages) {
            this.importedCount = importedCount;
            this.updatedCount = updatedCount;
            this.failedCount = failedCount;
            this.errorMessages = errorMessages;
        }

        public int getImportedCount() { return importedCount; }
        public int getUpdatedCount() { return updatedCount; }
        public int getFailedCount() { return failedCount; }
        public List<String> getErrorMessages() { return errorMessages; }
    }
}
