package org.example.iam_charity_backend.disbursers.mapper;

import org.example.iam_charity_backend.disbursers.dto.request.CreateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.request.UpdateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.response.DisburserResponse;
import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.springframework.stereotype.Component;

@Component
public class DisburserMapper {

    public Disburser toEntity(CreateDisburserRequest request) {
        Disburser disburser = new Disburser();
        disburser.setName(request.getName());
        disburser.setPhone(request.getPhone());
        disburser.setEmail(request.getEmail());
        disburser.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            disburser.setStatus(request.getStatus());
        }
        return disburser;
    }

    public void updateEntity(Disburser disburser, UpdateDisburserRequest request) {
        if (request.getName() != null) {
            disburser.setName(request.getName());
        }
        if (request.getPhone() != null) {
            disburser.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            disburser.setEmail(request.getEmail());
        }
        if (request.getDescription() != null) {
            disburser.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            disburser.setStatus(request.getStatus());
        }
    }

    public DisburserResponse toResponse(Disburser disburser) {
        DisburserResponse response = new DisburserResponse();
        response.setId(disburser.getId());
        response.setName(disburser.getName());
        response.setPhone(disburser.getPhone());
        response.setEmail(disburser.getEmail());
        response.setDescription(disburser.getDescription());
        response.setStatus(disburser.getStatus());
        response.setCreatedAt(disburser.getCreatedAt());
        response.setUpdatedAt(disburser.getUpdatedAt());
        return response;
    }
}
