package com.Soumith_Reddy.seatbooking.service;

import com.Soumith_Reddy.seatbooking.entity.*;
import com.Soumith_Reddy.seatbooking.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LockExpiryScheduler {
    private final ShowSeatRepository showSeatRepository;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpiredLocks() {
        List<ShowSeat> expired = showSeatRepository
                .findByStatusAndLockedUntilBefore(SeatStatus.LOCKED, LocalDateTime.now());
        for (ShowSeat ss : expired) {
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setLockedByUserId(null);
            ss.setLockedUntil(null);
        }
        try {
            showSeatRepository.saveAll(expired);
        } catch (OptimisticLockingFailureException e) {
            // someone changed a seat at the same moment; the next run will retry
        }
    }
}