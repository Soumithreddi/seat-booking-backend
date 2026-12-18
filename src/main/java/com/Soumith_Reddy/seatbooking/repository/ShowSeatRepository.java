package com.Soumith_Reddy.seatbooking.repository;

import com.Soumith_Reddy.seatbooking.entity.ShowSeat;
import com.Soumith_Reddy.seatbooking.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowId(Long showId);
    List<ShowSeat> findByStatusAndLockedUntilBefore(SeatStatus status, LocalDateTime time);
    List<ShowSeat> findByShowIdAndStatusAndLockedByUserId(Long showId, SeatStatus status, Long lockedByUserId);
    void deleteByShowId(Long showId);
}