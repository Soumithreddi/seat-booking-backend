package com.Soumith_Reddy.seatbooking.service;

import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.entity.*;
import com.Soumith_Reddy.seatbooking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {
    private static final int LOCK_MINUTES = 5;
    private static final int MAX_SEATS_PER_BOOKING = 6;

    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;

    // ---------- 1. LOCK SEATS ----------
    @Transactional
    public LockResponse lockSeats(Long showId, List<Long> requestedIds, String email) {
        User user = getUser(email);
        Show show = getShow(showId);
        List<Long> ids = requestedIds.stream().distinct().toList();

        if (ids.size() > MAX_SEATS_PER_BOOKING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can select at most " + MAX_SEATS_PER_BOOKING + " seats");
        }
        LocalDateTime now = LocalDateTime.now();
        if (show.getShowTime().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This show has already started");
        }

        List<ShowSeat> seats = loadSeats(ids, showId);
        LocalDateTime lockedUntil = now.plusMinutes(LOCK_MINUTES);

        for (ShowSeat ss : seats) {
            boolean lockedByMe = ss.getStatus() == SeatStatus.LOCKED
                    && user.getId().equals(ss.getLockedByUserId());
            boolean lockExpired = ss.getStatus() == SeatStatus.LOCKED
                    && ss.getLockedUntil() != null && ss.getLockedUntil().isBefore(now);
            boolean free = ss.getStatus() == SeatStatus.AVAILABLE || lockExpired || lockedByMe;

            if (!free) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Seat " + label(ss) + " is not available");
            }
            ss.setStatus(SeatStatus.LOCKED);
            ss.setLockedByUserId(user.getId());
            ss.setLockedUntil(lockedUntil);
        }
        // flush now so a concurrent update is detected (optimistic locking via @Version)
        showSeatRepository.saveAllAndFlush(seats);

        return new LockResponse(ids, lockedUntil,
                "Seats locked for " + LOCK_MINUTES + " minutes. Confirm your booking before then.");
    }

    // ---------- 2. CONFIRM BOOKING ----------
    @Transactional
    public BookingResponse confirmBooking(BookingRequest req, String email) {
        User user = getUser(email);
        Show show = getShow(req.getShowId());
        List<Long> ids = req.getShowSeatIds().stream().distinct().toList();
        LocalDateTime now = LocalDateTime.now();

        List<ShowSeat> seats = loadSeats(ids, show.getId());

        BigDecimal total = BigDecimal.ZERO;
        for (ShowSeat ss : seats) {
            boolean validLock = ss.getStatus() == SeatStatus.LOCKED
                    && user.getId().equals(ss.getLockedByUserId())
                    && ss.getLockedUntil() != null && ss.getLockedUntil().isAfter(now);
            if (!validLock) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Your lock on seat " + label(ss) + " is missing or has expired. Please select seats again.");
            }
            ss.setStatus(SeatStatus.BOOKED);
            ss.setLockedByUserId(null);
            ss.setLockedUntil(null);
            total = total.add(ss.getPrice());
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setTotalAmount(total);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCreatedAt(now);

        for (ShowSeat ss : seats) {
            BookingSeat bs = new BookingSeat();
            bs.setBooking(booking);
            bs.setShowSeat(ss);
            booking.getBookingSeats().add(bs);
        }

        showSeatRepository.saveAllAndFlush(seats);
        bookingRepository.save(booking);
        return toResponse(booking);
    }

    // ---------- 3. MY BOOKINGS ----------
    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String email) {
        return bookingRepository.findByUserEmailOrderByCreatedAtDesc(email)
                .stream().map(this::toResponse).toList();
    }

    // ---------- 4. CANCEL ----------
    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String email) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (!booking.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your booking");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is already cancelled");
        }
        if (booking.getShow().getShowTime().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel after the show has started");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        for (BookingSeat bs : booking.getBookingSeats()) {
            ShowSeat ss = bs.getShowSeat();
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setLockedByUserId(null);
            ss.setLockedUntil(null);
        }
        bookingRepository.save(booking);
        return toResponse(booking);
    }

    // ---------- helpers ----------
    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Show getShow(Long showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));
    }

    private List<ShowSeat> loadSeats(List<Long> ids, Long showId) {
        List<ShowSeat> seats = showSeatRepository.findAllById(ids);
        if (seats.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more seats were not found");
        }
        for (ShowSeat ss : seats) {
            if (!ss.getShow().getId().equals(showId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Seat " + label(ss) + " does not belong to this show");
            }
        }
        return seats;
    }

    private String label(ShowSeat ss) {
        return ss.getSeat().getSeatRow() + ss.getSeat().getSeatNumber();
    }

    private BookingResponse toResponse(Booking b) {
        List<String> seatLabels = b.getBookingSeats().stream()
                .map(bs -> label(bs.getShowSeat()))
                .sorted()
                .toList();
        return new BookingResponse(b.getId(), b.getShow().getId(),
                b.getShow().getEvent().getTitle(), b.getShow().getVenue().getName(),
                b.getShow().getShowTime(), seatLabels, b.getTotalAmount(),
                b.getStatus().name(), b.getCreatedAt());
    }
    @Transactional
    public int releaseMyLocks(Long showId, String email) {
        User user = getUser(email);
        List<ShowSeat> mine = showSeatRepository
                .findByShowIdAndStatusAndLockedByUserId(showId, SeatStatus.LOCKED, user.getId());
        for (ShowSeat ss : mine) {
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setLockedByUserId(null);
            ss.setLockedUntil(null);
        }
        showSeatRepository.saveAll(mine);
        return mine.size();
    }
}