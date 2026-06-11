package com.unispace.dto.response;

import com.unispace.domain.reservation.Reservation;
import com.unispace.domain.reservation.ReservationStatus;

public record ReservationView(
        Long id,
        Long spaceId,
        String spaceName,
        String spaceLocation,
        String userName,
        String userEmail,
        String startTime,
        String endTime,
        String purpose,
        String status,   // CONFIRMED | CANCELLED
        String createdAt
) {
    public static ReservationView from(Reservation r) {
        return new ReservationView(
                r.getId(),
                r.getRoom().getId(),
                r.getRoom().getName(),
                r.getRoom().getLocation(),
                r.getUser().getName(),
                r.getUser().getEmail(),
                r.getStartTime() != null ? r.getStartTime().toString() : null,
                r.getEndTime() != null ? r.getEndTime().toString() : null,
                r.getPurpose(),
                r.getStatus() == ReservationStatus.CANCELLED ? "CANCELLED" : "CONFIRMED",
                r.getCreatedAt() != null ? r.getCreatedAt().toString() : null
        );
    }
}
