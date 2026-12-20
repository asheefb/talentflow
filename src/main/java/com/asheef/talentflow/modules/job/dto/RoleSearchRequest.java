package com.asheef.talentflow.modules.job.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class RoleSearchRequest {

    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private String roleName;
    private Boolean isActive;
}