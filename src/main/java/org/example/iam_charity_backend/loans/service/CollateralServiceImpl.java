package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.loans.dto.request.CreateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralStatusResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralTypeResponse;
import org.example.iam_charity_backend.loans.entity.Collateral;
import org.example.iam_charity_backend.loans.entity.CollateralDocument;
import org.example.iam_charity_backend.loans.entity.CollateralStatus;
import org.example.iam_charity_backend.loans.entity.CollateralType;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.mapper.CollateralMapper;
import org.example.iam_charity_backend.loans.repository.CollateralDocumentRepository;
import org.example.iam_charity_backend.loans.repository.CollateralRepository;
import org.example.iam_charity_backend.loans.repository.CollateralStatusRepository;
import org.example.iam_charity_backend.loans.repository.CollateralTypeRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class CollateralServiceImpl implements CollateralService {

    private final CollateralRepository collateralRepository;
    private final CollateralTypeRepository collateralTypeRepository;
    private final CollateralStatusRepository collateralStatusRepository;
    private final CollateralDocumentRepository collateralDocumentRepository;
    private final LoanRepository loanRepository;
    private final CollateralMapper collateralMapper;
    private final NumberSequenceService numberSequenceService;
    private final FileStorageService fileStorageService;

    public CollateralServiceImpl(
            CollateralRepository collateralRepository,
            CollateralTypeRepository collateralTypeRepository,
            CollateralStatusRepository collateralStatusRepository,
            CollateralDocumentRepository collateralDocumentRepository,
            LoanRepository loanRepository,
            CollateralMapper collateralMapper,
            NumberSequenceService numberSequenceService,
            FileStorageService fileStorageService
    ) {
        this.collateralRepository = collateralRepository;
        this.collateralTypeRepository = collateralTypeRepository;
        this.collateralStatusRepository = collateralStatusRepository;
        this.collateralDocumentRepository = collateralDocumentRepository;
        this.loanRepository = loanRepository;
        this.collateralMapper = collateralMapper;
        this.numberSequenceService = numberSequenceService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public CollateralResponse createCollateral(CreateCollateralRequest request) {
        validateCreateRequest(request);
        Loan loan = findLoanById(request.getLoanId());
        CollateralType collateralType = findCollateralTypeById(request.getCollateralTypeId());
        CollateralStatus defaultStatus = collateralStatusRepository.findByName("PLEDGED")
                .orElseThrow(() -> new ResourceNotFoundException("Default collateral status not found"));

        Collateral collateral = new Collateral();
        collateral.setCollateralNumber(generateCollateralNumber());
        collateral.setLoan(loan);
        collateral.setCollateralType(collateralType);
        collateral.setStatus(defaultStatus);
        collateral.setCollateralName(request.getCollateralName());
        collateral.setEstimatedValue(request.getEstimatedValue());
        collateral.setValuationDate(request.getValuationDate());
        collateral.setConditionStatus(request.getConditionStatus());
        collateral.setDescription(request.getDescription());
        collateral.setAssetDetails(request.getAssetDetails());

        return collateralMapper.toResponse(collateralRepository.save(collateral));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralResponse> getCollateralsByLoanId(Long loanId) {
        findLoanById(loanId);
        return collateralRepository.findByLoanIdOrderByCreatedAtDesc(loanId).stream()
                .map(collateralMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralResponse> getAllCollaterals() {
        return collateralRepository.findAll().stream()
                .map(collateralMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CollateralResponse getCollateralById(Long id) {
        return collateralMapper.toResponse(findCollateralById(id));
    }

    @Override
    @Transactional
    public CollateralResponse updateCollateral(Long id, UpdateCollateralRequest request) {
        Collateral collateral = findCollateralById(id);

        if (request.getCollateralTypeId() != null) {
            CollateralType type = findCollateralTypeById(request.getCollateralTypeId());
            collateral.setCollateralType(type);
        }
        if (request.getStatusId() != null) {
            CollateralStatus status = findCollateralStatusById(request.getStatusId());
            collateral.setStatus(status);
        }
        if (request.getCollateralName() != null) collateral.setCollateralName(request.getCollateralName());
        if (request.getEstimatedValue() != null) collateral.setEstimatedValue(request.getEstimatedValue());
        if (request.getValuationDate() != null) collateral.setValuationDate(request.getValuationDate());
        if (request.getConditionStatus() != null) collateral.setConditionStatus(request.getConditionStatus());
        if (request.getDescription() != null) collateral.setDescription(request.getDescription());
        if (request.getAssetDetails() != null) collateral.setAssetDetails(request.getAssetDetails());

        return collateralMapper.toResponse(collateralRepository.save(collateral));
    }

    @Override
    @Transactional
    public void deleteCollateral(Long id) {
        collateralRepository.delete(findCollateralById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralTypeResponse> getAllCollateralTypes() {
        return collateralTypeRepository.findAll().stream()
                .map(collateralMapper::toTypeResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralStatusResponse> getAllCollateralStatuses() {
        return collateralStatusRepository.findAll().stream()
                .map(collateralMapper::toStatusResponse)
                .toList();
    }

    @Override
    @Transactional
    public CollateralDocumentResponse uploadDocument(Long collateralId, String documentType, MultipartFile file) throws IOException {
        Collateral collateral = findCollateralById(collateralId);

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        if (documentType == null || documentType.isBlank()) {
            throw new BadRequestException("Document type is required");
        }

        String filePath = fileStorageService.storeFile(file, "collaterals/" + collateralId);

        CollateralDocument document = new CollateralDocument();
        document.setCollateral(collateral);
        document.setDocumentType(documentType);
        document.setOriginalFileName(file.getOriginalFilename());
        document.setStoredFileName(filePath);
        document.setFilePath(filePath);
        document.setMimeType(file.getContentType());
        document.setFileSize(file.getSize());

        return collateralMapper.toDocumentResponse(collateralDocumentRepository.save(document));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralDocumentResponse> getDocumentsByCollateralId(Long collateralId) {
        findCollateralById(collateralId);
        return collateralDocumentRepository.findByCollateralIdOrderByUploadedAtDesc(collateralId).stream()
                .map(collateralMapper::toDocumentResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId) {
        CollateralDocument document = collateralDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        fileStorageService.deleteFile(document.getFilePath());
        collateralDocumentRepository.delete(document);
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private Collateral findCollateralById(Long id) {
        return collateralRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collateral not found"));
    }

    private CollateralType findCollateralTypeById(Long id) {
        return collateralTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collateral type not found"));
    }

    private CollateralStatus findCollateralStatusById(Long id) {
        return collateralStatusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collateral status not found"));
    }

    private String generateCollateralNumber() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String collateralNumber = numberSequenceService.generate(
                    NumberSequenceService.COLLATERAL_SEQUENCE,
                    null,
                    null
            );
            if (!collateralRepository.existsByCollateralNumber(collateralNumber)) {
                return collateralNumber;
            }
        }
        throw new BadRequestException("Unable to generate a unique collateral number");
    }

    private void validateCreateRequest(CreateCollateralRequest request) {
        if (request == null) throw new BadRequestException("Collateral request is required");
        if (request.getLoanId() == null) throw new BadRequestException("Loan is required");
        if (request.getCollateralTypeId() == null) throw new BadRequestException("Collateral type is required");
        if (request.getCollateralName() == null || request.getCollateralName().isBlank()) {
            throw new BadRequestException("Collateral name is required");
        }
        if (request.getEstimatedValue() == null || request.getEstimatedValue().signum() <= 0) {
            throw new BadRequestException("Estimated value must be greater than 0");
        }
        if (request.getValuationDate() == null) {
            throw new BadRequestException("Valuation date is required");
        }
    }
}
