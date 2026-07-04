package org.example.iam_charity_backend.number_sequences.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.number_sequences.dto.request.CreateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.request.UpdateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequencePreviewResponse;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequenceResponse;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceContext;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/number-sequences")
public class NumberSequenceController {

    private final NumberSequenceService numberSequenceService;

    public NumberSequenceController(NumberSequenceService numberSequenceService) {
        this.numberSequenceService = numberSequenceService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NumberSequenceResponse>> create(
            @RequestBody CreateNumberSequenceRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Number sequence created successfully", numberSequenceService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NumberSequenceResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(
                "Number sequences retrieved successfully",
                numberSequenceService.findAll()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NumberSequenceResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Number sequence retrieved successfully",
                numberSequenceService.findById(id)
        ));
    }

    @GetMapping("/{sequenceName}/preview")
    public ResponseEntity<ApiResponse<NumberSequencePreviewResponse>> preview(
            @PathVariable String sequenceName,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String borrowerUniqueNumber,
            @RequestParam(required = false) String staffId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Number sequence preview generated successfully",
                numberSequenceService.preview(
                        sequenceName,
                        branchId,
                        new NumberSequenceContext(borrowerUniqueNumber, staffId)
                )
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NumberSequenceResponse>> update(
            @PathVariable Long id,
            @RequestBody UpdateNumberSequenceRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Number sequence updated successfully",
                numberSequenceService.update(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        numberSequenceService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Number sequence deleted successfully", null));
    }
}
