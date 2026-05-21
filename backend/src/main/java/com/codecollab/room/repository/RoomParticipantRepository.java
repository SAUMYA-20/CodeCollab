package com.codecollab.room.repository;

import com.codecollab.room.entity.Room;
import com.codecollab.room.entity.RoomParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomParticipantRepository extends JpaRepository<RoomParticipant, UUID> {
    List<RoomParticipant> findByRoom(Room room);
    Optional<RoomParticipant> findByRoomAndUserId(Room room, UUID userId);
    boolean existsByRoomAndUserId(Room room, UUID userId);
    int countByRoom(Room room);
    void deleteByRoomAndUserId(Room room, UUID userId);
}
