package com.Soumith_Reddy.seatbooking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShowRequest {
    @NotNull private Long eventId;
    @NotNull private Long venueId;
    @NotNull private LocalDateTime showTime;
    @NotNull private BigDecimal basePrice;
}