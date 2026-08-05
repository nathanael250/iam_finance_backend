package org.example.iam_charity_backend.rbac.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionResponse {

    private Long id;
    private String code;
    private String label;
    private String description;
    private String routePath;
    private Boolean menuPermission;
    private Boolean workflowPermission;
    private Boolean accountingSensitive;
    private Long moduleId;
    private String moduleCode;
    private String moduleName;
    private Long featureId;
    private String featureCode;
    private String featureName;
    private String uiLocation;
    private Long actionId;
    private String actionCode;
    private String actionName;
}
