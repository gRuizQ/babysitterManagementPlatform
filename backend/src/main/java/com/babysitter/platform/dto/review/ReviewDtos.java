package com.babysitter.platform.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public final class ReviewDtos {

    private ReviewDtos() {
    }

    public record CreateReviewRequest(
        @NotBlank String bookingId,
        @NotNull @Min(1) @Max(5) Integer rating,
        @NotBlank String comment
    ) {
    }

    public record ReviewResponse(
        String id,
        String bookingId,
        String familyId,
        String babysitterId,
        int rating,
        String comment,
        Instant createdAt
    ) {
    }
}
