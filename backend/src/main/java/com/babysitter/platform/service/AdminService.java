package com.babysitter.platform.service;

import com.babysitter.platform.dto.admin.AdminDtos;
import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.model.BookingStatus;
import com.babysitter.platform.model.User;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.BookingRepository;
import com.babysitter.platform.repository.ReviewRepository;
import com.babysitter.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BabysitterProfileRepository babysitterProfileRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    public AdminDtos.DashboardResponse getDashboard() {
        double averagePlatformRating = reviewRepository.findAll().stream().mapToInt(review -> review.getRating()).average().orElse(0);
        return new AdminDtos.DashboardResponse(
            userRepository.count(),
            userRepository.countByRole(UserRole.FAMILY),
            userRepository.countByRole(UserRole.BABYSITTER),
            babysitterProfileRepository.countByApproved(true),
            babysitterProfileRepository.countByApproved(false),
            bookingRepository.count(),
            bookingRepository.countByStatus(BookingStatus.COMPLETED),
            averagePlatformRating
        );
    }

    public User blockUser(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(false);
        return userRepository.save(user);
    }
}
