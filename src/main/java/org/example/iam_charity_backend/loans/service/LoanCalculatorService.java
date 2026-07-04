package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.dto.request.EffectiveRatesRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanCalculatorRequest;
import org.example.iam_charity_backend.loans.dto.request.PaymentScheduleRequest;
import org.example.iam_charity_backend.loans.dto.request.QuickCalculateRequest;
import org.example.iam_charity_backend.loans.dto.request.ScenarioCompareRequest;
import org.example.iam_charity_backend.loans.dto.response.CalculationPreset;
import org.example.iam_charity_backend.loans.dto.response.EffectiveRatesResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse;
import org.example.iam_charity_backend.loans.dto.response.PaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse;

import java.util.List;

public interface LoanCalculatorService {

    LoanCalculatorResponse calculate(LoanCalculatorRequest request);

    LoanCalculatorResponse quickCalculate(QuickCalculateRequest request);

    ScenarioCompareResponse compareScenarios(ScenarioCompareRequest request);

    List<CalculationPreset> getCalculationPresets();

    PaymentScheduleResponse generatePaymentSchedule(PaymentScheduleRequest request);

    EffectiveRatesResponse calculateEffectiveRates(EffectiveRatesRequest request);
}
