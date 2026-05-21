package com.codecollab.room.repository;

import com.codecollab.room.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {
    Optional<Room> findByRoomCode(String roomCode);

    @Query("SELECT r FROM Room r JOIN FETCH r.host WHERE r.host.id = :hostId ORDER BY r.createdAt DESC")
    List<Room> findByHostId(UUID hostId);
}
