package com.babysitter.platform.controller;

import com.babysitter.platform.dto.profile.ProfileDtos;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.security.JwtUserPrincipal;
import com.babysitter.platform.service.FamilyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/families")
@RequiredArgsConstructor
public class FamilyController {

    private final FamilyService familyService;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('FAMILY') or hasRole('ADMIN')")
    public ProfileDtos.FamilyProfileResponse getById(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        String targetUserId = principal.getRole() == UserRole.ADMIN ? id : principal.getUserId();
        return familyService.getByUserId(targetUserId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FAMILY') or hasRole('ADMIN')")
    public ProfileDtos.FamilyProfileResponse update(
        @PathVariable String id,
        @Valid @RequestBody ProfileDtos.FamilyProfileRequest request,
        @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        String targetUserId = principal.getRole() == UserRole.ADMIN ? id : principal.getUserId();
        return familyService.upsertForUser(targetUserId, request);
    }

    @PutMapping("/favorites/{babysitterId}")
    @PreAuthorize("hasRole('FAMILY')")
    public ProfileDtos.FamilyProfileResponse toggleFavorite(
        @PathVariable String babysitterId,
        @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return familyService.toggleFavorite(principal.getUserId(), babysitterId);
    }
}
