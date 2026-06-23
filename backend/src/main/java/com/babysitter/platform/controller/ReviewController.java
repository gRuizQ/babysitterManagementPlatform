package com.babysitter.platform.controller;

import com.babysitter.platform.dto.review.ReviewDtos;
import com.babysitter.platform.security.JwtUserPrincipal;
import com.babysitter.platform.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('FAMILY')")
    public ReviewDtos.ReviewResponse create(@Valid @RequestBody ReviewDtos.CreateReviewRequest request, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return reviewService.create(principal.getUserId(), request);
    }

    @GetMapping("/babysitter/{id}")
    public List<ReviewDtos.ReviewResponse> getForBabysitter(@PathVariable String id) {
        return reviewService.findByBabysitterId(id);
    }
}
