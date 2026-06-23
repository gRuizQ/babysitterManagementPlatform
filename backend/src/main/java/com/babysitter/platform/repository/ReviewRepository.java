package com.babysitter.platform.repository;

import com.babysitter.platform.model.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReviewRepository extends MongoRepository<Review, String> {
    Optional<Review> findByBookingId(String bookingId);
    List<Review> findByBabysitterIdOrderByCreatedAtDesc(String babysitterId);
}
