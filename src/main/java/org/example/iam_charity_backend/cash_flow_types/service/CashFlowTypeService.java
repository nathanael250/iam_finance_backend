package org.example.iam_charity_backend.cash_flow_types.service;

import org.example.iam_charity_backend.cash_flow_types.dto.request.CreateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.request.UpdateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.response.CashFlowTypeResponse;

import java.util.List;

public interface CashFlowTypeService {

    CashFlowTypeResponse create(CreateCashFlowTypeRequest request);

    CashFlowTypeResponse update(Long id, UpdateCashFlowTypeRequest request);

    void delete(Long id);

    CashFlowTypeResponse findById(Long id);

    List<CashFlowTypeResponse> findAll();
}
