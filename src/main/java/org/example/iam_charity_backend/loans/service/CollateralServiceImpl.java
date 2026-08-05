package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.loans.dto.request.CreateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralImageResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralStatusResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralTypeResponse;
import org.example.iam_charity_backend.loans.entity.Collateral;
import org.example.iam_charity_backend.loans.entity.CollateralDocument;
import org.example.iam_charity_backend.loans.entity.CollateralImage;
import org.example.iam_charity_backend.loans.entity.CollateralStatus;
import org.example.iam_charity_backend.loans.entity.CollateralType;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.mapper.CollateralMapper;
import org.example.iam_charity_backend.loans.repository.CollateralDocumentRepository;
import org.example.iam_charity_backend.loans.repository.CollateralImageRepository;
import org.example.iam_charity_backend.loans.repository.CollateralRepository;
import org.example.iam_charity_backend.loans.repository.CollateralStatusRepository;
import org.example.iam_charity_backend.loans.repository.CollateralTypeRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CollateralServiceImpl implements CollateralService {

    private static final int MAX_COLLATERAL_IMAGES = 5;

    private final CollateralRepository collateralRepository;
    private final CollateralTypeRepository collateralTypeRepository;
    private final CollateralStatusRepository collateralStatusRepository;
    private final CollateralDocumentRepository collateralDocumentRepository;
    private final CollateralImageRepository collateralImageRepository;
    private final LoanRepository loanRepository;
    private final CollateralMapper collateralMapper;
    private final NumberSequenceService numberSequenceService;
    private final FileStorageService fileStorageService;

    public CollateralServiceImpl(
            CollateralRepository collateralRepository,
            CollateralTypeRepository collateralTypeRepository,
            CollateralStatusRepository collateralStatusRepository,
            CollateralDocumentRepository collateralDocumentRepository,
            CollateralImageRepository collateralImageRepository,
            LoanRepository loanRepository,
            CollateralMapper collateralMapper,
            NumberSequenceService numberSequenceService,
            FileStorageService fileStorageService
    ) {
        this.collateralRepository = collateralRepository;
        this.collateralTypeRepository = collateralTypeRepository;
        this.collateralStatusRepository = collateralStatusRepository;
        this.collateralDocumentRepository = collateralDocumentRepository;
        this.collateralImageRepository = collateralImageRepository;
        this.loanRepository = loanRepository;
        this.collateralMapper = collateralMapper;
        this.numberSequenceService = numberSequenceService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public CollateralResponse createCollateral(CreateCollateralRequest request) {
        return createCollateralEntity(request, null, null, null);
    }

    @Override
    @Transactional
    public CollateralResponse createCollateral(CreateCollateralRequest request, List<MultipartFile> collateralImages, List<MultipartFile> documents, List<String> documentNames) throws IOException {
        return createCollateralEntity(request, collateralImages, documents, documentNames);
    }

    private CollateralResponse createCollateralEntity(CreateCollateralRequest request, List<MultipartFile> collateralImages, List<MultipartFile> documents, List<String> documentNames) {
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
        collateral.setCollateralImagePath(request.getCollateralImagePath());
        collateral.setAssetDetails(request.getAssetDetails());

        try {
            Collateral savedCollateral = collateralRepository.save(collateral);
            List<CollateralImageResponse> savedImages = saveImages(savedCollateral, collateralImages);
            if (!savedImages.isEmpty()) {
                savedCollateral.setCollateralImagePath(savedImages.get(0).getFilePath());
                collateralRepository.save(savedCollateral);
            }
            List<CollateralDocumentResponse> savedDocuments = saveDocuments(savedCollateral, documents, documentNames);
            CollateralResponse response = collateralMapper.toResponse(savedCollateral);
            response.setImages(savedImages);
            response.setDocuments(savedDocuments);
            return response;
        } catch (IOException exception) {
            throw new BadRequestException("Unable to store collateral file: " + exception.getMessage());
        }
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
        return mapWithDocuments(findCollateralById(id));
    }

    @Override
    @Transactional
    public CollateralResponse updateCollateral(Long id, UpdateCollateralRequest request) {
        return updateCollateralEntity(id, request, null, null, null);
    }

    @Override
    @Transactional
    public CollateralResponse updateCollateral(Long id, UpdateCollateralRequest request, List<MultipartFile> collateralImages, List<MultipartFile> documents, List<String> documentNames) throws IOException {
        return updateCollateralEntity(id, request, collateralImages, documents, documentNames);
    }

    private CollateralResponse updateCollateralEntity(Long id, UpdateCollateralRequest request, List<MultipartFile> collateralImages, List<MultipartFile> documents, List<String> documentNames) {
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
        if (request.getCollateralImagePath() != null) collateral.setCollateralImagePath(request.getCollateralImagePath());
        if (request.getAssetDetails() != null) collateral.setAssetDetails(request.getAssetDetails());

        try {
            Collateral savedCollateral = collateralRepository.save(collateral);
            List<CollateralImageResponse> savedImages = saveImages(savedCollateral, collateralImages);
            if (savedCollateral.getCollateralImagePath() == null && !savedImages.isEmpty()) {
                savedCollateral.setCollateralImagePath(savedImages.get(0).getFilePath());
                collateralRepository.save(savedCollateral);
            }
            saveDocuments(savedCollateral, documents, documentNames);
            CollateralResponse response = mapWithDocuments(savedCollateral);
            response.setImages(getImagesByCollateralId(savedCollateral.getId()));
            return response;
        } catch (IOException exception) {
            throw new BadRequestException("Unable to store collateral file: " + exception.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteCollateral(Long id) {
        Collateral collateral = findCollateralById(id);
        getImagesByCollateralId(id).forEach(image -> fileStorageService.deleteFile(image.getFilePath()));
        getDocumentsByCollateralId(id).forEach(document -> fileStorageService.deleteFile(document.getFilePath()));
        collateralImageRepository.deleteByCollateralId(id);
        collateralDocumentRepository.deleteByCollateralId(id);
        collateralRepository.delete(collateral);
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
    public CollateralDocumentResponse uploadDocument(Long collateralId, String documentName, MultipartFile file) throws IOException {
        Collateral collateral = findCollateralById(collateralId);

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }

        String filePath = fileStorageService.storeFile(file, "collaterals/" + collateralId);

        return collateralMapper.toDocumentResponse(saveDocument(collateral, resolveDocumentName(documentName, file), file, filePath));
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

    @Override
    @Transactional
    public CollateralImageResponse uploadImage(Long collateralId, MultipartFile file) throws IOException {
        Collateral collateral = findCollateralById(collateralId);
        List<CollateralImageResponse> images = saveImages(collateral, List.of(file));
        if (images.isEmpty()) {
            throw new BadRequestException("Image file is required");
        }
        if (collateral.getCollateralImagePath() == null) {
            collateral.setCollateralImagePath(images.get(0).getFilePath());
            collateralRepository.save(collateral);
        }
        return images.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollateralImageResponse> getImagesByCollateralId(Long collateralId) {
        findCollateralById(collateralId);
        return collateralImageRepository.findByCollateralIdOrderByUploadedAtDesc(collateralId).stream()
                .map(collateralMapper::toImageResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteImage(Long imageId) {
        CollateralImage image = collateralImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Collateral image not found"));
        fileStorageService.deleteFile(image.getFilePath());
        collateralImageRepository.delete(image);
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

    private String storeCollateralImage(MultipartFile file, Long collateralId) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new BadRequestException("Collateral image must be an image file");
        }
        return fileStorageService.storeFile(file, "collaterals/" + collateralId + "/images");
    }

    private List<CollateralImageResponse> saveImages(Collateral collateral, List<MultipartFile> images) throws IOException {
        List<MultipartFile> validImages = nonEmptyFiles(images);
        if (validImages.isEmpty()) {
            return List.of();
        }
        long existingImageCount = collateralImageRepository.countByCollateralId(collateral.getId());
        if (existingImageCount + validImages.size() > MAX_COLLATERAL_IMAGES) {
            throw new BadRequestException("A collateral can have a maximum of 5 images");
        }

        List<CollateralImageResponse> responses = new ArrayList<>();
        for (MultipartFile file : validImages) {
            String filePath = storeCollateralImage(file, collateral.getId());
            CollateralImage image = new CollateralImage();
            image.setCollateral(collateral);
            image.setOriginalFileName(file.getOriginalFilename());
            image.setStoredFileName(filePath);
            image.setFilePath(filePath);
            image.setMimeType(file.getContentType());
            image.setFileSize(file.getSize());
            responses.add(collateralMapper.toImageResponse(collateralImageRepository.save(image)));
        }
        return responses;
    }

    private List<MultipartFile> nonEmptyFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }
        return files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();
    }

    private List<CollateralDocumentResponse> saveDocuments(Collateral collateral, List<MultipartFile> documents, List<String> documentNames) throws IOException {
        List<CollateralDocumentResponse> responses = new ArrayList<>();
        if (documents == null || documents.isEmpty()) {
            return responses;
        }
        for (int index = 0; index < documents.size(); index++) {
            MultipartFile file = documents.get(index);
            if (file == null || file.isEmpty()) {
                continue;
            }
            String filePath = fileStorageService.storeFile(file, "collaterals/" + collateral.getId());
            responses.add(collateralMapper.toDocumentResponse(saveDocument(collateral, resolveDocumentName(documentNames, index, file), file, filePath)));
        }
        return responses;
    }

    private CollateralDocument saveDocument(Collateral collateral, String documentName, MultipartFile file, String filePath) {
        CollateralDocument document = new CollateralDocument();
        document.setCollateral(collateral);
        document.setDocumentName(documentName);
        document.setOriginalFileName(file.getOriginalFilename());
        document.setStoredFileName(filePath);
        document.setFilePath(filePath);
        document.setMimeType(file.getContentType());
        document.setFileSize(file.getSize());
        return collateralDocumentRepository.save(document);
    }

    private String resolveDocumentName(List<String> documentNames, int index, MultipartFile file) {
        if (documentNames != null && index < documentNames.size()) {
            return resolveDocumentName(documentNames.get(index), file);
        }
        return resolveDocumentName(null, file);
    }

    private String resolveDocumentName(String documentName, MultipartFile file) {
        if (documentName != null && !documentName.isBlank()) {
            return documentName;
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && !originalFilename.isBlank()) {
            return originalFilename;
        }
        return "Collateral Document";
    }

    private CollateralResponse mapWithDocuments(Collateral collateral) {
        CollateralResponse response = collateralMapper.toResponse(collateral);
        response.setImages(collateralImageRepository.findByCollateralIdOrderByUploadedAtDesc(collateral.getId()).stream()
                .map(collateralMapper::toImageResponse)
                .toList());
        response.setDocuments(collateralDocumentRepository.findByCollateralIdOrderByUploadedAtDesc(collateral.getId()).stream()
                .map(collateralMapper::toDocumentResponse)
                .toList());
        return response;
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
