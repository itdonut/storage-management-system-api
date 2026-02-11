package com.api.StorageManagement.StorageManagement.repository;

import com.api.StorageManagement.StorageManagement.entity.Reservation;
import com.api.StorageManagement.StorageManagement.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByItemId(String itemId);

    /**
     * Checks for overlapping active reservations on the same item.
     * Two reservations overlap when: existing.start < new.end AND existing.end >
     * new.start
     */
    @Query("SELECT r FROM Reservation r WHERE r.itemId = :itemId " +
            "AND r.status NOT IN ('CANCELLED', 'EXPIRED') " +
            "AND r.startDate < :endDate AND r.endDate > :startDate " +
            "AND (:excludeId IS NULL OR r.id <> :excludeId)")
    List<Reservation> findOverlappingReservations(
            @Param("itemId") String itemId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("excludeId") Long excludeId);

    List<Reservation> findByStatus(ReservationStatus status);
}
