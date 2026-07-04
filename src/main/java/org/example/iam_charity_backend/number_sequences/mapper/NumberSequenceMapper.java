package org.example.iam_charity_backend.number_sequences.mapper;

import org.example.iam_charity_backend.number_sequences.dto.request.CreateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.request.UpdateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequenceResponse;
import org.example.iam_charity_backend.number_sequences.entity.NumberSequence;
import org.springframework.stereotype.Component;

@Component
public class NumberSequenceMapper {

    public NumberSequence toEntity(CreateNumberSequenceRequest request) {
        NumberSequence sequence = new NumberSequence();
        sequence.setSequenceName(request.getSequenceName());
        sequence.setPattern(request.getPattern());
        sequence.setCurrentValue(request.getCurrentValue());
        if (request.getIncrementBy() != null) {
            sequence.setIncrementBy(request.getIncrementBy());
        }
        if (request.getResetPeriod() != null) {
            sequence.setResetPeriod(request.getResetPeriod());
        }
        if (request.getActive() != null) {
            sequence.setActive(request.getActive());
        }
        return sequence;
    }

    public void updateEntity(NumberSequence sequence, UpdateNumberSequenceRequest request) {
        if (request.getSequenceName() != null) {
            sequence.setSequenceName(request.getSequenceName());
        }
        if (request.getPattern() != null) {
            sequence.setPattern(request.getPattern());
        }
        if (request.getCurrentValue() != null) {
            sequence.setCurrentValue(request.getCurrentValue());
        }
        if (request.getIncrementBy() != null) {
            sequence.setIncrementBy(request.getIncrementBy());
        }
        if (request.getResetPeriod() != null) {
            sequence.setResetPeriod(request.getResetPeriod());
        }
        if (request.getActive() != null) {
            sequence.setActive(request.getActive());
        }
    }

    public NumberSequenceResponse toResponse(NumberSequence sequence) {
        NumberSequenceResponse response = new NumberSequenceResponse();
        response.setId(sequence.getId());
        response.setSequenceName(sequence.getSequenceName());
        response.setPattern(sequence.getPattern());
        response.setCurrentValue(sequence.getCurrentValue());
        response.setIncrementBy(sequence.getIncrementBy());
        response.setResetPeriod(sequence.getResetPeriod());
        if (sequence.getBranch() != null) {
            response.setBranchId(sequence.getBranch().getId());
            response.setBranchName(sequence.getBranch().getName());
        }
        response.setActive(sequence.getActive());
        response.setCreatedAt(sequence.getCreatedAt());
        response.setUpdatedAt(sequence.getUpdatedAt());
        return response;
    }
}
