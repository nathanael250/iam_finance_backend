package org.example.iam_charity_backend.cash_flow_types.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCashFlowTypeRequest {

    private String name;

    private String description;
}