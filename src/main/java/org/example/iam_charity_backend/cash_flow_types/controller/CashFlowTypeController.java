package org.example.iam_charity_backend.cash_flow_types.controller;

import org.example.iam_charity_backend.cash_flow_types.dto.request.CreateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.request.UpdateCashFlowTypeRequest;
import org.example.iam_charity_backend.cash_flow_types.dto.response.CashFlowTypeResponse;
import org.example.iam_charity_backend.cash_flow_types.service.CashFlowTypeService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cash-flow-types")
public class CashFlowTypeController {
    private final CashFlowTypeService cashFlowTypeService;

    public CashFlowTypeController(CashFlowTypeService cashFlowTypeService) {
        this.cashFlowTypeService = cashFlowTypeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CashFlowTypeResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Cash flow types retrieved successfully", cashFlowTypeService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CashFlowTypeResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Cash flow type retrieved successfully", cashFlowTypeService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CashFlowTypeResponse>> create(@RequestBody CreateCashFlowTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cash flow type created successfully", cashFlowTypeService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CashFlowTypeResponse>> update(@PathVariable Long id, @RequestBody UpdateCashFlowTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cash flow type updated successfully", cashFlowTypeService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        cashFlowTypeService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Cash flow type deleted successfully", null));
    }
}
