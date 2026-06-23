package com.babysitter.platform.service;

import com.babysitter.platform.dto.profile.ProfileDtos;
import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.model.FamilyProfile;
import com.babysitter.platform.repository.FamilyProfileRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FamilyService {

    private final FamilyProfileRepository familyProfileRepository;

    public ProfileDtos.FamilyProfileResponse getByUserId(String userId) {
        return map(familyProfileRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Family profile not found")));
    }

    public ProfileDtos.FamilyProfileResponse upsertForUser(String userId, ProfileDtos.FamilyProfileRequest request) {
        FamilyProfile profile = familyProfileRepository.findByUserId(userId)
            .orElse(FamilyProfile.builder().userId(userId).build());
        profile.setResponsiblePersonName(request.responsiblePersonName());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setCity(request.city());
        profile.setDistrict(request.district());
        profile.setNumberOfChildren(request.numberOfChildren());
        profile.setChildrenAges(request.childrenAges() == null ? List.of() : request.childrenAges());
        profile.setEmergencyContact(request.emergencyContact());
        profile.setPreferredBabysitterRequirements(request.preferredBabysitterRequirements());
        profile.setFavoriteBabysitterIds(request.favoriteBabysitterIds() == null ? List.of() : request.favoriteBabysitterIds());
        profile.setProfilePhoto(request.profilePhoto());
        return map(familyProfileRepository.save(profile));
    }

    public ProfileDtos.FamilyProfileResponse toggleFavorite(String userId, String babysitterId) {
        FamilyProfile profile = familyProfileRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Family profile not found"));
        List<String> favorites = profile.getFavoriteBabysitterIds() == null ? new java.util.ArrayList<>() : new java.util.ArrayList<>(profile.getFavoriteBabysitterIds());
        if (favorites.contains(babysitterId)) {
            favorites.remove(babysitterId);
        } else {
            favorites.add(babysitterId);
        }
        profile.setFavoriteBabysitterIds(favorites);
        return map(familyProfileRepository.save(profile));
    }

    private ProfileDtos.FamilyProfileResponse map(FamilyProfile profile) {
        return new ProfileDtos.FamilyProfileResponse(
            profile.getId(),
            profile.getUserId(),
            profile.getResponsiblePersonName(),
            profile.getPhoneNumber(),
            profile.getCity(),
            profile.getDistrict(),
            profile.getNumberOfChildren(),
            profile.getChildrenAges() == null ? List.of() : profile.getChildrenAges(),
            profile.getEmergencyContact(),
            profile.getPreferredBabysitterRequirements(),
            profile.getFavoriteBabysitterIds() == null ? List.of() : profile.getFavoriteBabysitterIds(),
            profile.getProfilePhoto()
        );
    }
}
