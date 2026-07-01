package com.hirelens.employer.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.employer.dto.CreateEmployerProfileRequest;
import com.hirelens.employer.dto.EmployerProfileResponse;
import com.hirelens.employer.dto.UpdateEmployerProfileRequest;
import com.hirelens.employer.service.EmployerProfileService;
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
@RequestMapping("/api/employers/profile")
@Tag(name = "Employer Profile", description = "Employer profile management APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerProfileController {

    private final EmployerProfileService profileService;

    public EmployerProfileController(EmployerProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create employer profile for the authenticated user")
    public ApiResponse<EmployerProfileResponse> createProfile(
            @Valid @RequestBody CreateEmployerProfileRequest request) {
        return ApiResponse.ok("Employer profile created", profileService.createProfile(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the authenticated employer profile")
    public ApiResponse<EmployerProfileResponse> getMyProfile() {
        return ApiResponse.ok(profileService.getMyProfile());
    }

    @PutMapping("/me")
    @Operation(summary = "Update the authenticated employer profile")
    public ApiResponse<EmployerProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateEmployerProfileRequest request) {
        return ApiResponse.ok("Employer profile updated", profileService.updateMyProfile(request));
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate the authenticated employer profile")
    public void deactivateMyProfile() {
        profileService.deactivateMyProfile();
    }
}
