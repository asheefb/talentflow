package com.asheef.talentflow.modules.job.dto.request;

import lombok.Getter;

@Getter
public class RoleSearchRequest {

    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private String roleName;
    private Boolean isActive;
}