package com.asheef.talentflow.modules.job.dto.request;

import com.asheef.talentflow.modules.job.enums.EmploymentType;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class JobSearchRequest {


    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private List<Long> roles;
    private List<Long> department;

    private String location;

    private List<EmploymentType> employmentTypes;

    private List<JobStatus> jobStatuses;

    private Integer experienceMin;

    private Integer experienceMax;
}
