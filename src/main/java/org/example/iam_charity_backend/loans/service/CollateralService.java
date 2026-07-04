package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.dto.request.CreateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralStatusResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralTypeResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CollateralService {

    CollateralResponse createCollateral(CreateCollateralRequest request);

    List<CollateralResponse> getCollateralsByLoanId(Long loanId);

    List<CollateralResponse> getAllCollaterals();

    CollateralResponse getCollateralById(Long id);

    CollateralResponse updateCollateral(Long id, UpdateCollateralRequest request);

    void deleteCollateral(Long id);

    List<CollateralTypeResponse> getAllCollateralTypes();

    List<CollateralStatusResponse> getAllCollateralStatuses();

    CollateralDocumentResponse uploadDocument(Long collateralId, String documentType, MultipartFile file) throws IOException;

    List<CollateralDocumentResponse> getDocumentsByCollateralId(Long collateralId);

    void deleteDocument(Long documentId);
}
