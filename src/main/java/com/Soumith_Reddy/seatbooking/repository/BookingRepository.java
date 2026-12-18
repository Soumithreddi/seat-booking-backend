package com.Soumith_Reddy.seatbooking.repository;

import com.Soumith_Reddy.seatbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserEmailOrderByCreatedAtDesc(String email);
    boolean existsByShowId(Long showId);
}
