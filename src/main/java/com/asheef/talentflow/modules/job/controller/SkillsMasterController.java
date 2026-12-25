package com.asheef.talentflow.modules.job.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.job.dto.request.SkillRequest;
import com.asheef.talentflow.modules.job.dto.response.SkillResponse;
import com.asheef.talentflow.modules.job.dto.request.SkillsSearchRequest;
import com.asheef.talentflow.modules.job.service.SkillsMasterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillsMasterController {

    private final SkillsMasterService skillsMasterService;

    @PostMapping
    public ResponseEntity<ApiResponse<SkillResponse>> createSkill(@Valid @RequestBody SkillRequest request) {

        SkillResponse response = skillsMasterService.createSkill(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ApiResponse<SkillResponse> getSkillById(@PathVariable Long id) {
        return ApiResponse.ok(skillsMasterService.getSkillById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<SkillResponse> updateSkill(@PathVariable Long id, @Valid @RequestBody SkillRequest request) {
        return ApiResponse.ok(skillsMasterService.updateSkill(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<SkillResponse> updateSkillStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        return ApiResponse.ok(skillsMasterService.updateSkillStatus(id, isActive));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<SkillResponse>>> getAllSkills(
            @ParameterObject @ModelAttribute SkillsSearchRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(skillsMasterService.getAllSkills(request)));
    }
}