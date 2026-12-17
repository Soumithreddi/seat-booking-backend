package com.Soumith_Reddy.seatbooking.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @AllArgsConstructor
public class SeatMapItem {
    private Long showSeatId;
    private String seatRow;
    private int seatNumber;
    private String seatType;
    private String status;      // AVAILABLE, LOCKED or BOOKED
    private BigDecimal price;
    private boolean mine;       // true if the logged-in user is holding this seat
    private long secondsLeft;   // time left on my hold (0 if not mine)
}