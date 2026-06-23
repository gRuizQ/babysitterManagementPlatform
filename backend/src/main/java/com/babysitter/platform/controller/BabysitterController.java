package com.babysitter.platform.controller;

import com.babysitter.platform.dto.profile.ProfileDtos;
import com.babysitter.platform.security.JwtUserPrincipal;
import com.babysitter.platform.service.BabysitterService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/babysitters")
@RequiredArgsConstructor
public class BabysitterController {

    private final BabysitterService babysitterService;

    @GetMapping
    public Page<ProfileDtos.BabysitterProfileResponse> search(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String district,
        @RequestParam(required = false) Double rating,
        @RequestParam(required = false) BigDecimal minRate,
        @RequestParam(required = false) BigDecimal maxRate,
        @RequestParam(required = false) Integer minExperience,
        @RequestParam(required = false) String certification,
        @RequestParam(required = false) DayOfWeek availableDay,
        @RequestParam(required = false) LocalTime availableFrom,
        @RequestParam(required = false) LocalTime availableTo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "averageRating") String sortBy,
        @RequestParam(defaultValue = "DESC") String direction
    ) {
        return babysitterService.search(city, district, rating, minRate, maxRate, minExperience, certification, availableDay, availableFrom, availableTo, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ProfileDtos.BabysitterProfileResponse getById(@PathVariable String id) {
        return babysitterService.getById(id);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProfileDtos.BabysitterProfileResponse> getPendingApprovals() {
        return babysitterService.getPendingApprovals();
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('BABYSITTER') or hasRole('ADMIN')")
    public ProfileDtos.BabysitterProfileResponse getByUserId(@PathVariable String userId) {
        return babysitterService.getByUserId(userId);
    }

    @PostMapping
    @PreAuthorize("hasRole('BABYSITTER')")
    public ProfileDtos.BabysitterProfileResponse create(@Valid @RequestBody ProfileDtos.BabysitterProfileRequest request, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return babysitterService.upsertForUser(principal.getUserId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('BABYSITTER') or hasRole('ADMIN')")
    public ProfileDtos.BabysitterProfileResponse update(@PathVariable String id, @Valid @RequestBody ProfileDtos.BabysitterProfileRequest request, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return babysitterService.upsertForUser(principal.getUserId(), request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('BABYSITTER') or hasRole('ADMIN')")
    public void delete(@PathVariable String id) {
        babysitterService.deleteById(id);
    }
}
