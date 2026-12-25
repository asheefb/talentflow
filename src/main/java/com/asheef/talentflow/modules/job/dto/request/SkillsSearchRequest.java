package com.asheef.talentflow.modules.job.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkillsSearchRequest {

    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;

    private String skillName;
    private String category;
    private Boolean isActive;
}