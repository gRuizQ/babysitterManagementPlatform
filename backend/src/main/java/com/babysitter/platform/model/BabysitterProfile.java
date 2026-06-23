package com.babysitter.platform.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "babysitter_profiles")
@CompoundIndexes({
    @CompoundIndex(name = "approved_city_rating_idx", def = "{'approved': 1, 'city': 1, 'averageRating': -1}"),
    @CompoundIndex(name = "approved_city_rate_idx", def = "{'approved': 1, 'city': 1, 'hourlyRate': 1}")
})
public class BabysitterProfile {

    @Id
    private String id;
    private String userId;
    private String profilePhoto;
    private Integer age;
    private String description;
    private Integer yearsOfExperience;
    private BigDecimal hourlyRate;
    private String city;
    private String district;
    private List<String> certifications = new ArrayList<>();
    private List<AvailabilitySlot> availability = new ArrayList<>();
    private List<String> experienceHistory = new ArrayList<>();
    private double averageRating;
    private boolean approved;
}
