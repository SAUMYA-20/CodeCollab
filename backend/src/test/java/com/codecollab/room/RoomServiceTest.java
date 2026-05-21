package com.codecollab.room;

import com.codecollab.auth.dto.SignupRequest;
import com.codecollab.auth.service.AuthService;
import com.codecollab.room.dto.CreateRoomRequest;
import com.codecollab.room.service.RoomService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RoomServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private RoomService roomService;

    private java.util.UUID userId;

    @BeforeEach
    void setup() {
        SignupRequest req = new SignupRequest();
        req.setUsername("roomuser");
        req.setEmail("room@example.com");
        req.setPassword("Password@123");
        userId = authService.signup(req).getUser().getId();
    }

    @Test
    void createAndJoinRoom() {
        CreateRoomRequest create = new CreateRoomRequest();
        create.setName("Interview Room");
        var room = roomService.create(create, userId);
        assertThat(room.getRoomCode()).hasSize(6);

        SignupRequest req2 = new SignupRequest();
        req2.setUsername("joiner");
        req2.setEmail("joiner@example.com");
        req2.setPassword("Password@123");
        var user2 = authService.signup(req2).getUser().getId();

        var joined = roomService.join(room.getRoomCode(), user2);
        assertThat(joined.getParticipantCount()).isEqualTo(2);
    }
}
