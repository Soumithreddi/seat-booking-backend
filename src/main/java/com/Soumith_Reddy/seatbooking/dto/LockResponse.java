package com.Soumith_Reddy.seatbooking.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @AllArgsConstructor
public class LockResponse {
    private List<Long> showSeatIds;
    private LocalDateTime lockedUntil;
    private String message;
}