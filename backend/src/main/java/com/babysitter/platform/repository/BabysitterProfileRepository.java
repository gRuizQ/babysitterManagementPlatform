package com.babysitter.platform.repository;

import com.babysitter.platform.model.BabysitterProfile;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BabysitterProfileRepository extends MongoRepository<BabysitterProfile, String> {
    Optional<BabysitterProfile> findByUserId(String userId);
    long countByApproved(boolean approved);
}
