package com.Soumith_Reddy.seatbooking.service;

import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.entity.*;
import com.Soumith_Reddy.seatbooking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicService {
    private final EventRepository eventRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;

    public List<Event> listEvents(String category) {
        if (category == null || category.isBlank()) {
            return eventRepository.findAll();
        }
        return eventRepository.findByCategoryIgnoreCase(category);
    }

    public Event getEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    public List<ShowSummary> listShowsForEvent(Long eventId) {
        getEvent(eventId);   // 404 if the event doesn't exist
        return showRepository.findByEventId(eventId).stream()
                .sorted(Comparator.comparing(Show::getShowTime))
                .map(this::toSummary)
                .toList();
    }

    public ShowSummary getShow(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));
        return toSummary(show);
    }

    public List<SeatMapItem> getSeatMap(Long showId, String email) {
        showRepository.findById(showId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));

        Long userId = email == null ? null
                : userRepository.findByEmail(email).map(User::getId).orElse(null);
        LocalDateTime now = LocalDateTime.now();

        return showSeatRepository.findByShowId(showId).stream()
                .sorted(Comparator.comparing((ShowSeat ss) -> ss.getSeat().getSeatRow())
                        .thenComparingInt(ss -> ss.getSeat().getSeatNumber()))
                .map(ss -> {
                    SeatStatus status = ss.getStatus();
                    boolean mine = false;
                    long secondsLeft = 0;

                    if (status == SeatStatus.LOCKED) {
                        if (ss.getLockedUntil() == null || ss.getLockedUntil().isBefore(now)) {
                            status = SeatStatus.AVAILABLE;          // expired lock
                        } else if (userId != null && userId.equals(ss.getLockedByUserId())) {
                            mine = true;
                            secondsLeft = Math.max(1, Duration.between(now, ss.getLockedUntil()).getSeconds());
                        }
                    }
                    return new SeatMapItem(ss.getId(), ss.getSeat().getSeatRow(),
                            ss.getSeat().getSeatNumber(), ss.getSeat().getSeatType().name(),
                            status.name(), ss.getPrice(), mine, secondsLeft);
                })
                .toList();
    }

    private ShowSummary toSummary(Show s) {
        return new ShowSummary(s.getId(), s.getEvent().getId(), s.getEvent().getTitle(),
                s.getVenue().getName(), s.getVenue().getCity(),
                s.getShowTime(), s.getBasePrice());
    }
}