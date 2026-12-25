package com.asheef.talentflow.modules.job.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.job.dto.request.JobSkillRequest;
import com.asheef.talentflow.modules.job.dto.response.JobSkillResponse;
import com.asheef.talentflow.modules.job.service.JobSkillsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs/{jobId}/skills")
@RequiredArgsConstructor
public class JobSkillsController {

    private final JobSkillsService jobSkillsService;

    @PostMapping
    public ResponseEntity<ApiResponse<JobSkillResponse>> addSkillToJob(@PathVariable Long jobId, @Valid @RequestBody JobSkillRequest request) {

        JobSkillResponse response = jobSkillsService.addSkillToJob(jobId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping
    public ApiResponse<List<JobSkillResponse>> getJobSkills(@PathVariable Long jobId) {

        return ApiResponse.ok(jobSkillsService.getJobSkills(jobId));
    }

    @PutMapping("/{jobSkillId}")
    public ApiResponse<JobSkillResponse> updateJobSkill(@PathVariable Long jobId, @PathVariable Long jobSkillId,
                                                        @Valid @RequestBody JobSkillRequest request) {

        return ApiResponse.ok(jobSkillsService.updateJobSkill(jobId, jobSkillId, request));
    }

    @DeleteMapping("/{jobSkillId}")
    public ApiResponse<Void> removeSkillFromJob(@PathVariable Long jobId, @PathVariable Long jobSkillId) {

        jobSkillsService.removeSkillFromJob(jobId, jobSkillId);

        return ApiResponse.ok(null);
    }
}