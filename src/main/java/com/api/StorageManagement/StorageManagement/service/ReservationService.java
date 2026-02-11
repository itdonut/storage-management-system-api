package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.dto.reservation.CreateReservationRequest;
import com.api.StorageManagement.StorageManagement.dto.reservation.ReservationResponse;
import com.api.StorageManagement.StorageManagement.dto.reservation.UpdateReservationRequest;
import com.api.StorageManagement.StorageManagement.entity.Reservation;
import com.api.StorageManagement.StorageManagement.entity.User;
import com.api.StorageManagement.StorageManagement.enums.ReservationStatus;
import com.api.StorageManagement.StorageManagement.exception.InvalidStateTransitionException;
import com.api.StorageManagement.StorageManagement.exception.ReservationConflictException;
import com.api.StorageManagement.StorageManagement.exception.ResourceNotFoundException;
import com.api.StorageManagement.StorageManagement.mapper.ReservationMapper;
import com.api.StorageManagement.StorageManagement.repository.ReservationRepository;
import com.api.StorageManagement.StorageManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final ReservationMapper reservationMapper;

    /**
     * Allowed state transitions for reservations.
     */
    private static final Map<ReservationStatus, Set<ReservationStatus>> ALLOWED_TRANSITIONS = Map.of(
            ReservationStatus.CREATED, Set.of(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED),
            ReservationStatus.CONFIRMED, Set.of(ReservationStatus.CANCELLED, ReservationStatus.EXPIRED),
            ReservationStatus.CANCELLED, Set.of(),
            ReservationStatus.EXPIRED, Set.of());

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Validate no overlapping active reservations
        validateNoOverlap(request.getItemId(), request.getStartDate(),
                request.getEndDate(), null);

        Reservation reservation = Reservation.builder()
                .itemId(request.getItemId())
                .user(user)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .notes(request.getNotes())
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id));
        return reservationMapper.toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id));

        // Validate status transition
        if (request.getStatus() != null) {
            validateTransition(reservation.getStatus(), request.getStatus());
            reservation.setStatus(request.getStatus());
        }

        // Validate overlap if dates changed
        if (request.getStartDate() != null || request.getEndDate() != null) {
            var startDate = request.getStartDate() != null
                    ? request.getStartDate()
                    : reservation.getStartDate();
            var endDate = request.getEndDate() != null
                    ? request.getEndDate()
                    : reservation.getEndDate();
            validateNoOverlap(reservation.getItemId(), startDate, endDate, id);

            if (request.getStartDate() != null)
                reservation.setStartDate(request.getStartDate());
            if (request.getEndDate() != null)
                reservation.setEndDate(request.getEndDate());
        }

        if (request.getNotes() != null)
            reservation.setNotes(request.getNotes());

        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponse(saved);
    }

    @Transactional
    public void deleteReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }

    private void validateNoOverlap(String itemId, java.time.LocalDateTime startDate,
            java.time.LocalDateTime endDate, Long excludeId) {
        List<Reservation> overlapping = reservationRepository
                .findOverlappingReservations(itemId, startDate, endDate, excludeId);
        if (!overlapping.isEmpty()) {
            throw new ReservationConflictException(
                    "Reservation conflicts with " + overlapping.size()
                            + " existing reservation(s) for item: " + itemId);
        }
    }

    private void validateTransition(ReservationStatus current, ReservationStatus target) {
        Set<ReservationStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new InvalidStateTransitionException(
                    "Cannot transition reservation from " + current + " to " + target);
        }
    }
}
