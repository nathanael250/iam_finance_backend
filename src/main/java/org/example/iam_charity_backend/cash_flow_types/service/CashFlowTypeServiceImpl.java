package org.example.iam_charity_backend.cash_flow_types.service;


import lombok.RequiredArgsConstructor;
import org.example.iam_charity_backend.cash_flow_types.dto.request.CreateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.request.UpdateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.response.CashFlowTypeResponse;
import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;
import org.example.iam_charity_backend.cash_flow_types.mapper.CashFlowTypeMapper;
import org.example.iam_charity_backend.cash_flow_types.repository.CashFlowTypeRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CashFlowTypeServiceImpl implements CashFlowTypeService {

    private final CashFlowTypeRepository repository;
    private final CashFlowTypeMapper mapper;

    @Override
    @Transactional
    public CashFlowTypeResponse create(CreateCashFlowTypeRequest request) {
        if (request == null) throw new BadRequestException("Cash flow type request is required");
        validateName(request.getName(), "Cash flow type name is required");
        String name = request.getName().trim();
        if (repository.existsByName(name)) throw new BadRequestException("Cash flow type already exists");
        CashFlowType entity = mapper.toEntity(request);
        entity.setName(name);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public CashFlowTypeResponse update(Long id, UpdateCashFlowTypeRequest request) {
        if (request == null) throw new BadRequestException("Cash flow type request is required");
        CashFlowType entity = findEntity(id);
        if (request.getName() != null) {
            validateName(request.getName(), "Cash flow type name cannot be empty");
            String name = request.getName().trim();
            if (repository.existsByNameAndIdNot(name, id)) throw new BadRequestException("Cash flow type already exists");
            entity.setName(name);
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CashFlowTypeResponse findById(Long id) {
        return mapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashFlowTypeResponse> findAll() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    private CashFlowType findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cash flow type not found"));
    }

    private void validateName(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new BadRequestException(message);
    }
}
