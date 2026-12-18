package com.Soumith_Reddy.seatbooking.service;

import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.entity.*;
import com.Soumith_Reddy.seatbooking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final VenueRepository venueRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;

    public List<Venue> listVenues() {
        return venueRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ShowSummary> listAllShows() {
        return showRepository.findAll().stream()
                .sorted(Comparator.comparing(Show::getShowTime))
                .map(s -> new ShowSummary(s.getId(), s.getEvent().getId(), s.getEvent().getTitle(),
                        s.getVenue().getName(), s.getVenue().getCity(),
                        s.getShowTime(), s.getBasePrice()))
                .toList();
    }

    public Venue createVenue(Venue venue) {
        if (venueRepository.existsByNameIgnoreCaseAndCityIgnoreCase(venue.getName(), venue.getCity())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This venue already exists");
        }
        venue.setId(null);
        return venueRepository.save(venue);
    }

    public Event createEvent(Event event) {
        event.setId(null);
        return eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        if (showRepository.existsByEventId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This event still has shows. Delete its shows first.");
        }
        eventRepository.deleteById(id);
    }

    @Transactional
    public void deleteShow(Long id) {
        if (!showRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found");
        }
        if (bookingRepository.existsByShowId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This show has bookings and cannot be deleted.");
        }
        showSeatRepository.deleteByShowId(id);
        showSeatRepository.flush();
        showRepository.deleteById(id);
    }

    @Transactional
    public String generateSeats(Long venueId, SeatGenerationRequest req) {
        Venue venue = venueRepository.findByIdForUpdate(venueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found"));

        if (!seatRepository.findByVenueId(venueId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seats already generated for this venue");
        }
        if (req.getRows() > 26) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum 26 rows (A-Z)");
        }

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < req.getRows(); r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            SeatType type = r >= req.getRows() - req.getPremiumRows() ? SeatType.PREMIUM : SeatType.REGULAR;
            for (int n = 1; n <= req.getSeatsPerRow(); n++) {
                Seat seat = new Seat();
                seat.setVenue(venue);
                seat.setSeatRow(rowLabel);
                seat.setSeatNumber(n);
                seat.setSeatType(type);
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);
        return seats.size() + " seats created for " + venue.getName();
    }

    @Transactional
    public ShowResponse createShow(ShowRequest req) {
        Event event = eventRepository.findById(req.getEventId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        Venue venue = venueRepository.findByIdForUpdate(req.getVenueId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found"));

        if (showRepository.existsByEventIdAndVenueIdAndShowTime(
                event.getId(), venue.getId(), req.getShowTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A show for this event, venue and time already exists");
        }

        List<Seat> seats = seatRepository.findByVenueId(venue.getId());
        if (seats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Venue has no seats. Generate seats first.");
        }

        Show show = new Show();
        show.setEvent(event);
        show.setVenue(venue);
        show.setShowTime(req.getShowTime());
        show.setBasePrice(req.getBasePrice());
        show = showRepository.save(show);

        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            ShowSeat ss = new ShowSeat();
            ss.setShow(show);
            ss.setSeat(seat);
            ss.setStatus(SeatStatus.AVAILABLE);
            BigDecimal price = seat.getSeatType() == SeatType.PREMIUM
                    ? req.getBasePrice().multiply(new BigDecimal("1.5")).setScale(2, java.math.RoundingMode.HALF_UP)
                    : req.getBasePrice();
            ss.setPrice(price);
            showSeats.add(ss);
        }
        showSeatRepository.saveAll(showSeats);

        return new ShowResponse(show.getId(), event.getTitle(), venue.getName(),
                show.getShowTime(), show.getBasePrice(), showSeats.size());
    }
    @Transactional
    public Event updateEvent(Long id, Event in) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        event.setTitle(in.getTitle());
        event.setDescription(in.getDescription());
        event.setCategory(in.getCategory());
        event.setDurationMins(in.getDurationMins());
        event.setPosterUrl(in.getPosterUrl());
        return eventRepository.save(event);
    }

    @Transactional
    public ShowSummary updateShow(Long id, ShowUpdateRequest req) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));

        if (req.getShowTime().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Show time must be in the future");
        }
        boolean timeChanged = !req.getShowTime().equals(show.getShowTime());
        if (timeChanged && showRepository.existsByEventIdAndVenueIdAndShowTime(
                show.getEvent().getId(), show.getVenue().getId(), req.getShowTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A show for this event, venue and time already exists");
        }

        show.setShowTime(req.getShowTime());
        show.setBasePrice(req.getBasePrice());
        showRepository.save(show);

        // new price applies to seats that are still open; held and booked seats keep their price
        for (ShowSeat ss : showSeatRepository.findByShowId(id)) {
            if (ss.getStatus() == SeatStatus.AVAILABLE) {
                BigDecimal price = ss.getSeat().getSeatType() == SeatType.PREMIUM
                        ? req.getBasePrice().multiply(new BigDecimal("1.5")).setScale(2, RoundingMode.HALF_UP)
                        : req.getBasePrice();
                ss.setPrice(price);
            }
        }
        return new ShowSummary(show.getId(), show.getEvent().getId(), show.getEvent().getTitle(),
                show.getVenue().getName(), show.getVenue().getCity(),
                show.getShowTime(), show.getBasePrice());
    }
}