package com.babysitter.platform.dto.profile;

import com.babysitter.platform.model.AvailabilitySlot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record BabysitterProfileRequest(
        String profilePhoto,
        @NotNull @Min(18) @Max(80) Integer age,
        @NotBlank String description,
        @NotNull @Min(0) Integer yearsOfExperience,
        @NotNull @DecimalMin("0.0") BigDecimal hourlyRate,
        @NotBlank String city,
        @NotBlank String district,
        List<String> certifications,
        List<String> experienceHistory,
        @Valid List<AvailabilitySlot> availability
    ) {
    }

    public record BabysitterProfileResponse(
        String id,
        String userId,
        String name,
        String profilePhoto,
        Integer age,
        String description,
        Integer yearsOfExperience,
        BigDecimal hourlyRate,
        String city,
        String district,
        List<String> certifications,
        List<String> experienceHistory,
        List<AvailabilitySlot> availability,
        double averageRating,
        boolean approved
    ) {
    }

    public record FamilyProfileRequest(
        String responsiblePersonName,
        String phoneNumber,
        String city,
        String district,
        Integer numberOfChildren,
        List<Integer> childrenAges,
        String emergencyContact,
        String preferredBabysitterRequirements,
        List<String> favoriteBabysitterIds,
        String profilePhoto
    ) {
    }

    public record FamilyProfileResponse(
        String id,
        String userId,
        String responsiblePersonName,
        String phoneNumber,
        String city,
        String district,
        Integer numberOfChildren,
        List<Integer> childrenAges,
        String emergencyContact,
        String preferredBabysitterRequirements,
        List<String> favoriteBabysitterIds,
        String profilePhoto
    ) {
    }
}
