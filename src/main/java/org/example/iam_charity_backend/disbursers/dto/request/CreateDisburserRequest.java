package org.example.iam_charity_backend.disbursers.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.disbursers.entity.Disburser.DisburserStatus;

@Getter
@Setter
public class CreateDisburserRequest {

    private String name;
    private String phone;
    private String email;
    private String description;
    private DisburserStatus status;
}
