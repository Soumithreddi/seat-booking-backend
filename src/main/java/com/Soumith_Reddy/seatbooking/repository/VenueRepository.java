package com.Soumith_Reddy.seatbooking.repository;

import com.Soumith_Reddy.seatbooking.entity.Venue;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface VenueRepository extends JpaRepository<Venue, Long> {
    boolean existsByNameIgnoreCaseAndCityIgnoreCase(String name, String city);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venue v where v.id = :id")
    Optional<Venue> findByIdForUpdate(@Param("id") Long id);
}