package com.Soumith_Reddy.seatbooking.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @AllArgsConstructor
public class ShowResponse {
    private Long id;
    private String eventTitle;
    private String venueName;
    private LocalDateTime showTime;
    private BigDecimal basePrice;
    private int seatsCreated;
}