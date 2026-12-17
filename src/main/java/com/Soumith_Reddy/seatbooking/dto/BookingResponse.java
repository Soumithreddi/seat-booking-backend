package com.Soumith_Reddy.seatbooking.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long showId;
    private String eventTitle;
    private String venueName;
    private LocalDateTime showTime;
    private List<String> seats;      // e.g. ["A1", "A2"]
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
}