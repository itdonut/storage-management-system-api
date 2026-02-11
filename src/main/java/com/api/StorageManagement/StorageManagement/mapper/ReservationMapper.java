package com.api.StorageManagement.StorageManagement.mapper;

import com.api.StorageManagement.StorageManagement.dto.reservation.ReservationResponse;
import com.api.StorageManagement.StorageManagement.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "userId", source = "user.id")
    ReservationResponse toResponse(Reservation reservation);
}
