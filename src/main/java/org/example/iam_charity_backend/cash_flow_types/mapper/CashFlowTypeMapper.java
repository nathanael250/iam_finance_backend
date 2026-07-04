package org.example.iam_charity_backend.cash_flow_types.mapper;


import org.example.iam_charity_backend.cash_flow_types.dto.request.CreateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.request.UpdateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.response.CashFlowTypeResponse;
import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;
import org.springframework.stereotype.Component;

@Component
public class CashFlowTypeMapper {

    public CashFlowType toEntity(CreateCashFlowTypeRequest request) {

        CashFlowType entity = new CashFlowType();

        entity.setName(request.getName());
        entity.setDescription(request.getDescription());

        return entity;
    }

    public void updateEntity(CashFlowType entity,
                             UpdateCashFlowTypeRequest request) {

        if (request.getName() != null) {
            entity.setName(request.getName());
        }

        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
    }

    public CashFlowTypeResponse toResponse(CashFlowType entity) {

        CashFlowTypeResponse response = new CashFlowTypeResponse();

        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setDescription(entity.getDescription());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());

        return response;
    }
}