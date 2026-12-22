package com.churnsense.config;

import com.churnsense.repository.CustomerRepository;
import com.churnsense.service.DataImportExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CustomerRepository customerRepository;
    private final DataImportExportService dataImportExportService;

    public DataInitializer(CustomerRepository customerRepository,
                           DataImportExportService dataImportExportService) {
        this.customerRepository = customerRepository;
        this.dataImportExportService = dataImportExportService;
    }

    @Override
    public void run(String... args) {
        long count = customerRepository.count();
        if (count == 0) {
            log.info("No customer records detected. Initializing ChurnSense with 350 benchmark customer records using Java Rule Engine...");
            int seeded = dataImportExportService.seedSampleTelcoData(350);
            log.info("Successfully loaded and evaluated initial dataset with {} customer records.", seeded);
        } else {
            log.info("ChurnSense database contains {} customer records. Ready.", count);
        }
    }
}
