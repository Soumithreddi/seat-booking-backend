package com.Soumith_Reddy.seatbooking.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @AllArgsConstructor
public class ShowSummary {
    private Long id;
    private Long eventId;
    private String eventTitle;
    private String venueName;
    private String city;
    private LocalDateTime showTime;
    private BigDecimal basePrice;
}