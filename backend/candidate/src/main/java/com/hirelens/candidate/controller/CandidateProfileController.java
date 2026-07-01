package com.hirelens.candidate.controller;

import com.hirelens.candidate.dto.CandidateProfileResponse;
import com.hirelens.candidate.dto.CreateCandidateProfileRequest;
import com.hirelens.candidate.dto.ProfileCompletenessResponse;
import com.hirelens.candidate.dto.UpdateCandidateProfileRequest;
import com.hirelens.candidate.service.CandidateProfileCompletenessService;
import com.hirelens.candidate.service.CandidateProfileService;
import com.hirelens.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidates/profile")
@Tag(name = "Candidate Profile", description = "Candidate profile management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CandidateProfileController {

    private final CandidateProfileService profileService;
    private final CandidateProfileCompletenessService completenessService;

    public CandidateProfileController(
            CandidateProfileService profileService,
            CandidateProfileCompletenessService completenessService) {
        this.profileService = profileService;
        this.completenessService = completenessService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create candidate profile for the authenticated user")
    public ApiResponse<CandidateProfileResponse> createProfile(
            @Valid @RequestBody CreateCandidateProfileRequest request) {
        return ApiResponse.ok("Candidate profile created", profileService.createProfile(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the authenticated candidate profile")
    public ApiResponse<CandidateProfileResponse> getMyProfile() {
        return ApiResponse.ok(profileService.getMyProfile());
    }

    @GetMapping("/completeness")
    @Operation(summary = "Get profile completeness score and section breakdown")
    public ApiResponse<ProfileCompletenessResponse> getMyProfileCompleteness() {
        return ApiResponse.ok(completenessService.getMyProfileCompleteness());
    }

    @PutMapping("/me")
    @Operation(summary = "Update the authenticated candidate profile")
    public ApiResponse<CandidateProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateCandidateProfileRequest request) {
        return ApiResponse.ok("Candidate profile updated", profileService.updateMyProfile(request));
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate the authenticated candidate profile")
    public void deactivateMyProfile() {
        profileService.deactivateMyProfile();
    }
}
