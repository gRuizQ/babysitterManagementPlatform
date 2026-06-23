package com.babysitter.platform.service;

import com.babysitter.platform.dto.review.ReviewDtos;
import com.babysitter.platform.exception.ApiExceptions.BusinessException;
import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.model.BabysitterProfile;
import com.babysitter.platform.model.Booking;
import com.babysitter.platform.model.BookingStatus;
import com.babysitter.platform.model.Review;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.BookingRepository;
import com.babysitter.platform.repository.ReviewRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final BabysitterProfileRepository babysitterProfileRepository;

    public ReviewDtos.ReviewResponse create(String familyId, ReviewDtos.CreateReviewRequest request) {
        Booking booking = bookingRepository.findById(request.bookingId())
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getFamilyId().equals(familyId)) {
            throw new BusinessException("Only the booking family can leave a review");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BusinessException("Reviews are only allowed after a completed booking");
        }
        reviewRepository.findByBookingId(request.bookingId()).ifPresent(review -> {
            throw new BusinessException("A review already exists for this booking");
        });

        Review saved = reviewRepository.save(Review.builder()
            .bookingId(request.bookingId())
            .familyId(familyId)
            .babysitterId(booking.getBabysitterId())
            .rating(request.rating())
            .comment(request.comment())
            .build());

        recalculateAverage(booking.getBabysitterId());
        return map(saved);
    }

    public List<ReviewDtos.ReviewResponse> findByBabysitterId(String babysitterId) {
        return reviewRepository.findByBabysitterIdOrderByCreatedAtDesc(babysitterId).stream().map(this::map).toList();
    }

    private void recalculateAverage(String babysitterId) {
        BabysitterProfile profile = babysitterProfileRepository.findByUserId(babysitterId)
            .orElseThrow(() -> new ResourceNotFoundException("Babysitter profile not found"));
        List<Review> reviews = reviewRepository.findByBabysitterIdOrderByCreatedAtDesc(babysitterId);
        double average = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
        profile.setAverageRating(average);
        babysitterProfileRepository.save(profile);
    }

    private ReviewDtos.ReviewResponse map(Review review) {
        return new ReviewDtos.ReviewResponse(
            review.getId(),
            review.getBookingId(),
            review.getFamilyId(),
            review.getBabysitterId(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt()
        );
    }
}
