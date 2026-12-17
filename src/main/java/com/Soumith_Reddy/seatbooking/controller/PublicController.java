package com.Soumith_Reddy.seatbooking.controller;
import org.springframework.security.core.Authentication;
import com.Soumith_Reddy.seatbooking.dto.*;
import com.Soumith_Reddy.seatbooking.entity.Event;
import com.Soumith_Reddy.seatbooking.service.PublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicController {
    private final PublicService publicService;

    @GetMapping("/events")
    public List<Event> listEvents(@RequestParam(required = false) String category) {
        return publicService.listEvents(category);
    }

    @GetMapping("/events/{id}")
    public Event getEvent(@PathVariable Long id) {
        return publicService.getEvent(id);
    }

    @GetMapping("/events/{id}/shows")
    public List<ShowSummary> listShows(@PathVariable Long id) {
        return publicService.listShowsForEvent(id);
    }

    @GetMapping("/shows/{id}")
    public ShowSummary getShow(@PathVariable Long id) {
        return publicService.getShow(id);
    }
    @GetMapping("/shows/{id}/seats")
    public List<SeatMapItem> seatMap(@PathVariable Long id, Authentication auth) {
        return publicService.getSeatMap(id, auth == null ? null : auth.getName());
    }
}