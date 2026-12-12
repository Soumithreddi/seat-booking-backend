package com.Soumith_Reddy.seatbooking.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SeatGenerationRequest {
    @Min(1) private int rows;
    @Min(1) private int seatsPerRow;
    @Min(0) private int premiumRows;   // first N rows become PREMIUM
}