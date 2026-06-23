package com.babysitter.platform.model;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "family_profiles")
public class FamilyProfile {

    @Id
    private String id;
    private String userId;
    private String responsiblePersonName;
    private String phoneNumber;
    private String city;
    private String district;
    private Integer numberOfChildren;
    private List<Integer> childrenAges = new ArrayList<>();
    private String emergencyContact;
    private String preferredBabysitterRequirements;
    private List<String> favoriteBabysitterIds = new ArrayList<>();
    private String profilePhoto;
}
