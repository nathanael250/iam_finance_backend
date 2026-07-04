package org.example.iam_charity_backend.cash_flow_types.dto.request;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CreateCashFlowTypeRequest {

    private String name;
    private String description;
}
