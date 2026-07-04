package org.example.iam_charity_backend.disbursers.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.disbursers.dto.request.CreateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.request.UpdateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.response.DisburserResponse;
import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.example.iam_charity_backend.disbursers.mapper.DisburserMapper;
import org.example.iam_charity_backend.disbursers.repository.DisburserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DisburserServiceImpl implements DisburserService {

    private final DisburserRepository disburserRepository;
    private final DisburserMapper disburserMapper;

    public DisburserServiceImpl(DisburserRepository disburserRepository, DisburserMapper disburserMapper) {
        this.disburserRepository = disburserRepository;
        this.disburserMapper = disburserMapper;
    }

    @Override
    @Transactional
    public DisburserResponse createDisburser(CreateDisburserRequest request) {
        validateCreateRequest(request);
        Disburser disburser = disburserMapper.toEntity(request);
        return disburserMapper.toResponse(disburserRepository.save(disburser));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DisburserResponse> getAllDisbursers(int page, int size) {
        Page<Disburser> disbursers = disburserRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<DisburserResponse> content = disbursers.stream()
                .map(disburserMapper::toResponse)
                .toList();
        return PageResponse.from(disbursers, content);
    }

    @Override
    @Transactional(readOnly = true)
    public DisburserResponse getDisburserById(Long id) {
        return disburserMapper.toResponse(findDisburserById(id));
    }

    @Override
    @Transactional
    public DisburserResponse updateDisburser(Long id, UpdateDisburserRequest request) {
        Disburser disburser = findDisburserById(id);
        validateUpdateRequest(request);
        disburserMapper.updateEntity(disburser, request);
        return disburserMapper.toResponse(disburserRepository.save(disburser));
    }

    @Override
    @Transactional
    public void deleteDisburser(Long id) {
        Disburser disburser = findDisburserById(id);
        disburserRepository.delete(disburser);
    }

    private Disburser findDisburserById(Long id) {
        return disburserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disburser not found"));
    }

    private void validateCreateRequest(CreateDisburserRequest request) {
        if (request == null) {
            throw new BadRequestException("Disburser request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Disburser name is required");
        }
    }

    private void validateUpdateRequest(UpdateDisburserRequest request) {
        if (request == null) {
            throw new BadRequestException("Disburser request is required");
        }
        if (request.getName() != null && !hasText(request.getName())) {
            throw new BadRequestException("Disburser name cannot be empty");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
