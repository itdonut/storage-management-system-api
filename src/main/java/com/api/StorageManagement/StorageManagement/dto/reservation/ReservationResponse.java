package com.api.StorageManagement.StorageManagement.dto.reservation;

import com.api.StorageManagement.StorageManagement.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {

    private Long id;
    private String itemId;
    private Long userId;
    private ReservationStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
