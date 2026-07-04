package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.entity.CollateralStatus;
import org.example.iam_charity_backend.loans.entity.CollateralType;
import org.example.iam_charity_backend.loans.repository.CollateralStatusRepository;
import org.example.iam_charity_backend.loans.repository.CollateralTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class CollateralTypeStatusSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CollateralTypeStatusSeeder.class);

    private final CollateralTypeRepository collateralTypeRepository;
    private final CollateralStatusRepository collateralStatusRepository;

    public CollateralTypeStatusSeeder(
            CollateralTypeRepository collateralTypeRepository,
            CollateralStatusRepository collateralStatusRepository
    ) {
        this.collateralTypeRepository = collateralTypeRepository;
        this.collateralStatusRepository = collateralStatusRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCollateralTypes();
        seedCollateralStatuses();
    }

    private void seedCollateralTypes() {
        List<String> types = List.of(
                "Vehicle",
                "Land",
                "Building",
                "Machinery",
                "Equipment",
                "Gold",
                "Livestock",
                "Cash Deposit",
                "Other"
        );

        for (String typeName : types) {
            if (!collateralTypeRepository.existsByName(typeName)) {
                CollateralType type = new CollateralType();
                type.setName(typeName);
                type.setDescription(typeName + " collateral");
                collateralTypeRepository.save(type);
                log.info("Seeded collateral type: {}", typeName);
            }
        }
    }

    private void seedCollateralStatuses() {
        List<String> statuses = List.of(
                "PLEDGED",
                "WITH_BORROWER",
                "DEPOSITED_IN_BRANCH",
                "RETURNED",
                "REPOSSESSION_INITIATED",
                "REPOSSESSED",
                "UNDER_AUCTION",
                "SOLD",
                "LOST"
        );

        for (String statusName : statuses) {
            if (!collateralStatusRepository.existsByName(statusName)) {
                CollateralStatus status = new CollateralStatus();
                status.setName(statusName);
                status.setDescription(statusName.replace("_", " ").toLowerCase());
                collateralStatusRepository.save(status);
                log.info("Seeded collateral status: {}", statusName);
            }
        }
    }
}
