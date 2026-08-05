package org.example.iam_charity_backend.assets.service;

import org.example.iam_charity_backend.assets.entity.AcquisitionType;
import org.example.iam_charity_backend.assets.entity.AssetCondition;
import org.example.iam_charity_backend.assets.entity.AssetStatus;
import org.example.iam_charity_backend.assets.entity.DepreciationMethod;
import org.example.iam_charity_backend.assets.repository.AcquisitionTypeRepository;
import org.example.iam_charity_backend.assets.repository.AssetConditionRepository;
import org.example.iam_charity_backend.assets.repository.AssetStatusRepository;
import org.example.iam_charity_backend.assets.repository.DepreciationMethodRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AssetLookupSeeder implements CommandLineRunner {
    private final DepreciationMethodRepository depreciationMethodRepository;
    private final AssetStatusRepository assetStatusRepository;
    private final AssetConditionRepository assetConditionRepository;
    private final AcquisitionTypeRepository acquisitionTypeRepository;

    public AssetLookupSeeder(
            DepreciationMethodRepository depreciationMethodRepository,
            AssetStatusRepository assetStatusRepository,
            AssetConditionRepository assetConditionRepository,
            AcquisitionTypeRepository acquisitionTypeRepository
    ) {
        this.depreciationMethodRepository = depreciationMethodRepository;
        this.assetStatusRepository = assetStatusRepository;
        this.assetConditionRepository = assetConditionRepository;
        this.acquisitionTypeRepository = acquisitionTypeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDepreciationMethod("Straight Line", "Depreciation is charged equally over the useful life of the asset.");
        seedDepreciationMethod("No Depreciation", "Used for assets that are not depreciated, such as land.");

        seedStatus("In Service", "Asset is active and being used.");
        seedStatus("Under Maintenance", "Asset is temporarily under maintenance.");
        seedStatus("Out of Service", "Asset is not currently being used.");
        seedStatus("Disposed", "Asset has been disposed.");
        seedStatus("Written Off", "Asset has been written off.");

        seedCondition("Excellent", "Asset is in excellent condition.");
        seedCondition("Good", "Asset is in good condition.");
        seedCondition("Fair", "Asset is usable but shows wear.");
        seedCondition("Poor", "Asset needs attention or repair.");
        seedCondition("Damaged", "Asset is damaged.");

        seedAcquisitionType("Purchased", "Asset was purchased normally.");
        seedAcquisitionType("Opening Balance", "Asset existed before the system started.");
    }

    private void seedDepreciationMethod(String name, String description) {
        depreciationMethodRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            DepreciationMethod method = new DepreciationMethod();
            method.setName(name);
            method.setDescription(description);
            return depreciationMethodRepository.save(method);
        });
    }

    private void seedStatus(String name, String description) {
        assetStatusRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            AssetStatus status = new AssetStatus();
            status.setName(name);
            status.setDescription(description);
            return assetStatusRepository.save(status);
        });
    }

    private void seedCondition(String name, String description) {
        assetConditionRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            AssetCondition condition = new AssetCondition();
            condition.setName(name);
            condition.setDescription(description);
            return assetConditionRepository.save(condition);
        });
    }

    private void seedAcquisitionType(String name, String description) {
        acquisitionTypeRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            AcquisitionType type = new AcquisitionType();
            type.setName(name);
            type.setDescription(description);
            return acquisitionTypeRepository.save(type);
        });
    }
}
