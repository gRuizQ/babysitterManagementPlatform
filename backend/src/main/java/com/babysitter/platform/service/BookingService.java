package com.babysitter.platform.service;

import com.babysitter.platform.dto.booking.BookingDtos;
import com.babysitter.platform.exception.ApiExceptions.BusinessException;
import com.babysitter.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.babysitter.platform.exception.ApiExceptions.UnauthorizedActionException;
import com.babysitter.platform.model.BabysitterProfile;
import com.babysitter.platform.model.Booking;
import com.babysitter.platform.model.BookingStatus;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.BookingRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BabysitterProfileRepository babysitterProfileRepository;

    public BookingDtos.BookingResponse create(String familyId, BookingDtos.BookingRequest request) {
        BabysitterProfile babysitter = babysitterProfileRepository.findByUserId(request.babysitterId())
            .orElseThrow(() -> new ResourceNotFoundException("Babysitter not found"));
        if (!babysitter.isApproved()) {
            throw new BusinessException("Babysitter is not approved yet");
        }
        if (!request.startTime().isBefore(request.endTime())) {
            throw new BusinessException("Start time must be before end time");
        }

        Booking booking = bookingRepository.save(Booking.builder()
            .familyId(familyId)
            .babysitterId(request.babysitterId())
            .status(BookingStatus.PENDING)
            .date(request.date())
            .startTime(request.startTime())
            .endTime(request.endTime())
            .notes(request.notes())
            .completionConfirmed(false)
            .build());
        return map(booking);
    }

    public List<BookingDtos.BookingResponse> findForUser(String userId, UserRole role) {
        if (role == UserRole.ADMIN) {
            return bookingRepository.findAll().stream().map(this::map).toList();
        }
        if (role == UserRole.BABYSITTER) {
            return bookingRepository.findByBabysitterIdOrderByDateDesc(userId).stream().map(this::map).toList();
        }
        return bookingRepository.findByFamilyIdOrderByDateDesc(userId).stream().map(this::map).toList();
    }

    public BookingDtos.BookingResponse getById(String id, String userId, UserRole role) {
        Booking booking = bookingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (role != UserRole.ADMIN && !booking.getFamilyId().equals(userId) && !booking.getBabysitterId().equals(userId)) {
            throw new UnauthorizedActionException("You cannot access this booking");
        }
        return map(booking);
    }

    public BookingDtos.BookingResponse accept(String bookingId, String babysitterId) {
        Booking booking = getBooking(bookingId);
        assertBabysitter(booking, babysitterId);
        booking.setStatus(BookingStatus.ACCEPTED);
        return map(bookingRepository.save(booking));
    }

    public BookingDtos.BookingResponse reject(String bookingId, String babysitterId) {
        Booking booking = getBooking(bookingId);
        assertBabysitter(booking, babysitterId);
        booking.setStatus(BookingStatus.REJECTED);
        return map(bookingRepository.save(booking));
    }

    public BookingDtos.BookingResponse complete(String bookingId, String familyId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getFamilyId().equals(familyId)) {
            throw new UnauthorizedActionException("Only the family can complete this booking");
        }
        if (booking.getStatus() != BookingStatus.ACCEPTED) {
            throw new BusinessException("Only accepted bookings can be completed");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletionConfirmed(true);
        return map(bookingRepository.save(booking));
    }

    public BookingDtos.BookingResponse cancel(String bookingId, String userId, UserRole role) {
        Booking booking = getBooking(bookingId);
        boolean owner = booking.getFamilyId().equals(userId) || booking.getBabysitterId().equals(userId);
        if (role != UserRole.ADMIN && !owner) {
            throw new UnauthorizedActionException("You cannot cancel this booking");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessException("Completed bookings cannot be cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return map(bookingRepository.save(booking));
    }

    private Booking getBooking(String id) {
        return bookingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    private void assertBabysitter(Booking booking, String babysitterId) {
        if (!booking.getBabysitterId().equals(babysitterId)) {
            throw new UnauthorizedActionException("Only the babysitter can update this booking");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("Only pending bookings can be updated");
        }
    }

    private BookingDtos.BookingResponse map(Booking booking) {
        return new BookingDtos.BookingResponse(
            booking.getId(),
            booking.getFamilyId(),
            booking.getBabysitterId(),
            booking.getStatus(),
            booking.getDate(),
            booking.getStartTime(),
            booking.getEndTime(),
            booking.getNotes(),
            booking.isCompletionConfirmed(),
            booking.getCreatedAt(),
            booking.getUpdatedAt()
        );
    }
}
