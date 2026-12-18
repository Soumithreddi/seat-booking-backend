package com.Soumith_Reddy.seatbooking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShowUpdateRequest {
    @NotNull private LocalDateTime showTime;
    @NotNull @Positive private BigDecimal basePrice;
}