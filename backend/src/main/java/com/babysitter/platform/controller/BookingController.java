package com.babysitter.platform.controller;

import com.babysitter.platform.dto.booking.BookingDtos;
import com.babysitter.platform.security.JwtUserPrincipal;
import com.babysitter.platform.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasRole('FAMILY')")
    public BookingDtos.BookingResponse create(@Valid @RequestBody BookingDtos.BookingRequest request, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.create(principal.getUserId(), request);
    }

    @GetMapping
    public List<BookingDtos.BookingResponse> findMine(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.findForUser(principal.getUserId(), principal.getRole());
    }

    @GetMapping("/{id}")
    public BookingDtos.BookingResponse getById(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.getById(id, principal.getUserId(), principal.getRole());
    }

    @PutMapping("/{id}/accept")
    @PreAuthorize("hasRole('BABYSITTER')")
    public BookingDtos.BookingResponse accept(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.accept(id, principal.getUserId());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('BABYSITTER')")
    public BookingDtos.BookingResponse reject(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.reject(id, principal.getUserId());
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('FAMILY')")
    public BookingDtos.BookingResponse complete(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.complete(id, principal.getUserId());
    }

    @PutMapping("/{id}/cancel")
    public BookingDtos.BookingResponse cancel(@PathVariable String id, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return bookingService.cancel(id, principal.getUserId(), principal.getRole());
    }
}
