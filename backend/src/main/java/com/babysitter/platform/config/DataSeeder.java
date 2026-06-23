package com.babysitter.platform.config;

import com.babysitter.platform.model.BabysitterProfile;
import com.babysitter.platform.model.Booking;
import com.babysitter.platform.model.BookingStatus;
import com.babysitter.platform.model.FamilyProfile;
import com.babysitter.platform.model.Message;
import com.babysitter.platform.model.Review;
import com.babysitter.platform.model.User;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.BookingRepository;
import com.babysitter.platform.repository.FamilyProfileRepository;
import com.babysitter.platform.repository.MessageRepository;
import com.babysitter.platform.repository.ReviewRepository;
import com.babysitter.platform.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FamilyProfileRepository familyProfileRepository;
    private final BabysitterProfileRepository babysitterProfileRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final MessageRepository messageRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(User.builder()
            .fullName("Platform Admin")
            .email("admin@babysitter.com")
            .password(passwordEncoder.encode("Password123!"))
            .phoneNumber("+351900000001")
            .role(UserRole.ADMIN)
            .active(true)
            .build());

        User family = userRepository.save(User.builder()
            .fullName("Ana Martins")
            .email("family@babysitter.com")
            .password(passwordEncoder.encode("Password123!"))
            .phoneNumber("+351900000002")
            .role(UserRole.FAMILY)
            .active(true)
            .build());

        User babysitter = userRepository.save(User.builder()
            .fullName("Maria Silva")
            .email("babysitter@babysitter.com")
            .password(passwordEncoder.encode("Password123!"))
            .phoneNumber("+351900000003")
            .role(UserRole.BABYSITTER)
            .active(true)
            .build());

        familyProfileRepository.save(FamilyProfile.builder()
            .userId(family.getId())
            .responsiblePersonName(family.getFullName())
            .phoneNumber(family.getPhoneNumber())
            .city("Lisbon")
            .district("Alvalade")
            .numberOfChildren(2)
            .childrenAges(List.of(3, 6))
            .preferredBabysitterRequirements("First aid certification")
            .favoriteBabysitterIds(List.of(babysitter.getId()))
            .build());

        babysitterProfileRepository.save(BabysitterProfile.builder()
            .userId(babysitter.getId())
            .description("Experienced babysitter with early childhood education background.")
            .age(27)
            .yearsOfExperience(5)
            .hourlyRate(new BigDecimal("18.00"))
            .city("Lisbon")
            .district("Alvalade")
            .certifications(List.of("First Aid", "CPR"))
            .experienceHistory(List.of("Nursery assistant", "Private babysitting"))
            .averageRating(5)
            .approved(true)
            .build());

        Booking booking = bookingRepository.save(Booking.builder()
            .familyId(family.getId())
            .babysitterId(babysitter.getId())
            .status(BookingStatus.COMPLETED)
            .date(LocalDate.now().minusDays(3))
            .startTime(LocalTime.of(18, 0))
            .endTime(LocalTime.of(22, 0))
            .notes("Two children, dinner already prepared.")
            .completionConfirmed(true)
            .build());

        reviewRepository.save(Review.builder()
            .bookingId(booking.getId())
            .familyId(family.getId())
            .babysitterId(babysitter.getId())
            .rating(5)
            .comment("Great experience, very attentive and punctual.")
            .build());

        String conversationId = family.getId().compareTo(babysitter.getId()) <= 0
            ? family.getId() + "_" + babysitter.getId()
            : babysitter.getId() + "_" + family.getId();

        messageRepository.save(Message.builder()
            .conversationId(conversationId)
            .senderId(family.getId())
            .receiverId(babysitter.getId())
            .message("Hi Maria, are you available next Friday?")
            .timestamp(Instant.now().minusSeconds(3600))
            .read(true)
            .build());
    }
}
