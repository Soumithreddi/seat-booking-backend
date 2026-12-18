package com.Soumith_Reddy.seatbooking.controller;
import java.util.List;
import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.entity.*;
import com.Soumith_Reddy.seatbooking.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @PostMapping("/venues")
    public ResponseEntity<Venue> createVenue(@RequestBody Venue venue) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createVenue(venue));
    }

    @PostMapping("/venues/{venueId}/seats/generate")
    public ResponseEntity<String> generateSeats(@PathVariable Long venueId,
                                                @Valid @RequestBody SeatGenerationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.generateSeats(venueId, req));
    }

    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createEvent(event));
    }

    @PostMapping("/shows")
    public ResponseEntity<ShowResponse> createShow(@Valid @RequestBody ShowRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createShow(req));
    }
    @GetMapping("/venues")
    public List<Venue> listVenues() {
        return adminService.listVenues();
    }
    @GetMapping("/shows")
    public List<ShowSummary> listAllShows() {
        return adminService.listAllShows();
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        adminService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<Void> deleteShow(@PathVariable Long id) {
        adminService.deleteShow(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/events/{id}")
    public Event updateEvent(@PathVariable Long id, @RequestBody Event event) {
        return adminService.updateEvent(id, event);
    }

    @PutMapping("/shows/{id}")
    public ShowSummary updateShow(@PathVariable Long id, @Valid @RequestBody ShowUpdateRequest req) {
        return adminService.updateShow(id, req);
    }
}