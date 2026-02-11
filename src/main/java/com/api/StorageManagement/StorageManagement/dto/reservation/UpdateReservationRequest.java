package com.api.StorageManagement.StorageManagement.dto.reservation;

import com.api.StorageManagement.StorageManagement.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReservationRequest {

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private ReservationStatus status;
    private String notes;
}
