package com.codecollab.auth;

import com.codecollab.auth.dto.LoginRequest;
import com.codecollab.auth.dto.SignupRequest;
import com.codecollab.auth.repository.RefreshTokenRepository;
import com.codecollab.auth.service.AuthService;
import com.codecollab.security.JwtProperties;
import com.codecollab.security.JwtTokenProvider;
import com.codecollab.user.mapper.UserMapper;
import com.codecollab.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    void signupAndLogin() {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("Password@123");
        signup.setDisplayName("Test");

        var auth = authService.signup(signup);
        assertThat(auth.getAccessToken()).isNotBlank();
        assertThat(auth.getRefreshToken()).isNotBlank();

        LoginRequest login = new LoginRequest();
        login.setEmail("test@example.com");
        login.setPassword("Password@123");
        var loginAuth = authService.login(login);
        assertThat(loginAuth.getAccessToken()).isNotBlank();
    }
}
