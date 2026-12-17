package com.Soumith_Reddy.seatbooking.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class LockRequest {
    @NotEmpty private List<Long> showSeatIds;
}