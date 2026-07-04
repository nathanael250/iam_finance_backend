package org.example.iam_charity_backend.chart_of_accounts.service;

import org.example.iam_charity_backend.chart_of_accounts.dto.request.CreateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.request.UpdateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.response.ChartOfAccountResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface ChartOfAccountService {

    ChartOfAccountResponse createChartOfAccount(CreateChartOfAccountRequest request);

    PageResponse<ChartOfAccountResponse> getAllChartOfAccounts(String companyName, int page, int size);

    ChartOfAccountResponse getChartOfAccountById(Long id);

    ChartOfAccountResponse getChartOfAccountByCode(String companyName, String code);

    ChartOfAccountResponse updateChartOfAccount(Long id, UpdateChartOfAccountRequest request);

    void deleteChartOfAccount(Long id);
}
