package org.example.iam_charity_backend.cash_flow_types.service;


import lombok.RequiredArgsConstructor;
import org.example.iam_charity_backend.cash_flow_types.dto.request.CreateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.request.UpdateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.response.CashFlowTypeResponse;
import org.example.iam_charity_backend.cash_flow_types.mapper.CashFlowTypeMapper;
import org.example.iam_charity_backend.cash_flow_types.repository.CashFlowTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CashFlowTypeServiceImpl implements CashFlowTypeService {

    private final CashFlowTypeRepository repository;
    private final CashFlowTypeMapper mapper;

    @Override
    public CashFlowTypeResponse create(CreateCashFlowTypeRequest request) {
        // implementation
        return null;
    }

    @Override
    public CashFlowTypeResponse update(Long id, UpdateCashFlowTypeRequest request) {
        // implementation
        return null;
    }

    @Override
    public void delete(Long id) {
        // implementation
    }

    @Override
    public CashFlowTypeResponse findById(Long id) {
        // implementation
        return null;
    }

    @Override
    public List<CashFlowTypeResponse> findAll() {
        // implementation
        return null;
    }
}