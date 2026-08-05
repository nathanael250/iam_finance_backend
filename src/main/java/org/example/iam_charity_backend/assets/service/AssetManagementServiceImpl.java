package org.example.iam_charity_backend.assets.service;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.service.AccountingPostingService;
import org.example.iam_charity_backend.assets.dto.request.*;
import org.example.iam_charity_backend.assets.dto.response.*;
import org.example.iam_charity_backend.assets.entity.*;
import org.example.iam_charity_backend.assets.entity.AssetAttachment.AttachmentType;
import org.example.iam_charity_backend.assets.mapper.AssetMapper;
import org.example.iam_charity_backend.assets.repository.*;
import org.example.iam_charity_backend.bank_accounts.entity.BankAccount;
import org.example.iam_charity_backend.bank_accounts.repository.BankAccountRepository;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.expenses.repository.VendorRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AssetManagementServiceImpl implements AssetManagementService {
    private static final int SCALE = 2;
    private static final String DEFAULT_COMPANY = ChartOfAccount.DEFAULT_COMPANY_NAME;
    private static final String DEFAULT_DEPRECIATION_EXPENSE_CODE = "5130";
    private static final String DEFAULT_DISPOSAL_GAIN_LOSS_CODE = "5150";
    private static final String GAIN_ON_ASSET_DISPOSAL_CODE = "4520";
    private static final String LOSS_ON_ASSET_DISPOSAL_CODE = "5150";

    private final AssetTypeRepository assetTypeRepository;
    private final AssetSubtypeRepository assetSubtypeRepository;
    private final AssetCategoryRepository assetCategoryRepository;
    private final DepreciationMethodRepository depreciationMethodRepository;
    private final AssetStatusRepository assetStatusRepository;
    private final AssetConditionRepository assetConditionRepository;
    private final AcquisitionTypeRepository acquisitionTypeRepository;
    private final AssetRepository assetRepository;
    private final AssetDepreciationScheduleRepository depreciationScheduleRepository;
    private final AssetDepreciationHistoryRepository depreciationRepository;
    private final AssetDisposalRepository disposalRepository;
    private final AssetDisposalTypeRepository disposalTypeRepository;
    private final AssetAttachmentRepository attachmentRepository;
    private final AssetVerificationRepository verificationRepository;
    private final AssetTransferRepository transferRepository;
    private final AssetMaintenanceRepository maintenanceRepository;
    private final BankAccountRepository bankAccountRepository;
    private final BranchRepository branchRepository;
    private final VendorRepository vendorRepository;
    private final ChartOfAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final AccountingPostingService accountingPostingService;
    private final AssetMapper mapper;

    public AssetManagementServiceImpl(
            AssetTypeRepository assetTypeRepository,
            AssetSubtypeRepository assetSubtypeRepository,
            AssetCategoryRepository assetCategoryRepository,
            DepreciationMethodRepository depreciationMethodRepository,
            AssetStatusRepository assetStatusRepository,
            AssetConditionRepository assetConditionRepository,
            AcquisitionTypeRepository acquisitionTypeRepository,
            AssetRepository assetRepository,
            AssetDepreciationScheduleRepository depreciationScheduleRepository,
            AssetDepreciationHistoryRepository depreciationRepository,
            AssetDisposalRepository disposalRepository,
            AssetDisposalTypeRepository disposalTypeRepository,
            AssetAttachmentRepository attachmentRepository,
            AssetVerificationRepository verificationRepository,
            AssetTransferRepository transferRepository,
            AssetMaintenanceRepository maintenanceRepository,
            BankAccountRepository bankAccountRepository,
            BranchRepository branchRepository,
            VendorRepository vendorRepository,
            ChartOfAccountRepository accountRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService,
            AccountingPostingService accountingPostingService,
            AssetMapper mapper
    ) {
        this.assetTypeRepository = assetTypeRepository;
        this.assetSubtypeRepository = assetSubtypeRepository;
        this.assetCategoryRepository = assetCategoryRepository;
        this.depreciationMethodRepository = depreciationMethodRepository;
        this.assetStatusRepository = assetStatusRepository;
        this.assetConditionRepository = assetConditionRepository;
        this.acquisitionTypeRepository = acquisitionTypeRepository;
        this.assetRepository = assetRepository;
        this.depreciationScheduleRepository = depreciationScheduleRepository;
        this.depreciationRepository = depreciationRepository;
        this.disposalRepository = disposalRepository;
        this.disposalTypeRepository = disposalTypeRepository;
        this.attachmentRepository = attachmentRepository;
        this.verificationRepository = verificationRepository;
        this.transferRepository = transferRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.branchRepository = branchRepository;
        this.vendorRepository = vendorRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.accountingPostingService = accountingPostingService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetTypeResponse> getAssetTypes(Boolean active) {
        List<AssetType> types = active == null ? assetTypeRepository.findAll() : assetTypeRepository.findByActiveOrderByNameAsc(active);
        return types.stream().map(mapper::toTypeResponse).toList();
    }

    @Override
    @Transactional
    public AssetTypeResponse createAssetType(AssetTypeRequest request) {
        validateName(request == null ? null : request.getName(), "Asset type name is required");
        if (assetTypeRepository.existsByNameIgnoreCase(request.getName().trim())) throw new BadRequestException("Asset type already exists");
        AssetType type = new AssetType();
        type.setName(request.getName().trim());
        type.setDescription(request.getDescription());
        if (request.getActive() != null) type.setActive(request.getActive());
        return mapper.toTypeResponse(assetTypeRepository.save(type));
    }

    @Override
    @Transactional
    public AssetTypeResponse updateAssetType(Long id, AssetTypeRequest request) {
        AssetType type = findType(id);
        if (request == null) throw new BadRequestException("Asset type request is required");
        if (request.getName() != null) {
            validateName(request.getName(), "Asset type name cannot be empty");
            if (assetTypeRepository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id)) throw new BadRequestException("Asset type already exists");
            type.setName(request.getName().trim());
        }
        if (request.getDescription() != null) type.setDescription(request.getDescription());
        if (request.getActive() != null) type.setActive(request.getActive());
        return mapper.toTypeResponse(assetTypeRepository.save(type));
    }

    @Override
    @Transactional
    public void deleteAssetType(Long id) {
        AssetType type = findType(id);
        assetTypeRepository.delete(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetSubtypeResponse> getAssetSubtypes(Long assetTypeId, Boolean active) {
        if (assetTypeId == null) throw new BadRequestException("Asset type is required");
        findType(assetTypeId);
        List<AssetSubtype> subtypes = active == null
                ? assetSubtypeRepository.findByAssetTypeIdOrderByNameAsc(assetTypeId)
                : assetSubtypeRepository.findByAssetTypeIdAndActiveOrderByNameAsc(assetTypeId, active);
        return subtypes.stream().map(mapper::toSubtypeResponse).toList();
    }

    @Override
    @Transactional
    public AssetSubtypeResponse createAssetSubtype(AssetSubtypeRequest request) {
        if (request == null) throw new BadRequestException("Asset subtype request is required");
        if (request.getAssetTypeId() == null) throw new BadRequestException("Asset type is required");
        validateName(request.getName(), "Asset subtype name is required");
        if (assetSubtypeRepository.existsByAssetTypeIdAndNameIgnoreCase(request.getAssetTypeId(), request.getName().trim())) throw new BadRequestException("Asset subtype already exists");
        AssetSubtype subtype = new AssetSubtype();
        subtype.setAssetType(findType(request.getAssetTypeId()));
        subtype.setName(request.getName().trim());
        subtype.setDescription(request.getDescription());
        if (request.getActive() != null) subtype.setActive(request.getActive());
        return mapper.toSubtypeResponse(assetSubtypeRepository.save(subtype));
    }

    @Override
    @Transactional
    public AssetSubtypeResponse updateAssetSubtype(Long id, AssetSubtypeRequest request) {
        if (request == null) throw new BadRequestException("Asset subtype request is required");
        AssetSubtype subtype = findSubtype(id);
        Long typeId = request.getAssetTypeId() == null ? subtype.getAssetType().getId() : request.getAssetTypeId();
        if (request.getName() != null) {
            validateName(request.getName(), "Asset subtype name cannot be empty");
            if (assetSubtypeRepository.existsByAssetTypeIdAndNameIgnoreCaseAndIdNot(typeId, request.getName().trim(), id)) throw new BadRequestException("Asset subtype already exists");
            subtype.setName(request.getName().trim());
        }
        if (request.getAssetTypeId() != null) subtype.setAssetType(findType(request.getAssetTypeId()));
        if (request.getDescription() != null) subtype.setDescription(request.getDescription());
        if (request.getActive() != null) subtype.setActive(request.getActive());
        return mapper.toSubtypeResponse(assetSubtypeRepository.save(subtype));
    }

    @Override
    @Transactional
    public void deleteAssetSubtype(Long id) {
        AssetSubtype subtype = findSubtype(id);
        assetSubtypeRepository.delete(subtype);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetCategoryResponse> getAssetCategories(Boolean active) {
        List<AssetCategory> categories = active == null ? assetCategoryRepository.findAll() : assetCategoryRepository.findByActiveOrderByNameAsc(active);
        return categories.stream().map(mapper::toCategoryResponse).toList();
    }

    @Override
    @Transactional
    public AssetCategoryResponse createAssetCategory(AssetCategoryRequest request) {
        if (request == null) throw new BadRequestException("Asset category request is required");
        validateName(request.getName(), "Asset category name is required");
        if (assetCategoryRepository.existsByNameIgnoreCase(request.getName().trim())) throw new BadRequestException("Asset category already exists");
        AssetCategory category = new AssetCategory();
        applyCategoryFields(category, request);
        return mapper.toCategoryResponse(assetCategoryRepository.save(category));
    }

    @Override
    @Transactional
    public AssetCategoryResponse updateAssetCategory(Long id, AssetCategoryRequest request) {
        if (request == null) throw new BadRequestException("Asset category request is required");
        AssetCategory category = findCategory(id);
        if (request.getName() != null) {
            validateName(request.getName(), "Asset category name cannot be empty");
            if (assetCategoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id)) throw new BadRequestException("Asset category already exists");
        }
        applyCategoryFields(category, request);
        return mapper.toCategoryResponse(assetCategoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteAssetCategory(Long id) {
        AssetCategory category = findCategory(id);
        if (assetRepository.existsByAssetCategoryId(id)) {
            category.setActive(false);
            assetCategoryRepository.save(category);
        } else {
            assetCategoryRepository.delete(category);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLookupResponse> getDepreciationMethods(Boolean active) {
        return (active == null ? depreciationMethodRepository.findAll() : depreciationMethodRepository.findByActiveOrderByNameAsc(active))
                .stream().map(mapper::toLookupResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLookupResponse> getAssetStatuses(Boolean active) {
        return (active == null ? assetStatusRepository.findAll() : assetStatusRepository.findByActiveOrderByNameAsc(active))
                .stream().map(mapper::toLookupResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLookupResponse> getAssetConditions(Boolean active) {
        return (active == null ? assetConditionRepository.findAll() : assetConditionRepository.findByActiveOrderByNameAsc(active))
                .stream().map(mapper::toLookupResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLookupResponse> getAcquisitionTypes(Boolean active) {
        return (active == null ? acquisitionTypeRepository.findAll() : acquisitionTypeRepository.findByActiveOrderByNameAsc(active))
                .stream().map(mapper::toLookupResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAssets(Long branchId, Long assetCategoryId, Long assetStatusId, Boolean capitalized) {
        return assetRepository.findFiltered(branchId, assetCategoryId, assetStatusId, capitalized).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AssetResponse getAssetById(Long id) {
        return toResponse(findAsset(id));
    }

    @Override
    @Transactional
    public AssetResponse createAsset(CreateAssetRequest request) {
        validateAssetRequest(request);
        Asset asset = new Asset();
        asset.setAssetNumber(generateAssetNumber());
        applyAssetFields(asset, request);
        Asset saved = assetRepository.save(asset);
        JournalEntry journalEntry = accountingPostingService.postAssetAcquisition(saved);
        if (journalEntry != null) {
            saved.setAcquisitionJournalEntryId(journalEntry.getId());
            saved = assetRepository.save(saved);
        }
        generateDepreciationSchedule(saved);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public AssetResponse updateAsset(Long id, UpdateAssetRequest request) {
        validateAssetRequest(request);
        Asset asset = findAsset(id);
        applyAssetFields(asset, request);
        Asset saved = assetRepository.save(asset);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAsset(Long id) {
        assetRepository.delete(findAsset(id));
    }

    @Override
    @Transactional(readOnly = true)
    public AssetDisposalPreviewResponse previewAssetDisposal(Long assetId, DisposeAssetRequest request) {
        if (request == null) throw new BadRequestException("Disposal request is required");
        if (request.getDisposalDate() == null) throw new BadRequestException("Disposal date is required");
        if (disposalRepository.existsByAssetId(assetId)) throw new BadRequestException("Asset is already disposed");
        Asset asset = findAsset(assetId);
        BigDecimal saleAmount = saleAmount(request);
        ChartOfAccount proceedsAccount = resolveProceedsAccount(request, saleAmount);
        BigDecimal accumulatedDepreciation = postedAccumulatedDepreciation(asset, request.getDisposalDate());
        BigDecimal bookValue = postedBookValue(asset, request.getDisposalDate());
        BigDecimal gainLoss = saleAmount.subtract(bookValue);
        BigDecimal gainAmount = gainLoss.compareTo(BigDecimal.ZERO) > 0 ? gainLoss : BigDecimal.ZERO;
        BigDecimal lossAmount = gainLoss.compareTo(BigDecimal.ZERO) < 0 ? gainLoss.abs() : BigDecimal.ZERO;

        AssetDisposalPreviewResponse preview = new AssetDisposalPreviewResponse();
        preview.setAssetId(asset.getId());
        preview.setAssetNumber(asset.getAssetNumber());
        preview.setAssetName(asset.getAssetName());
        preview.setDisposalDate(request.getDisposalDate());
        preview.setOriginalCost(asset.getAcquisitionValue());
        preview.setAccumulatedDepreciation(accumulatedDepreciation);
        preview.setNetBookValue(bookValue);
        preview.setSaleAmount(saleAmount);
        preview.setGainAmount(gainAmount);
        preview.setLossAmount(lossAmount);
        preview.setJournalLines(disposalJournalPreviewLines(asset, proceedsAccount, saleAmount, accumulatedDepreciation, gainAmount, lossAmount));
        return preview;
    }

    @Override
    @Transactional
    public AssetDisposalResponse disposeAsset(Long assetId, DisposeAssetRequest request) {
        if (request == null) throw new BadRequestException("Disposal request is required");
        if (request.getDisposalTypeId() == null) throw new BadRequestException("Disposal type is required");
        if (request.getDisposalDate() == null) throw new BadRequestException("Disposal date is required");
        BigDecimal saleAmount = saleAmount(request);
        if (disposalRepository.existsByAssetId(assetId)) throw new BadRequestException("Asset is already disposed");
        Asset asset = findAsset(assetId);
        AssetDisposalType disposalType = findDisposalType(request.getDisposalTypeId());
        BigDecimal accumulatedDepreciation = postedAccumulatedDepreciation(asset, request.getDisposalDate());
        BigDecimal bookValue = postedBookValue(asset, request.getDisposalDate());
        BigDecimal gainLoss = saleAmount.subtract(bookValue);
        AssetDisposal disposal = new AssetDisposal();
        disposal.setAsset(asset);
        disposal.setDisposalTypeId(disposalType.getId());
        disposal.setDisposalDate(request.getDisposalDate());
        disposal.setGrossAssetCost(asset.getAcquisitionValue());
        disposal.setAccumulatedDepreciation(accumulatedDepreciation);
        disposal.setBookValue(bookValue);
        disposal.setSaleAmount(saleAmount);
        disposal.setGainAmount(gainLoss.compareTo(BigDecimal.ZERO) > 0 ? gainLoss : BigDecimal.ZERO);
        disposal.setLossAmount(gainLoss.compareTo(BigDecimal.ZERO) < 0 ? gainLoss.abs() : BigDecimal.ZERO);
        disposal.setProceedsAccount(resolveProceedsAccount(request, saleAmount));
        disposal.setBuyerName(request.getBuyerName());
        disposal.setReferenceNumber(request.getReferenceNumber());
        disposal.setReason(request.getReason());
        disposal.setNotes(request.getNotes() == null ? request.getRemarks() : request.getNotes());
        disposal.setCreatedBy(request.getCreatedById());
        asset.setAssetStatus(findStatusByName(isLookup(disposalType.getName(), "Written Off") ? "Written Off" : "Disposed"));
        assetRepository.save(asset);
        AssetDisposal saved = disposalRepository.save(disposal);
        JournalEntry journalEntry = accountingPostingService.postAssetDisposal(saved);
        saved.setJournalEntryId(journalEntry.getId());
        cancelFutureDepreciationSchedules(asset, request.getDisposalDate());
        return mapper.toDisposalResponse(disposalRepository.save(saved));
    }

    @Override
    @Transactional
    public AssetVerificationResponse verifyAsset(Long assetId, VerifyAssetRequest request) {
        if (request == null) throw new BadRequestException("Verification request is required");
        if (request.getVerificationDate() == null) throw new BadRequestException("Verification date is required");
        Asset asset = findAsset(assetId);
        AssetVerification verification = new AssetVerification();
        verification.setAsset(asset);
        verification.setVerificationDate(request.getVerificationDate());
        verification.setVerifiedBy(request.getVerifiedById() == null ? null : findUser(request.getVerifiedById()));
        verification.setCondition(request.getConditionId() == null ? null : findCondition(request.getConditionId()));
        verification.setRemarks(request.getRemarks());
        if (verification.getCondition() != null) asset.setCondition(verification.getCondition());
        assetRepository.save(asset);
        return mapper.toVerificationResponse(verificationRepository.save(verification));
    }

    @Override
    @Transactional
    public AssetTransferResponse transferAsset(Long assetId, TransferAssetRequest request) {
        if (request == null) throw new BadRequestException("Transfer request is required");
        if (request.getTransferDate() == null) throw new BadRequestException("Transfer date is required");
        Asset asset = findAsset(assetId);
        AssetTransfer transfer = new AssetTransfer();
        transfer.setAsset(asset);
        transfer.setFromBranch(asset.getBranch());
        transfer.setToBranch(request.getToBranchId() == null ? asset.getBranch() : findBranch(request.getToBranchId()));
        transfer.setFromDepartment(asset.getDepartment());
        transfer.setToDepartment(request.getToDepartment());
        transfer.setFromLocation(asset.getLocation());
        transfer.setToLocation(request.getToLocation());
        transfer.setFromCustodian(asset.getCustodian());
        transfer.setToCustodian(request.getToCustodian());
        transfer.setTransferDate(request.getTransferDate());
        transfer.setTransferredBy(request.getTransferredById() == null ? null : findUser(request.getTransferredById()));
        transfer.setRemarks(request.getRemarks());
        asset.setBranch(transfer.getToBranch());
        asset.setDepartment(request.getToDepartment());
        asset.setLocation(request.getToLocation());
        asset.setCustodian(request.getToCustodian());
        assetRepository.save(asset);
        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public AssetMaintenanceResponse addMaintenance(Long assetId, CreateAssetMaintenanceRequest request) {
        if (request == null) throw new BadRequestException("Maintenance request is required");
        if (request.getMaintenanceDate() == null) throw new BadRequestException("Maintenance date is required");
        AssetMaintenance maintenance = new AssetMaintenance();
        maintenance.setAsset(findAsset(assetId));
        maintenance.setMaintenanceDate(request.getMaintenanceDate());
        maintenance.setMaintenanceType(request.getMaintenanceType());
        maintenance.setVendor(request.getVendorId() == null ? null : findVendor(request.getVendorId()));
        maintenance.setCost(request.getCost());
        maintenance.setDescription(request.getDescription());
        maintenance.setNextMaintenanceDate(request.getNextMaintenanceDate());
        return mapper.toMaintenanceResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional
    public AssetAttachmentResponse uploadAttachment(Long assetId, AttachmentType fileType, Long uploadedById, MultipartFile file) throws IOException {
        Asset asset = findAsset(assetId);
        String path = fileStorageService.storeFile(file, "assets/" + assetId);
        AssetAttachment attachment = new AssetAttachment();
        attachment.setAsset(asset);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileUrl(path);
        attachment.setFileType((fileType == null ? AttachmentType.OTHER : fileType).name());
        attachment.setUploadedBy(uploadedById == null ? null : findUser(uploadedById));
        return mapper.toAttachmentResponse(attachmentRepository.save(attachment));
    }

    @Override public List<AssetAttachmentResponse> getAttachments(Long assetId) { findAsset(assetId); return attachmentRepository.findByAssetIdOrderByCreatedAtDesc(assetId).stream().map(mapper::toAttachmentResponse).toList(); }
    @Override public List<AssetVerificationResponse> getVerifications(Long assetId) { findAsset(assetId); return verificationRepository.findByAssetIdOrderByVerificationDateDesc(assetId).stream().map(mapper::toVerificationResponse).toList(); }
    @Override public List<AssetTransferResponse> getTransfers(Long assetId) { findAsset(assetId); return transferRepository.findByAssetIdOrderByTransferDateDesc(assetId).stream().map(mapper::toTransferResponse).toList(); }
    @Override public List<AssetMaintenanceResponse> getMaintenance(Long assetId) { findAsset(assetId); return maintenanceRepository.findByAssetIdOrderByMaintenanceDateDesc(assetId).stream().map(mapper::toMaintenanceResponse).toList(); }

    @Override
    @Transactional(readOnly = true)
    public AssetRegisterReportResponse getAssetRegisterReport(LocalDate asOfDate, Long categoryId, String departmentName, String status, String condition, String assignedTo) {
        LocalDate reportDate = asOfDate == null ? LocalDate.now() : asOfDate;
        Map<Long, AssetRegisterReportResponse.CategoryGroup> groups = new LinkedHashMap<>();
        AssetRegisterReportResponse.Totals grandTotal = new AssetRegisterReportResponse.Totals();

        assetRepository.findAll().stream()
                .filter(asset -> !asset.getAcquisitionDate().isAfter(reportDate))
                .filter(asset -> !isDisposedOrWrittenOff(asset))
                .filter(asset -> categoryId == null || asset.getAssetCategory().getId().equals(categoryId))
                .filter(asset -> isBlank(departmentName) || equalsIgnoreCase(asset.getDepartment(), departmentName))
                .filter(asset -> isBlank(condition) || (asset.getCondition() != null && equalsIgnoreCase(asset.getCondition().getName(), condition)))
                .filter(asset -> isBlank(assignedTo) || equalsIgnoreCase(asset.getAssignedTo(), assignedTo))
                .map(asset -> toRegisterRow(asset, reportDate))
                .filter(row -> isBlank(status) || equalsIgnoreCase(row.getOperationalStatus(), normalizeStatus(status)) || equalsIgnoreCase(row.getAccountingStatus(), normalizeStatus(status)))
                .sorted(Comparator.comparing(AssetRegisterReportResponse.AssetRow::getAssetCode, Comparator.nullsLast(String::compareToIgnoreCase)))
                .forEach(row -> {
                    Asset asset = findAsset(row.getAssetId());
                    AssetRegisterReportResponse.CategoryGroup group = groups.computeIfAbsent(asset.getAssetCategory().getId(), id -> {
                        AssetRegisterReportResponse.CategoryGroup created = new AssetRegisterReportResponse.CategoryGroup();
                        created.setCategoryId(asset.getAssetCategory().getId());
                        created.setCategoryName(asset.getAssetCategory().getName());
                        created.setAssets(new ArrayList<>());
                        created.setSubtotal(new AssetRegisterReportResponse.Totals());
                        return created;
                    });
                    group.getAssets().add(row);
                    addToTotals(group.getSubtotal(), row);
                    addToTotals(grandTotal, row);
                });

        List<AssetRegisterReportResponse.CategoryGroup> categories = groups.values().stream()
                .peek(group -> group.setAssetCount(group.getAssets().size()))
                .sorted(Comparator.comparing(AssetRegisterReportResponse.CategoryGroup::getCategoryName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        AssetRegisterReportResponse report = new AssetRegisterReportResponse();
        report.setReportName("Fixed Asset Register");
        report.setAsOfDate(reportDate);
        report.setCurrency("RWF");
        report.setCategories(categories);
        report.setGrandTotal(grandTotal);
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CapitalizedAssetReportResponse> getCapitalizedAssetsReport() {
        return assetRepository.findByCapitalizedTrueOrderByCreatedAtDesc().stream()
                .filter(asset -> !isDisposedOrWrittenOff(asset))
                .map(asset -> {
            CapitalizedAssetReportResponse row = new CapitalizedAssetReportResponse();
            row.setAssetNumber(asset.getAssetNumber());
            row.setAssetName(asset.getAssetName());
            row.setCost(asset.getAcquisitionValue());
            row.setAccumulatedDepreciation(accumulatedDepreciation(asset));
            row.setNetBookValue(currentBookValue(asset));
            return row;
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepreciationScheduleReportResponse> getDepreciationScheduleReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) throw new BadRequestException("To date cannot be before from date");
        LocalDate from = fromDate == null ? LocalDate.of(1900, 1, 1) : fromDate;
        LocalDate to = toDate == null ? LocalDate.now() : toDate;
        return assetRepository.findByCapitalizedTrueOrderByCreatedAtDesc().stream()
                .filter(asset -> !isDisposedOrWrittenOff(asset))
                .filter(asset -> !isMethod(asset, "No Depreciation"))
                .map(asset -> toDepreciationReport(asset, from, to))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisposedAssetReportResponse> getDisposedAssetsReport() {
        return disposalRepository.findAllByOrderByDisposalDateDesc().stream().map(disposal -> {
            Asset asset = disposal.getAsset();
            DisposedAssetReportResponse row = new DisposedAssetReportResponse();
            row.setAssetId(asset.getId());
            row.setAssetCode(firstNonBlank(asset.getAssetTag(), asset.getAssetNumber()));
            row.setAssetNumber(asset.getAssetNumber());
            row.setAssetName(asset.getAssetName());
            row.setDisposalDate(disposal.getDisposalDate());
            row.setDisposalType(disposalTypeName(disposal.getDisposalTypeId()));
            row.setOriginalCost(disposal.getGrossAssetCost());
            row.setAccumulatedDepreciation(disposal.getAccumulatedDepreciation());
            row.setNetBookValue(disposal.getBookValue());
            row.setSaleProceeds(disposal.getSaleAmount());
            row.setGainAmount(disposal.getGainAmount());
            row.setLossAmount(disposal.getLossAmount());
            row.setGainLoss(disposal.getGainAmount().subtract(disposal.getLossAmount()));
            row.setJournalEntryId(disposal.getJournalEntryId());
            row.setNotes(disposal.getNotes());
            return row;
        }).toList();
    }

    private AssetResponse toResponse(Asset asset) {
        return mapper.toAssetResponse(asset, currentBookValue(asset), accumulatedDepreciation(asset));
    }

    private BigDecimal saleAmount(DisposeAssetRequest request) {
        BigDecimal saleAmount = request.getSaleAmount() == null ? request.getDisposalAmount() : request.getSaleAmount();
        if (saleAmount == null) saleAmount = BigDecimal.ZERO;
        if (saleAmount.compareTo(BigDecimal.ZERO) < 0) throw new BadRequestException("Sale amount cannot be negative");
        return saleAmount;
    }

    private ChartOfAccount resolveProceedsAccount(DisposeAssetRequest request, BigDecimal saleAmount) {
        if (request.getBankAccountId() != null) {
            BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
            return bankAccount.getChartAccount();
        }
        Long proceedsAccountId = request.getProceedsAccountId() == null ? request.getDestinationAccountId() : request.getProceedsAccountId();
        if (proceedsAccountId != null) {
            return findAccount(proceedsAccountId);
        }
        if (saleAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException("Bank account or proceeds account is required when sale amount is greater than zero");
        }
        return null;
    }

    private List<AssetDisposalPreviewResponse.JournalLinePreview> disposalJournalPreviewLines(
            Asset asset,
            ChartOfAccount proceedsAccount,
            BigDecimal saleAmount,
            BigDecimal accumulatedDepreciation,
            BigDecimal gainAmount,
            BigDecimal lossAmount
    ) {
        List<AssetDisposalPreviewResponse.JournalLinePreview> lines = new ArrayList<>();
        addPreviewDebitLine(lines, proceedsAccount, saleAmount, "Debit disposal proceeds account");
        addPreviewDebitLine(lines, asset.getAssetCategory().getAccumulatedDepreciationAccount(), accumulatedDepreciation, "Debit accumulated depreciation");
        addPreviewDebitLine(lines, findAccountByCode(LOSS_ON_ASSET_DISPOSAL_CODE), lossAmount, "Debit Loss on Asset Disposal");
        addPreviewCreditLine(lines, asset.getAssetCategory().getAssetAccount(), asset.getAcquisitionValue(), "Credit fixed asset cost");
        addPreviewCreditLine(lines, findAccountByCode(GAIN_ON_ASSET_DISPOSAL_CODE), gainAmount, "Credit Gain on Asset Disposal");
        return lines;
    }

    private void addPreviewDebitLine(List<AssetDisposalPreviewResponse.JournalLinePreview> lines, ChartOfAccount account, BigDecimal amount, String description) {
        BigDecimal safeAmount = zero(amount);
        if (safeAmount.compareTo(BigDecimal.ZERO) <= 0) return;
        lines.add(previewLine(account, safeAmount, BigDecimal.ZERO, description));
    }

    private void addPreviewCreditLine(List<AssetDisposalPreviewResponse.JournalLinePreview> lines, ChartOfAccount account, BigDecimal amount, String description) {
        BigDecimal safeAmount = zero(amount);
        if (safeAmount.compareTo(BigDecimal.ZERO) <= 0) return;
        lines.add(previewLine(account, BigDecimal.ZERO, safeAmount, description));
    }

    private AssetDisposalPreviewResponse.JournalLinePreview previewLine(ChartOfAccount account, BigDecimal debit, BigDecimal credit, String description) {
        if (account == null) throw new ResourceNotFoundException("Chart account is required for " + description);
        AssetDisposalPreviewResponse.JournalLinePreview line = new AssetDisposalPreviewResponse.JournalLinePreview();
        line.setAccountId(account.getId());
        line.setAccountCode(account.getCode());
        line.setAccountName(account.getName());
        line.setDebitAmount(debit);
        line.setCreditAmount(credit);
        line.setDescription(description);
        return line;
    }

    private void cancelFutureDepreciationSchedules(Asset asset, LocalDate disposalDate) {
        List<AssetDepreciationSchedule> schedules = depreciationScheduleRepository.findByAssetIdAndStatusAndDepreciationDateAfter(
                asset.getId(),
                AssetDepreciationSchedule.ScheduleStatus.PENDING,
                disposalDate
        );
        for (AssetDepreciationSchedule schedule : schedules) {
            schedule.setStatus(AssetDepreciationSchedule.ScheduleStatus.SKIPPED);
            depreciationScheduleRepository.save(schedule);
        }
    }

    private void generateDepreciationSchedule(Asset asset) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())
                || isMethod(asset, "No Depreciation")
                || asset.getInServiceDate() == null
                || asset.getUsefulLifeMonths() == null
                || asset.getUsefulLifeMonths() <= 0
                || depreciationScheduleRepository.existsByAssetId(asset.getId())) {
            return;
        }

        BigDecimal openingAccumulated = zero(asset.getOpeningAccumulatedDepreciation());
        BigDecimal salvageValue = zero(asset.getSalvageValue());
        BigDecimal depreciableAmount = asset.getAcquisitionValue()
                .subtract(salvageValue)
                .subtract(openingAccumulated)
                .max(BigDecimal.ZERO);
        if (depreciableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        int lifeMonths = asset.getUsefulLifeMonths();
        BigDecimal monthlyDepreciation = depreciableAmount.divide(BigDecimal.valueOf(lifeMonths), SCALE, RoundingMode.HALF_UP);
        BigDecimal openingBookValue = asset.getAcquisitionValue().subtract(openingAccumulated);
        BigDecimal accumulated = openingAccumulated;
        BigDecimal remainingDepreciable = depreciableAmount;
        YearMonth scheduleMonth = YearMonth.from(asset.getInServiceDate());

        for (int period = 1; period <= lifeMonths && remainingDepreciable.compareTo(BigDecimal.ZERO) > 0; period++) {
            BigDecimal depreciationAmount = period == lifeMonths ? remainingDepreciable : monthlyDepreciation.min(remainingDepreciable);
            accumulated = accumulated.add(depreciationAmount);
            BigDecimal closingBookValue = openingBookValue.subtract(depreciationAmount).max(salvageValue);

            AssetDepreciationSchedule schedule = new AssetDepreciationSchedule();
            schedule.setAsset(asset);
            schedule.setPeriodNumber(period);
            schedule.setDepreciationDate(scheduleMonth.atEndOfMonth());
            schedule.setOpeningBookValue(openingBookValue);
            schedule.setDepreciationAmount(depreciationAmount);
            schedule.setAccumulatedDepreciation(accumulated);
            schedule.setClosingBookValue(closingBookValue);
            schedule.setStatus(AssetDepreciationSchedule.ScheduleStatus.PENDING);
            depreciationScheduleRepository.save(schedule);

            openingBookValue = closingBookValue;
            remainingDepreciable = remainingDepreciable.subtract(depreciationAmount);
            scheduleMonth = scheduleMonth.plusMonths(1);
        }
    }

    private AssetRegisterReportResponse.AssetRow toRegisterRow(Asset asset, LocalDate asOfDate) {
        BigDecimal originalCost = zero(asset.getAcquisitionValue());
        BigDecimal revaluationAmount = BigDecimal.ZERO;
        BigDecimal revaluedCost = originalCost.add(revaluationAmount);
        BigDecimal currentPeriodDepreciation = postedCurrentPeriodDepreciation(asset, asOfDate);
        BigDecimal accumulatedDepreciation = postedAccumulatedDepreciation(asset, asOfDate);
        BigDecimal impairmentAmount = BigDecimal.ZERO;
        AssetDisposal disposal = disposalRepository.findByAssetId(asset.getId())
                .filter(item -> !item.getDisposalDate().isAfter(asOfDate))
                .orElse(null);
        BigDecimal disposalAmount = disposal == null ? BigDecimal.ZERO : zero(disposal.getSaleAmount());
        BigDecimal netBookValue = disposal == null
                ? revaluedCost.subtract(accumulatedDepreciation).subtract(impairmentAmount).max(BigDecimal.ZERO)
                : BigDecimal.ZERO;

        AssetRegisterReportResponse.AssetRow row = new AssetRegisterReportResponse.AssetRow();
        row.setAssetId(asset.getId());
        row.setAssetName(asset.getAssetName());
        row.setAssetNumber(asset.getAssetNumber());
        row.setSerialNumber(asset.getSerialNumber());
        row.setAssetCode(firstNonBlank(asset.getAssetTag(), asset.getAssetNumber()));
        row.setRegistrationNumber(asset.getAssetTag());
        row.setLocation(asset.getLocation());
        row.setDepartmentName(asset.getDepartment());
        row.setAssignedEmployeeName(asset.getAssignedTo());
        row.setCondition(asset.getCondition() == null ? null : asset.getCondition().getName());
        row.setPurchaseDate(asset.getAcquisitionDate());
        row.setCapitalizationDate(asset.getInServiceDate() == null ? asset.getAcquisitionDate() : asset.getInServiceDate());
        row.setReplacementDate(null);
        row.setOperationalStatus(normalizeStatus(asset.getAssetStatus().getName()));
        row.setAccountingStatus(disposal == null ? "ACTIVE" : "DERECOGNIZED");
        row.setDepreciationRate(depreciationRate(asset));
        row.setOriginalCost(originalCost);
        row.setRevaluationAmount(revaluationAmount);
        row.setRevaluedCost(revaluedCost);
        row.setCurrentPeriodDepreciation(currentPeriodDepreciation);
        row.setAccumulatedDepreciation(accumulatedDepreciation);
        row.setImpairmentAmount(impairmentAmount);
        row.setDisposalAmount(disposalAmount);
        row.setNetBookValue(netBookValue);
        return row;
    }

    private void addToTotals(AssetRegisterReportResponse.Totals totals, AssetRegisterReportResponse.AssetRow row) {
        totals.setOriginalCost(totals.getOriginalCost().add(row.getOriginalCost()));
        totals.setRevaluationAmount(totals.getRevaluationAmount().add(row.getRevaluationAmount()));
        totals.setRevaluedCost(totals.getRevaluedCost().add(row.getRevaluedCost()));
        totals.setCurrentPeriodDepreciation(totals.getCurrentPeriodDepreciation().add(row.getCurrentPeriodDepreciation()));
        totals.setAccumulatedDepreciation(totals.getAccumulatedDepreciation().add(row.getAccumulatedDepreciation()));
        totals.setImpairmentAmount(totals.getImpairmentAmount().add(row.getImpairmentAmount()));
        totals.setDisposalAmount(totals.getDisposalAmount().add(row.getDisposalAmount()));
        totals.setNetBookValue(totals.getNetBookValue().add(row.getNetBookValue()));
    }

    private void applyAssetFields(Asset asset, CreateAssetRequest r) {
        asset.setAssetName(r.getAssetName().trim());
        AssetCategory category = findCategory(r.getAssetCategoryId());
        asset.setAssetCategory(category);
        asset.setBranch(findBranch(r.getBranchId()));
        asset.setVendor(r.getVendorId() == null ? null : findVendor(r.getVendorId()));
        asset.setBrand(r.getBrand());
        asset.setModel(r.getModel());
        asset.setCapitalized(r.getCapitalized() == null ? Boolean.TRUE : r.getCapitalized());
        asset.setAcquisitionType(findAcquisitionType(r.getAcquisitionTypeId()));
        asset.setAcquisitionDate(r.getAcquisitionDate());
        asset.setAcquisitionValue(r.getAcquisitionValue());
        asset.setOpeningAccumulatedDepreciation(r.getOpeningAccumulatedDepreciation() == null ? BigDecimal.ZERO : r.getOpeningAccumulatedDepreciation());
        asset.setOffsetAccount(r.getOffsetAccountId() == null ? null : findAccount(r.getOffsetAccountId()));
        asset.setDepreciationMethod(r.getDepreciationMethodId() == null ? category.getDepreciationMethod() : findDepreciationMethod(r.getDepreciationMethodId()));
        asset.setInServiceDate(r.getInServiceDate());
        asset.setUsefulLifeMonths(r.getUsefulLifeMonths() == null ? category.getUsefulLifeMonths() : r.getUsefulLifeMonths());
        asset.setSalvageValue(r.getSalvageValue() == null ? defaultSalvageValue(category, r.getAcquisitionValue()) : r.getSalvageValue());
        asset.setAssetStatus(r.getAssetStatusId() == null ? findStatusByName("In Service") : findStatus(r.getAssetStatusId()));
        asset.setDepartment(r.getDepartment());
        asset.setLocation(r.getLocation());
        asset.setCustodian(r.getCustodian());
        asset.setSerialNumber(r.getSerialNumber());
        asset.setAssetTag(r.getAssetTag());
        asset.setDescription(r.getDescription());
        asset.setAssignedTo(r.getAssignedTo());
        asset.setCondition(r.getAssetConditionId() == null ? null : findCondition(r.getAssetConditionId()));
        asset.setCreatedBy(r.getCreatedById() == null ? asset.getCreatedBy() : findUser(r.getCreatedById()));
    }

    private void validateAssetRequest(CreateAssetRequest r) {
        if (r == null) throw new BadRequestException("Asset request is required");
        validateName(r.getAssetName(), "Asset name is required");
        if (r.getAssetCategoryId() == null) throw new BadRequestException("Asset category is required");
        if (r.getBranchId() == null) throw new BadRequestException("Branch is required");
        if (r.getAcquisitionTypeId() == null) throw new BadRequestException("Acquisition type is required");
        if (r.getAcquisitionDate() == null) throw new BadRequestException("Acquisition date is required");
        if (r.getAcquisitionValue() == null || r.getAcquisitionValue().compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException("Acquisition value must be greater than zero");
        if (r.getOpeningAccumulatedDepreciation() != null
                && (r.getOpeningAccumulatedDepreciation().compareTo(BigDecimal.ZERO) < 0
                || r.getOpeningAccumulatedDepreciation().compareTo(r.getAcquisitionValue()) > 0)) {
            throw new BadRequestException("Opening accumulated depreciation must be between zero and acquisition value");
        }
        if (r.getSalvageValue() != null
                && (r.getSalvageValue().compareTo(BigDecimal.ZERO) < 0 || r.getSalvageValue().compareTo(r.getAcquisitionValue()) > 0)) {
            throw new BadRequestException("Salvage value must be between zero and acquisition value");
        }
        AcquisitionType acquisitionType = findAcquisitionType(r.getAcquisitionTypeId());
        if (isLookup(acquisitionType.getName(), "Purchased") && r.getOffsetAccountId() == null) throw new BadRequestException("Offset account is required for purchased assets");
        DepreciationMethod method = r.getDepreciationMethodId() == null ? findCategory(r.getAssetCategoryId()).getDepreciationMethod() : findDepreciationMethod(r.getDepreciationMethodId());
        if (!isLookup(method.getName(), "No Depreciation")) {
            if (r.getInServiceDate() == null) throw new BadRequestException("In service date is required");
            Integer months = r.getUsefulLifeMonths() == null ? findCategory(r.getAssetCategoryId()).getUsefulLifeMonths() : r.getUsefulLifeMonths();
            if (months == null || months <= 0) throw new BadRequestException("Useful life must be greater than zero");
        }
    }

    private BigDecimal currentBookValue(Asset asset) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())) return asset.getAcquisitionValue();
        return postedBookValue(asset, LocalDate.now());
    }

    private BigDecimal accumulatedDepreciation(Asset asset) {
        return postedAccumulatedDepreciation(asset, LocalDate.now());
    }

    private BigDecimal postedAccumulatedDepreciation(Asset asset, LocalDate asOfDate) {
        if (!Boolean.TRUE.equals(asset.getCapitalized()) || isMethod(asset, "No Depreciation")) return zero(asset.getOpeningAccumulatedDepreciation());
        return zero(asset.getOpeningAccumulatedDepreciation())
                .add(zero(depreciationRepository.sumPostedDepreciationUpTo(asset.getId(), asOfDate)))
                .min(asset.getAcquisitionValue().subtract(zero(asset.getSalvageValue())).max(BigDecimal.ZERO));
    }

    private BigDecimal postedCurrentPeriodDepreciation(Asset asset, LocalDate asOfDate) {
        if (!Boolean.TRUE.equals(asset.getCapitalized()) || isMethod(asset, "No Depreciation")) return BigDecimal.ZERO;
        LocalDate periodStart = asOfDate.withDayOfMonth(1);
        return zero(depreciationRepository.sumPostedDepreciationBetween(asset.getId(), periodStart, asOfDate));
    }

    private BigDecimal postedBookValue(Asset asset, LocalDate asOfDate) {
        return asset.getAcquisitionValue().subtract(postedAccumulatedDepreciation(asset, asOfDate)).max(zero(asset.getSalvageValue()));
    }

    private BigDecimal depreciationRate(Asset asset) {
        Integer lifeMonths = asset.getUsefulLifeMonths();
        if (lifeMonths == null || lifeMonths <= 0 || isMethod(asset, "No Depreciation")) return BigDecimal.ZERO;
        return BigDecimal.valueOf(1200).divide(BigDecimal.valueOf(lifeMonths), SCALE, RoundingMode.HALF_UP);
    }

    private DepreciationScheduleReportResponse toDepreciationReport(Asset asset, LocalDate from, LocalDate to) {
        BigDecimal accumulatedBefore = depreciationForPeriod(asset, asset.getInServiceDate(), from.minusDays(1));
        BigDecimal current = depreciationForPeriod(asset, from.isBefore(asset.getInServiceDate()) ? asset.getInServiceDate() : from, to);
        BigDecimal accumulated = accumulatedBefore.add(current);
        BigDecimal opening = asset.getAcquisitionValue().subtract(accumulatedBefore).max(zero(asset.getSalvageValue()));
        BigDecimal closing = asset.getAcquisitionValue().subtract(accumulated).max(zero(asset.getSalvageValue()));
        DepreciationScheduleReportResponse row = new DepreciationScheduleReportResponse();
        row.setAssetNumber(asset.getAssetNumber());
        row.setAssetName(asset.getAssetName());
        row.setDepreciationDate(to);
        row.setCost(asset.getAcquisitionValue());
        row.setOpeningBookValue(opening);
        row.setCurrentDepreciation(current);
        row.setAccumulatedDepreciation(accumulated);
        row.setClosingBookValue(closing);
        return row;
    }

    private BigDecimal depreciationForPeriod(Asset asset, LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) return BigDecimal.ZERO;
        int lifeMonths = asset.getUsefulLifeMonths() == null ? 0 : asset.getUsefulLifeMonths();
        if (lifeMonths <= 0) return BigDecimal.ZERO;
        long months = completedDepreciationPeriods(from, to);
        months = Math.min(months, lifeMonths);
        BigDecimal depreciable = asset.getAcquisitionValue().subtract(zero(asset.getSalvageValue())).max(BigDecimal.ZERO);
        return depreciable.divide(BigDecimal.valueOf(lifeMonths), SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(months));
    }

    private long completedDepreciationPeriods(LocalDate from, LocalDate to) {
        long periods = 0;
        YearMonth month = YearMonth.from(from);
        YearMonth endMonth = YearMonth.from(to);
        while (!month.isAfter(endMonth)) {
            LocalDate depreciationDate = month.atEndOfMonth();
            if (!depreciationDate.isBefore(from) && !depreciationDate.isAfter(to)) {
                periods++;
            }
            month = month.plusMonths(1);
        }
        return periods;
    }

    private void applyCategoryFields(AssetCategory category, AssetCategoryRequest request) {
        if (request.getName() != null) category.setName(request.getName().trim());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getAssetAccountId() != null) category.setAssetAccount(findAccount(request.getAssetAccountId()));
        if (request.getAccumulatedDepreciationAccountId() != null) category.setAccumulatedDepreciationAccount(findAccount(request.getAccumulatedDepreciationAccountId()));
        if (request.getDepreciationMethodId() != null) category.setDepreciationMethod(findDepreciationMethod(request.getDepreciationMethodId()));
        category.setDepreciationExpenseAccount(request.getDepreciationExpenseAccountId() == null
                ? findAccountByCode(DEFAULT_DEPRECIATION_EXPENSE_CODE)
                : findAccount(request.getDepreciationExpenseAccountId()));
        category.setDisposalGainLossAccount(request.getDisposalGainLossAccountId() == null
                ? findAccountByCode(DEFAULT_DISPOSAL_GAIN_LOSS_CODE)
                : findAccount(request.getDisposalGainLossAccountId()));
        if (request.getUsefulLifeMonths() != null) category.setUsefulLifeMonths(request.getUsefulLifeMonths());
        if (request.getDefaultSalvagePercentage() != null) category.setDefaultSalvagePercentage(request.getDefaultSalvagePercentage());
        if (request.getActive() != null) category.setActive(request.getActive());
        if (category.getAssetAccount() == null) throw new BadRequestException("Asset account is required");
        if (category.getDepreciationMethod() == null) throw new BadRequestException("Depreciation method is required");
        if (isLookup(category.getDepreciationMethod().getName(), "No Depreciation")) {
            category.setAccumulatedDepreciationAccount(null);
            category.setUsefulLifeMonths(null);
            category.setDefaultSalvagePercentage(BigDecimal.ZERO);
        } else {
            if (category.getAccumulatedDepreciationAccount() == null) throw new BadRequestException("Accumulated depreciation account is required for depreciable assets");
            if (category.getUsefulLifeMonths() == null || category.getUsefulLifeMonths() <= 0) throw new BadRequestException("Useful life must be greater than zero for depreciable assets");
        }
    }

    private AssetSubtype validateSubtype(Long assetTypeId, Long subtypeId) {
        AssetSubtype subtype = findSubtype(subtypeId);
        if (!subtype.getAssetType().getId().equals(assetTypeId)) throw new BadRequestException("Asset subtype does not belong to selected asset type");
        return subtype;
    }

    private AssetCategory findCategory(Long id) { return assetCategoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset category not found")); }
    private DepreciationMethod findDepreciationMethod(Long id) { return depreciationMethodRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Depreciation method not found")); }
    private AssetStatus findStatus(Long id) { return assetStatusRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset status not found")); }
    private AssetStatus findStatusByName(String name) { return assetStatusRepository.findByNameIgnoreCase(name).orElseThrow(() -> new ResourceNotFoundException("Asset status not found: " + name)); }
    private AssetCondition findCondition(Long id) { return assetConditionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset condition not found")); }
    private AcquisitionType findAcquisitionType(Long id) { return acquisitionTypeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Acquisition type not found")); }
    private AssetDisposalType findDisposalType(Long id) { return disposalTypeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset disposal type not found")); }
    private AssetType findType(Long id) { return assetTypeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset type not found")); }
    private AssetSubtype findSubtype(Long id) { return assetSubtypeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset subtype not found")); }
    private Asset findAsset(Long id) { return assetRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset not found")); }
    private Branch findBranch(Long id) { return branchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Branch not found")); }
    private Vendor findVendor(Long id) { return vendorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vendor not found")); }
    private ChartOfAccount findAccount(Long id) { return accountRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account not found")); }
    private ChartOfAccount findAccountByCode(String code) { return accountRepository.findByCompanyNameAndCode(DEFAULT_COMPANY, code).orElseThrow(() -> new ResourceNotFoundException("Chart of account not found for code " + code)); }
    private User findUser(Long id) { return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found")); }

    private String generateAssetNumber() {
        long next = assetRepository.count() + 1;
        String number;
        do {
            number = "AST-%06d".formatted(next++);
        } while (assetRepository.existsByAssetNumber(number));
        return number;
    }

    private BigDecimal zero(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
    private void validateName(String value, String message) { if (value == null || value.trim().isEmpty()) throw new BadRequestException(message); }
    private boolean isMethod(Asset asset, String name) { return asset.getDepreciationMethod() != null && isLookup(asset.getDepreciationMethod().getName(), name); }
    private boolean isLookup(String actual, String expected) { return actual != null && actual.trim().equalsIgnoreCase(expected); }
    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
    private boolean equalsIgnoreCase(String actual, String expected) { return actual != null && expected != null && actual.trim().equalsIgnoreCase(expected.trim()); }
    private String firstNonBlank(String first, String second) { return isBlank(first) ? second : first; }
    private String normalizeStatus(String value) { return value == null ? null : value.trim().replace(' ', '_').replace('-', '_').toUpperCase(); }
    private boolean isDisposedOrWrittenOff(Asset asset) {
        if (asset == null || asset.getAssetStatus() == null) return false;
        String status = normalizeStatus(asset.getAssetStatus().getName());
        return "DISPOSED".equals(status) || "WRITTEN_OFF".equals(status);
    }
    private String disposalTypeName(Long id) {
        if (id == null) return null;
        return disposalTypeRepository.findById(id).map(AssetDisposalType::getName).orElse(null);
    }

    private BigDecimal defaultSalvageValue(AssetCategory category, BigDecimal acquisitionValue) {
        if (category.getDefaultSalvagePercentage() == null || acquisitionValue == null) {
            return BigDecimal.ZERO;
        }
        return acquisitionValue
                .multiply(category.getDefaultSalvagePercentage())
                .divide(BigDecimal.valueOf(100), SCALE, RoundingMode.HALF_UP);
    }
}
