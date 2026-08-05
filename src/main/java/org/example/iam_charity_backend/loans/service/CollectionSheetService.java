package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.dto.response.CollectionSheetResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanRowResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanTotalsResponse;

import java.time.LocalDate;

public interface CollectionSheetService {

    CollectionSheetResponse<DailyCollectionSheetRowResponse, DailyCollectionSheetTotalsResponse> getDailyCollectionSheet(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate fromDate,
            LocalDate toDate
    );

    CollectionSheetResponse<MissedRepaymentSheetRowResponse, MissedRepaymentSheetTotalsResponse> getMissedRepaymentSheet(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate missedUntilDate
    );

    CollectionSheetResponse<PastMaturityLoanRowResponse, PastMaturityLoanTotalsResponse> getPastMaturityLoans(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate maturityDate
    );
}
