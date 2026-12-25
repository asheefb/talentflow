package com.asheef.talentflow.modules.job.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.job.dto.request.JobMasterRequest;
import com.asheef.talentflow.modules.job.dto.response.JobMasterResponse;
import com.asheef.talentflow.modules.job.dto.request.JobSearchRequest;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import com.asheef.talentflow.modules.job.service.JobMasterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobMasterController {

    private final JobMasterService jobMasterService;

    @PostMapping
    public ResponseEntity<ApiResponse<JobMasterResponse>> createJob(@Valid @RequestBody JobMasterRequest request) {

        JobMasterResponse response = jobMasterService.createJob(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ApiResponse<JobMasterResponse> getJobById(@PathVariable Long id) {
        return ApiResponse.ok(jobMasterService.getJobById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<JobMasterResponse> updateJob(@PathVariable Long id, @Valid @RequestBody JobMasterRequest request) {

        return ApiResponse.ok(jobMasterService.updateJob(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<JobMasterResponse> updateJobStatus(@PathVariable Long id, @RequestParam JobStatus status) {

        return ApiResponse.ok(jobMasterService.updateJobStatus(id, status));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobMasterResponse>>> getAllJobs(
            @ParameterObject @ModelAttribute JobSearchRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(jobMasterService.getAllJobs(request)));
    }
}