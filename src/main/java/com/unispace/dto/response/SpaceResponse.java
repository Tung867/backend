package com.unispace.dto.response;

import com.unispace.domain.room.Room;
import com.unispace.domain.room.SpaceType;

public record SpaceResponse(
        Long id,
        String name,
        String description,
        Integer capacity,
        String location,
        String facilities,
        String status,           // AVAILABLE | UNAVAILABLE
        SpaceType spaceType,     // MEETING_ROOM | INDIVIDUAL_SEAT
        String building,
        String createdAt
) {
    public static SpaceResponse from(Room r) {
        return new SpaceResponse(
                r.getId(), r.getName(), r.getDescription(),
                r.getCapacity(), r.getLocation(), r.getFacilitiesText(),
                r.isActive() ? "AVAILABLE" : "UNAVAILABLE",
                r.getSpaceType(), r.getBuilding(),
                r.getCreatedAt() != null ? r.getCreatedAt().toString() : null
        );
    }
}
