package com.unispace.service;

import com.unispace.domain.room.Room;
import com.unispace.domain.room.RoomRepository;
import com.unispace.dto.request.SpaceCreateRequest;
import com.unispace.dto.response.SpaceResponse;
import com.unispace.exception.BusinessException;
import com.unispace.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SpaceService {

    private final RoomRepository roomRepository;

    public SpaceService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> list() {
        return roomRepository.findAll().stream().map(SpaceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SpaceResponse get(Long id) {
        return SpaceResponse.from(find(id));
    }

    @Transactional
    public SpaceResponse create(SpaceCreateRequest req) {
        Room room = Room.builder()
                .name(req.name())
                .description(req.description())
                .capacity(req.capacity())
                .location(req.location())
                .facilitiesText(req.facilities())
                .spaceType(req.spaceType())
                .building(req.building())
                .active(true)
                .build();
        return SpaceResponse.from(roomRepository.save(room));
    }

    @Transactional
    public SpaceResponse update(Long id, SpaceCreateRequest req) {
        Room room = find(id);
        if (req.name() != null) room.setName(req.name());
        if (req.description() != null) room.setDescription(req.description());
        if (req.capacity() != null) room.setCapacity(req.capacity());
        if (req.location() != null) room.setLocation(req.location());
        if (req.facilities() != null) room.setFacilitiesText(req.facilities());
        if (req.spaceType() != null) room.setSpaceType(req.spaceType());
        if (req.building() != null) room.setBuilding(req.building());
        return SpaceResponse.from(room);
    }

    @Transactional
    public SpaceResponse updateStatus(Long id, String status) {
        Room room = find(id);
        room.setActive("AVAILABLE".equalsIgnoreCase(status));
        return SpaceResponse.from(room);
    }

    private Room find(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROOM_NOT_FOUND));
    }
}
