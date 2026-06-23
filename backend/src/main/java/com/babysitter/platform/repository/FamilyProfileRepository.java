package com.babysitter.platform.repository;

import com.babysitter.platform.model.FamilyProfile;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FamilyProfileRepository extends MongoRepository<FamilyProfile, String> {
    Optional<FamilyProfile> findByUserId(String userId);
}
