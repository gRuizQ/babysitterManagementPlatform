package com.babysitter.platform.service;

import com.babysitter.platform.dto.profile.ProfileDtos;
import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.model.BabysitterProfile;
import com.babysitter.platform.model.User;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.UserRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BabysitterService {

    private final BabysitterProfileRepository babysitterProfileRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public Page<ProfileDtos.BabysitterProfileResponse> search(
        String city,
        String district,
        Double minRating,
        BigDecimal minRate,
        BigDecimal maxRate,
        Integer minExperience,
        String certification,
        DayOfWeek availableDay,
        LocalTime availableFrom,
        LocalTime availableTo,
        int page,
        int size,
        String sortBy,
        String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.DESC), sortBy == null ? "averageRating" : sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Query query = new Query().with(pageable);
        query.addCriteria(Criteria.where("approved").is(true));
        if (city != null && !city.isBlank()) {
            query.addCriteria(Criteria.where("city").regex("^" + city + "$", "i"));
        }
        if (district != null && !district.isBlank()) {
            query.addCriteria(Criteria.where("district").regex("^" + district + "$", "i"));
        }
        if (minRating != null) {
            query.addCriteria(Criteria.where("averageRating").gte(minRating));
        }
        if (minRate != null) {
            query.addCriteria(Criteria.where("hourlyRate").gte(minRate));
        }
        if (maxRate != null) {
            query.addCriteria(Criteria.where("hourlyRate").lte(maxRate));
        }
        if (minExperience != null) {
            query.addCriteria(Criteria.where("yearsOfExperience").gte(minExperience));
        }
        if (certification != null && !certification.isBlank()) {
            query.addCriteria(Criteria.where("certifications").in(certification));
        }
        if (availableDay != null && availableFrom != null && availableTo != null) {
            query.addCriteria(Criteria.where("availability").elemMatch(
                Criteria.where("dayOfWeek").is(availableDay)
                    .and("startTime").lte(availableFrom)
                    .and("endTime").gte(availableTo)
            ));
        }

        List<BabysitterProfile> profiles = mongoTemplate.find(query, BabysitterProfile.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BabysitterProfile.class);
        return new PageImpl<>(mapProfiles(profiles), pageable, total);
    }

    public ProfileDtos.BabysitterProfileResponse getById(String id) {
        return map(babysitterProfileRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Babysitter profile not found")));
    }

    public ProfileDtos.BabysitterProfileResponse getByUserId(String userId) {
        return map(babysitterProfileRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Babysitter profile not found")));
    }

    public ProfileDtos.BabysitterProfileResponse upsertForUser(String userId, ProfileDtos.BabysitterProfileRequest request) {
        BabysitterProfile profile = babysitterProfileRepository.findByUserId(userId)
            .orElse(BabysitterProfile.builder().userId(userId).approved(false).averageRating(0).build());
        profile.setProfilePhoto(request.profilePhoto());
        profile.setAge(request.age());
        profile.setDescription(request.description());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setHourlyRate(request.hourlyRate());
        profile.setCity(request.city());
        profile.setDistrict(request.district());
        profile.setCertifications(defaultList(request.certifications()));
        profile.setExperienceHistory(defaultList(request.experienceHistory()));
        profile.setAvailability(request.availability() == null ? List.of() : request.availability());
        return map(babysitterProfileRepository.save(profile));
    }

    public void deleteById(String id) {
        babysitterProfileRepository.deleteById(id);
    }

    public ProfileDtos.BabysitterProfileResponse approve(String id) {
        BabysitterProfile profile = babysitterProfileRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Babysitter profile not found"));
        profile.setApproved(true);
        return map(babysitterProfileRepository.save(profile));
    }

    public List<ProfileDtos.BabysitterProfileResponse> getTopRated(int limit) {
        return babysitterProfileRepository.findAll().stream()
            .filter(BabysitterProfile::isApproved)
            .sorted(Comparator.comparingDouble(BabysitterProfile::getAverageRating).reversed())
            .limit(limit)
            .map(this::map)
            .toList();
    }

    public List<ProfileDtos.BabysitterProfileResponse> getPendingApprovals() {
        return babysitterProfileRepository.findAll().stream()
            .filter(profile -> !profile.isApproved())
            .map(this::map)
            .toList();
    }

    private List<ProfileDtos.BabysitterProfileResponse> mapProfiles(List<BabysitterProfile> profiles) {
        Map<String, User> usersById = new HashMap<>();
        userRepository.findAllById(profiles.stream().map(BabysitterProfile::getUserId).toList())
            .forEach(user -> usersById.put(user.getId(), user));
        return profiles.stream().map(profile -> map(profile, usersById.get(profile.getUserId()))).toList();
    }

    private ProfileDtos.BabysitterProfileResponse map(BabysitterProfile profile) {
        User user = userRepository.findById(profile.getUserId()).orElse(null);
        return map(profile, user);
    }

    private ProfileDtos.BabysitterProfileResponse map(BabysitterProfile profile, User user) {
        return new ProfileDtos.BabysitterProfileResponse(
            profile.getId(),
            profile.getUserId(),
            user == null ? "Unknown" : user.getFullName(),
            profile.getProfilePhoto(),
            profile.getAge(),
            profile.getDescription(),
            profile.getYearsOfExperience(),
            profile.getHourlyRate(),
            profile.getCity(),
            profile.getDistrict(),
            defaultList(profile.getCertifications()),
            defaultList(profile.getExperienceHistory()),
            profile.getAvailability() == null ? List.of() : profile.getAvailability(),
            profile.getAverageRating(),
            profile.isApproved()
        );
    }

    private List<String> defaultList(List<String> input) {
        return input == null ? List.of() : input;
    }
}
