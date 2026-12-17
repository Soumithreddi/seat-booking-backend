package com.Soumith_Reddy.seatbooking.repository;

import com.Soumith_Reddy.seatbooking.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByEventId(Long eventId);
}
