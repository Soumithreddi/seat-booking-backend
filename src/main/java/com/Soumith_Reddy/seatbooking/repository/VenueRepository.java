package com.Soumith_Reddy.seatbooking.repository;

import com.Soumith_Reddy.seatbooking.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}