package com.asheef.talentflow.modules.job.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentSearchRequest {

    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;

    private String departmentName;
    private Boolean isActive;
}