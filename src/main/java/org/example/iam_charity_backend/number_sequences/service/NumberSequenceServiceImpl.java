package org.example.iam_charity_backend.number_sequences.service;

import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.number_sequences.dto.request.CreateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.request.UpdateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequencePreviewResponse;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequenceResponse;
import org.example.iam_charity_backend.number_sequences.entity.NumberSequence;
import org.example.iam_charity_backend.number_sequences.mapper.NumberSequenceMapper;
import org.example.iam_charity_backend.number_sequences.repository.NumberSequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NumberSequenceServiceImpl implements NumberSequenceService {

    private final NumberSequenceRepository numberSequenceRepository;
    private final BranchRepository branchRepository;
    private final NumberSequenceMapper numberSequenceMapper;
    private final NumberSequenceFormatter numberSequenceFormatter;

    public NumberSequenceServiceImpl(
            NumberSequenceRepository numberSequenceRepository,
            BranchRepository branchRepository,
            NumberSequenceMapper numberSequenceMapper,
            NumberSequenceFormatter numberSequenceFormatter
    ) {
        this.numberSequenceRepository = numberSequenceRepository;
        this.branchRepository = branchRepository;
        this.numberSequenceMapper = numberSequenceMapper;
        this.numberSequenceFormatter = numberSequenceFormatter;
    }

    @Override
    @Transactional
    public NumberSequenceResponse create(CreateNumberSequenceRequest request) {
        validateCreateRequest(request);
        validateUnique(request.getSequenceName(), request.getBranchId(), null);

        NumberSequence sequence = numberSequenceMapper.toEntity(request);
        sequence.setSequenceName(normalizeSequenceName(request.getSequenceName()));
        sequence.setCurrentValue(resolveCurrentValue(request.getPattern(), request.getCurrentValue()));
        if (request.getBranchId() != null) {
            sequence.setBranch(findBranchById(request.getBranchId()));
        }
        return numberSequenceMapper.toResponse(numberSequenceRepository.save(sequence));
    }

    @Override
    @Transactional
    public NumberSequenceResponse update(Long id, UpdateNumberSequenceRequest request) {
        if (request == null) {
            throw new BadRequestException("Number sequence request is required");
        }
        NumberSequence sequence = findSequenceById(id);
        validateUpdateRequest(request);

        String sequenceName = request.getSequenceName() == null
                ? sequence.getSequenceName()
                : normalizeSequenceName(request.getSequenceName());
        Long branchId = request.getBranchId() == null
                ? (sequence.getBranch() == null ? null : sequence.getBranch().getId())
                : request.getBranchId();
        validateUnique(sequenceName, branchId, id);

        numberSequenceMapper.updateEntity(sequence, request);
        sequence.setSequenceName(sequenceName);
        if (request.getPattern() != null && request.getCurrentValue() == null) {
            sequence.setCurrentValue(numberSequenceFormatter.extractFirstUniqueValue(request.getPattern()));
        }
        if (request.getBranchId() != null) {
            sequence.setBranch(findBranchById(request.getBranchId()));
        }
        return numberSequenceMapper.toResponse(numberSequenceRepository.save(sequence));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        numberSequenceRepository.delete(findSequenceById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public NumberSequenceResponse findById(Long id) {
        return numberSequenceMapper.toResponse(findSequenceById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NumberSequenceResponse> findAll() {
        return numberSequenceRepository.findAll().stream()
                .map(numberSequenceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NumberSequencePreviewResponse preview(String sequenceName, Long branchId, NumberSequenceContext context) {
        NumberSequence sequence = findSequence(normalizeSequenceName(sequenceName), branchId);
        return toPreview(sequence, context);
    }

    @Override
    @Transactional
    public String generate(String sequenceName, Long branchId, NumberSequenceContext context) {
        NumberSequence sequence = lockSequence(normalizeSequenceName(sequenceName), branchId);
        if (Boolean.FALSE.equals(sequence.getActive())) {
            throw new BadRequestException("Number sequence is inactive");
        }
        String generated = numberSequenceFormatter.format(sequence.getPattern(), sequence.getCurrentValue(), context);
        sequence.setCurrentValue(sequence.getCurrentValue() + sequence.getIncrementBy());
        numberSequenceRepository.save(sequence);
        return generated;
    }

    private NumberSequencePreviewResponse toPreview(NumberSequence sequence, NumberSequenceContext context) {
        NumberSequencePreviewResponse response = new NumberSequencePreviewResponse();
        response.setSequenceName(sequence.getSequenceName());
        response.setBranchId(sequence.getBranch() == null ? null : sequence.getBranch().getId());
        response.setPattern(sequence.getPattern());
        response.setNextValue(sequence.getCurrentValue());
        response.setNextNumber(numberSequenceFormatter.format(sequence.getPattern(), sequence.getCurrentValue(), context));
        return response;
    }

    private NumberSequence findSequence(String sequenceName, Long branchId) {
        if (branchId != null) {
            return numberSequenceRepository.findBySequenceNameAndBranchId(sequenceName, branchId)
                    .or(() -> numberSequenceRepository.findBySequenceNameAndBranchIsNull(sequenceName))
                    .orElseThrow(() -> new ResourceNotFoundException("Number sequence not found"));
        }
        return numberSequenceRepository.findBySequenceNameAndBranchIsNull(sequenceName)
                .orElseThrow(() -> new ResourceNotFoundException("Number sequence not found"));
    }

    private NumberSequence lockSequence(String sequenceName, Long branchId) {
        if (branchId != null) {
            return numberSequenceRepository.lockBySequenceNameAndBranchId(sequenceName, branchId)
                    .or(() -> numberSequenceRepository.lockBySequenceNameAndBranchIsNull(sequenceName))
                    .orElseThrow(() -> new ResourceNotFoundException("Number sequence not found"));
        }
        return numberSequenceRepository.lockBySequenceNameAndBranchIsNull(sequenceName)
                .orElseThrow(() -> new ResourceNotFoundException("Number sequence not found"));
    }

    private NumberSequence findSequenceById(Long id) {
        return numberSequenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Number sequence not found"));
    }

    private Branch findBranchById(Long branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private void validateCreateRequest(CreateNumberSequenceRequest request) {
        if (request == null) {
            throw new BadRequestException("Number sequence request is required");
        }
        if (!hasText(request.getSequenceName())) {
            throw new BadRequestException("Sequence name is required");
        }
        if (!hasText(request.getPattern())) {
            throw new BadRequestException("Sequence pattern is required");
        }
        if (request.getIncrementBy() != null && request.getIncrementBy() < 1) {
            throw new BadRequestException("Increment must be greater than 0");
        }
    }

    private void validateUpdateRequest(UpdateNumberSequenceRequest request) {
        if (request.getSequenceName() != null && !hasText(request.getSequenceName())) {
            throw new BadRequestException("Sequence name cannot be empty");
        }
        if (request.getPattern() != null && !hasText(request.getPattern())) {
            throw new BadRequestException("Sequence pattern cannot be empty");
        }
        if (request.getIncrementBy() != null && request.getIncrementBy() < 1) {
            throw new BadRequestException("Increment must be greater than 0");
        }
    }

    private void validateUnique(String sequenceName, Long branchId, Long id) {
        boolean exists = branchId == null
                ? (id == null
                        ? numberSequenceRepository.existsBySequenceNameAndBranchIsNull(sequenceName)
                        : numberSequenceRepository.existsBySequenceNameAndBranchIsNullAndIdNot(sequenceName, id))
                : (id == null
                        ? numberSequenceRepository.existsBySequenceNameAndBranchId(sequenceName, branchId)
                        : numberSequenceRepository.existsBySequenceNameAndBranchIdAndIdNot(sequenceName, branchId, id));
        if (exists) {
            throw new BadRequestException("Number sequence already exists");
        }
    }

    private Long resolveCurrentValue(String pattern, Long currentValue) {
        if (currentValue != null) {
            return currentValue;
        }
        return numberSequenceFormatter.extractFirstUniqueValue(pattern);
    }

    private String normalizeSequenceName(String sequenceName) {
        if (!hasText(sequenceName)) {
            throw new BadRequestException("Sequence name is required");
        }
        return sequenceName.trim().toUpperCase();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
