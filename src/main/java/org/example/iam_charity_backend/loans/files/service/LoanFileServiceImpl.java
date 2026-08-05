package org.example.iam_charity_backend.loans.files.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.files.dto.request.CreateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.MoveLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileAuditLogResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileFolderResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileTreeResponse;
import org.example.iam_charity_backend.loans.files.entity.LoanFile;
import org.example.iam_charity_backend.loans.files.entity.LoanFileAuditLog;
import org.example.iam_charity_backend.loans.files.entity.LoanFileFolder;
import org.example.iam_charity_backend.loans.files.repository.LoanFileAuditLogRepository;
import org.example.iam_charity_backend.loans.files.repository.LoanFileFolderRepository;
import org.example.iam_charity_backend.loans.files.repository.LoanFileRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LoanFileServiceImpl implements LoanFileService {

    private static final String ROOT_FOLDER_NAME = "Loan Files";
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg");
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of("exe", "sh", "bat", "php", "js", "jar");

    private final LoanRepository loanRepository;
    private final LoanFileFolderRepository folderRepository;
    private final LoanFileRepository fileRepository;
    private final LoanFileAuditLogRepository auditLogRepository;
    private final FileStorageService fileStorageService;

    @Value("${app.loan-files.max-size-bytes:10485760}")
    private long maxFileSizeBytes;

    public LoanFileServiceImpl(
            LoanRepository loanRepository,
            LoanFileFolderRepository folderRepository,
            LoanFileRepository fileRepository,
            LoanFileAuditLogRepository auditLogRepository,
            FileStorageService fileStorageService
    ) {
        this.loanRepository = loanRepository;
        this.folderRepository = folderRepository;
        this.fileRepository = fileRepository;
        this.auditLogRepository = auditLogRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public LoanFileTreeResponse getTree(Long loanId) {
        Loan loan = findLoan(loanId);
        LoanFileFolder root = ensureRootFolder(loan);
        LoanFileTreeResponse response = new LoanFileTreeResponse();
        response.setLoanId(loanId);
        response.setRoot(buildTree(root));
        return response;
    }

    @Override
    @Transactional
    public LoanFileFolderResponse createFolder(Long loanId, CreateLoanFileFolderRequest request) {
        if (request == null) throw new BadRequestException("Folder request is required");
        String name = requireName(request.getName());
        Loan loan = findLoan(loanId);
        LoanFileFolder parent = request.getParentFolderId() == null
                ? ensureRootFolder(loan)
                : findFolderForLoan(loanId, request.getParentFolderId());
        rejectDuplicateFolderName(loanId, parent.getId(), name, null);

        LoanFileFolder folder = new LoanFileFolder();
        folder.setLoan(loan);
        folder.setParentFolder(parent);
        folder.setName(name);
        folder.setDescription(request.getDescription());
        folder.setCreatedBy(request.getCreatedBy());
        LoanFileFolder saved = folderRepository.save(folder);
        audit(loan, saved.getId(), null, "FOLDER_CREATED", "Folder created: " + saved.getName(), request.getCreatedBy());
        return toFolderResponse(saved);
    }

    @Override
    @Transactional
    public LoanFileFolderResponse updateFolder(Long loanId, Long folderId, UpdateLoanFileFolderRequest request) {
        if (request == null) throw new BadRequestException("Folder request is required");
        LoanFileFolder folder = findFolderForLoan(loanId, folderId);
        if (Boolean.TRUE.equals(folder.getRoot())) {
            throw new BadRequestException("Root folder cannot be renamed");
        }
        if (request.getName() != null) {
            String name = requireName(request.getName());
            Long parentId = folder.getParentFolder() == null ? null : folder.getParentFolder().getId();
            rejectDuplicateFolderName(loanId, parentId, name, folder.getId());
            folder.setName(name);
        }
        if (request.getDescription() != null) {
            folder.setDescription(request.getDescription());
        }
        LoanFileFolder saved = folderRepository.save(folder);
        audit(saved.getLoan(), saved.getId(), null, "FOLDER_RENAMED", "Folder updated: " + saved.getName(), request.getUpdatedBy());
        return toFolderResponse(saved);
    }

    @Override
    @Transactional
    public void deleteFolder(Long loanId, Long folderId, Long deletedBy) {
        LoanFileFolder folder = findFolderForLoan(loanId, folderId);
        if (Boolean.TRUE.equals(folder.getRoot())) {
            throw new BadRequestException("Root folder cannot be deleted");
        }
        if (folderRepository.countByParentFolderIdAndActiveTrue(folderId) > 0) {
            throw new BadRequestException("Folder contains subfolders and cannot be deleted");
        }
        if (fileRepository.countByFolderIdAndDeletedFalse(folderId) > 0) {
            throw new BadRequestException("Folder contains files and cannot be deleted");
        }
        folder.setActive(false);
        folderRepository.save(folder);
        audit(folder.getLoan(), folderId, null, "FOLDER_DELETED", "Folder deleted: " + folder.getName(), deletedBy);
    }

    @Override
    @Transactional
    public List<LoanFileResponse> uploadFiles(Long loanId, Long folderId, List<MultipartFile> files, String description, String documentType, Long uploadedBy) throws IOException {
        Loan loan = findLoan(loanId);
        LoanFileFolder folder = findFolderForLoan(loanId, folderId);
        List<MultipartFile> uploadFiles = nonEmptyFiles(files);
        if (uploadFiles.isEmpty()) {
            throw new BadRequestException("At least one file is required");
        }

        List<LoanFileResponse> responses = new ArrayList<>();
        for (MultipartFile file : uploadFiles) {
            validateUpload(file);
            String storagePath = fileStorageService.storeFile(file, "loans/" + loanId + "/" + folderId);
            LoanFile loanFile = new LoanFile();
            loanFile.setLoan(loan);
            loanFile.setFolder(folder);
            loanFile.setOriginalFileName(file.getOriginalFilename());
            loanFile.setStoredFileName(lastPathSegment(storagePath));
            loanFile.setStoragePath(storagePath);
            loanFile.setMimeType(file.getContentType());
            loanFile.setFileExtension(extension(file.getOriginalFilename()));
            loanFile.setFileSize(file.getSize());
            loanFile.setDescription(description);
            loanFile.setDocumentType(documentType);
            loanFile.setUploadedBy(uploadedBy);
            LoanFile saved = fileRepository.save(loanFile);
            audit(loan, folderId, saved.getId(), "FILE_UPLOADED", "File uploaded: " + saved.getOriginalFileName(), uploadedBy);
            responses.add(toFileResponse(saved));
        }
        return responses;
    }

    @Override
    @Transactional
    public LoanFileResponse updateFile(Long loanId, Long fileId, UpdateLoanFileRequest request) {
        if (request == null) throw new BadRequestException("File request is required");
        LoanFile file = findFileForLoan(loanId, fileId);
        if (request.getDisplayName() != null && !request.getDisplayName().isBlank()) {
            file.setOriginalFileName(request.getDisplayName().trim());
        }
        if (request.getDescription() != null) file.setDescription(request.getDescription());
        if (request.getDocumentType() != null) file.setDocumentType(request.getDocumentType());
        LoanFile saved = fileRepository.save(file);
        audit(saved.getLoan(), saved.getFolder().getId(), saved.getId(), "FILE_RENAMED", "File updated: " + saved.getOriginalFileName(), request.getUpdatedBy());
        return toFileResponse(saved);
    }

    @Override
    @Transactional
    public LoanFileResponse moveFile(Long loanId, Long fileId, MoveLoanFileRequest request) {
        if (request == null || request.getDestinationFolderId() == null) {
            throw new BadRequestException("Destination folder is required");
        }
        LoanFile file = findFileForLoan(loanId, fileId);
        LoanFileFolder destination = findFolderForLoan(loanId, request.getDestinationFolderId());
        file.setFolder(destination);
        LoanFile saved = fileRepository.save(file);
        audit(saved.getLoan(), destination.getId(), saved.getId(), "FILE_MOVED", "File moved to folder: " + destination.getName(), request.getMovedBy());
        return toFileResponse(saved);
    }

    @Override
    @Transactional
    public void deleteFile(Long loanId, Long fileId, Long deletedBy) {
        LoanFile file = findFileForLoan(loanId, fileId);
        file.setDeleted(true);
        file.setDeletedBy(deletedBy);
        file.setDeletedAt(LocalDateTime.now());
        fileRepository.save(file);
        audit(file.getLoan(), file.getFolder().getId(), file.getId(), "FILE_DELETED", "File deleted: " + file.getOriginalFileName(), deletedBy);
    }

    @Override
    @Transactional
    public LoanFileDownload getDownload(Long loanId, Long fileId) throws IOException {
        LoanFile file = findFileForLoan(loanId, fileId);
        try {
            Path path = Paths.get(file.getStoragePath().startsWith("/") ? file.getStoragePath().substring(1) : file.getStoragePath());
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Stored file not found");
            }
            audit(file.getLoan(), file.getFolder().getId(), file.getId(), "FILE_DOWNLOADED", "File downloaded: " + file.getOriginalFileName(), null);
            return new LoanFileDownload(resource, file.getOriginalFileName(), file.getMimeType());
        } catch (MalformedURLException exception) {
            throw new BadRequestException("Invalid stored file path");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanFileAuditLogResponse> getAuditLogs(Long loanId, Long folderId, Long fileId, String action) {
        findLoan(loanId);
        return auditLogRepository.findFiltered(loanId, folderId, fileId, normalizeAction(action)).stream()
                .map(this::toAuditLogResponse)
                .toList();
    }

    private LoanFileFolder ensureRootFolder(Loan loan) {
        return folderRepository.findByLoanIdAndRootTrueAndActiveTrue(loan.getId())
                .orElseGet(() -> {
                    LoanFileFolder root = new LoanFileFolder();
                    root.setLoan(loan);
                    root.setName(ROOT_FOLDER_NAME);
                    root.setRoot(true);
                    root.setActive(true);
                    return folderRepository.save(root);
                });
    }

    private LoanFileFolderResponse buildTree(LoanFileFolder root) {
        List<LoanFileFolder> folders = folderRepository.findByLoanIdAndActiveTrueOrderByNameAsc(root.getLoan().getId());
        List<LoanFile> files = fileRepository.findByLoanIdAndDeletedFalseOrderByOriginalFileNameAsc(root.getLoan().getId());
        Map<Long, List<LoanFileFolder>> foldersByParent = folders.stream()
                .filter(folder -> folder.getParentFolder() != null)
                .collect(Collectors.groupingBy(folder -> folder.getParentFolder().getId()));
        Map<Long, List<LoanFile>> filesByFolder = files.stream()
                .collect(Collectors.groupingBy(file -> file.getFolder().getId()));
        return buildFolderNode(root, foldersByParent, filesByFolder);
    }

    private LoanFileFolderResponse buildFolderNode(LoanFileFolder folder, Map<Long, List<LoanFileFolder>> foldersByParent, Map<Long, List<LoanFile>> filesByFolder) {
        LoanFileFolderResponse response = toFolderResponse(folder);
        response.setFolders(foldersByParent.getOrDefault(folder.getId(), List.of()).stream()
                .sorted(Comparator.comparing(LoanFileFolder::getName, String.CASE_INSENSITIVE_ORDER))
                .map(child -> buildFolderNode(child, foldersByParent, filesByFolder))
                .toList());
        response.setFiles(filesByFolder.getOrDefault(folder.getId(), List.of()).stream()
                .map(this::toFileResponse)
                .toList());
        return response;
    }

    private Loan findLoan(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private LoanFileFolder findFolderForLoan(Long loanId, Long folderId) {
        LoanFileFolder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
        if (!folder.getLoan().getId().equals(loanId) || !Boolean.TRUE.equals(folder.getActive())) {
            throw new ResourceNotFoundException("Folder not found for loan");
        }
        return folder;
    }

    private LoanFile findFileForLoan(Long loanId, Long fileId) {
        LoanFile file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
        if (!file.getLoan().getId().equals(loanId) || Boolean.TRUE.equals(file.getDeleted())) {
            throw new ResourceNotFoundException("File not found for loan");
        }
        return file;
    }

    private void rejectDuplicateFolderName(Long loanId, Long parentFolderId, String name, Long excludeFolderId) {
        if (folderRepository.existsDuplicateName(loanId, parentFolderId, name, excludeFolderId)) {
            throw new BadRequestException("A folder with this name already exists in the selected folder");
        }
    }

    private String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Folder name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 150) {
            throw new BadRequestException("Folder name cannot exceed 150 characters");
        }
        return trimmed;
    }

    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new BadRequestException("File exceeds maximum allowed size");
        }
        String extension = extension(file.getOriginalFilename());
        if (extension == null || BLOCKED_EXTENSIONS.contains(extension) || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("File type is not allowed");
        }
    }

    private List<MultipartFile> nonEmptyFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) return List.of();
        return files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();
    }

    private String extension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return null;
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String lastPathSegment(String path) {
        if (path == null || path.isBlank()) return null;
        int lastSlash = path.lastIndexOf('/');
        return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
    }

    private LoanFileFolderResponse toFolderResponse(LoanFileFolder folder) {
        LoanFileFolderResponse response = new LoanFileFolderResponse();
        response.setId(folder.getId());
        response.setLoanId(folder.getLoan().getId());
        response.setParentFolderId(folder.getParentFolder() == null ? null : folder.getParentFolder().getId());
        response.setName(folder.getName());
        response.setDescription(folder.getDescription());
        response.setRoot(folder.getRoot());
        response.setActive(folder.getActive());
        response.setCreatedBy(folder.getCreatedBy());
        response.setCreatedAt(folder.getCreatedAt());
        response.setUpdatedAt(folder.getUpdatedAt());
        return response;
    }

    private LoanFileResponse toFileResponse(LoanFile file) {
        LoanFileResponse response = new LoanFileResponse();
        response.setId(file.getId());
        response.setLoanId(file.getLoan().getId());
        response.setFolderId(file.getFolder().getId());
        response.setOriginalFileName(file.getOriginalFileName());
        response.setStoredFileName(file.getStoredFileName());
        response.setStoragePath(file.getStoragePath());
        response.setMimeType(file.getMimeType());
        response.setFileExtension(file.getFileExtension());
        response.setFileSize(file.getFileSize());
        response.setDescription(file.getDescription());
        response.setDocumentType(file.getDocumentType());
        response.setUploadedBy(file.getUploadedBy());
        response.setUploadedAt(file.getUploadedAt());
        response.setUpdatedAt(file.getUpdatedAt());
        return response;
    }

    private void audit(Loan loan, Long folderId, Long fileId, String action, String details, Long performedBy) {
        LoanFileAuditLog log = new LoanFileAuditLog();
        log.setLoan(loan);
        log.setFolderId(folderId);
        log.setFileId(fileId);
        log.setAction(action);
        log.setDetails(details);
        log.setPerformedBy(performedBy);
        auditLogRepository.save(log);
    }

    private String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            return null;
        }
        return action.trim().toUpperCase(Locale.ROOT);
    }

    private LoanFileAuditLogResponse toAuditLogResponse(LoanFileAuditLog log) {
        LoanFileAuditLogResponse response = new LoanFileAuditLogResponse();
        response.setId(log.getId());
        response.setLoanId(log.getLoan().getId());
        response.setFolderId(log.getFolderId());
        response.setFileId(log.getFileId());
        response.setAction(log.getAction());
        response.setDetails(log.getDetails());
        response.setPerformedBy(log.getPerformedBy());
        response.setPerformedAt(log.getPerformedAt());
        return response;
    }
}
