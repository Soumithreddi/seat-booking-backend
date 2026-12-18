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
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final VenueRepository venueRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public List<Venue> listVenues() {
        return venueRepository.findAll();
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
    public String generateSeats(Long venueId, SeatGenerationRequest req) {
        // locks the venue row, so a second request waits until the first one finishes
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
}