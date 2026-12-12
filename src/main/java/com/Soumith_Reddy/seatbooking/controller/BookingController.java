package com.Soumith_Reddy.seatbooking.controller;
import java.util.Map;
import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping("/shows/{showId}/lock")
    public LockResponse lock(@PathVariable Long showId,
                             @Valid @RequestBody LockRequest req,
                             Authentication auth) {
        return bookingService.lockSeats(showId, req.getShowSeatIds(), auth.getName());
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> book(@Valid @RequestBody BookingRequest req,
                                                Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.confirmBooking(req, auth.getName()));
    }

    @GetMapping("/bookings/my")
    public List<BookingResponse> myBookings(Authentication auth) {
        return bookingService.myBookings(auth.getName());
    }

    @PutMapping("/bookings/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        return bookingService.cancelBooking(id, auth.getName());
    }
    @PostMapping("/shows/{showId}/release")
    public Map<String, Integer> release(@PathVariable Long showId, Authentication auth) {
        return Map.of("released", bookingService.releaseMyLocks(showId, auth.getName()));
    }
}