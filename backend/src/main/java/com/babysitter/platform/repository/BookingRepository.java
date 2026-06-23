package com.babysitter.platform.repository;

import com.babysitter.platform.model.Booking;
import com.babysitter.platform.model.BookingStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BookingRepository extends MongoRepository<Booking, String> {
    List<Booking> findByFamilyIdOrderByDateDesc(String familyId);
    List<Booking> findByBabysitterIdOrderByDateDesc(String babysitterId);
    long countByStatus(BookingStatus status);
}
