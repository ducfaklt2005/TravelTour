package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.MessageResponse;
import com.traveltour.traveltour2.dto.booking.request.PaymentRequest;
import com.traveltour.traveltour2.dto.booking.request.ReserveSeatsRequest;
import com.traveltour.traveltour2.dto.booking.request.UpdatePassengerRequest;
import com.traveltour.traveltour2.dto.booking.response.BookingDetailResponse;
import com.traveltour.traveltour2.dto.booking.response.ReserveSeatsResponse;
import com.traveltour.traveltour2.entity.User;
import com.traveltour.traveltour2.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/reserve")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<ReserveSeatsResponse> reserveSeats(
            @Valid @RequestBody ReserveSeatsRequest request,
            @AuthenticationPrincipal User currentUser) {

        ReserveSeatsResponse response = bookingService.reserveSeats(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{bookingId}/passengers")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<MessageResponse> updatePassengerInfo(
            @PathVariable Long bookingId,
            @Valid @RequestBody UpdatePassengerRequest request,
            @AuthenticationPrincipal User currentUser) {

        MessageResponse response = bookingService.updatePassengerInfo(bookingId, request, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bookingId}/pay")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<BookingDetailResponse> payBooking(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal User currentUser) {

        BookingDetailResponse response = bookingService.processPayment(bookingId, request, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<MessageResponse> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal User currentUser) {

        MessageResponse response = bookingService.cancelBooking(bookingId, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<BookingDetailResponse> getBookingDetail(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal User currentUser) {

        BookingDetailResponse response = bookingService.getBookingDetail(bookingId, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Page<BookingDetailResponse>> getMyBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User currentUser) {

        Page<BookingDetailResponse> bookings = bookingService.getMyBookings(
            currentUser.getId(),
            status,
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "bookingDate"))
        );
        return ResponseEntity.ok(bookings);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Page<BookingDetailResponse>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(bookingService.getAllBookings(
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "bookingDate"))
        ));
    }
}
