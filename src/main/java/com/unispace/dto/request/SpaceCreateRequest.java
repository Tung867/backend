package com.unispace.dto.request;

import com.unispace.domain.room.SpaceType;
import jakarta.validation.constraints.NotBlank;

public record SpaceCreateRequest(
        @NotBlank String name,
        String description,
        Integer capacity,
        String location,
        String facilities,
        SpaceType spaceType,
        String building
) {}
