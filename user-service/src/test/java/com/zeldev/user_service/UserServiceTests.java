package com.zeldev.user_service;

import com.zeldev.user_service.entity.UserEntity;
import com.zeldev.user_service.enumeration.RoleType;
import com.zeldev.user_service.repository.UserRepository;
import com.zeldev.user_service.request.UserRequest;
import com.zeldev.user_service.response.UserCredentialsResponse;
import com.zeldev.user_service.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {
    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    @Test
    @DisplayName("Should register a user with an encoded password and the default role")
    void registerTest() {
        var request = new UserRequest("customer@example.com", "plain-password");
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");

        userService.register(request);

        var userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());

        var savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("customer@example.com");
        assertThat(savedUser.getPassword()).isEqualTo("encoded-password");
        assertThat(savedUser.getPassword()).isNotEqualTo(request.password());
        assertThat(savedUser.getRole()).isEqualTo(RoleType.USER);
        verify(passwordEncoder).encode("plain-password");
    }

    @Test
    @DisplayName("Should return credentials for the matching email")
    void findCredentialsByEmailTest() {
        var user = UserEntity.builder()
                .userId("user-123")
                .email("customer@example.com")
                .password("encoded-password")
                .role(RoleType.USER)
                .build();
        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));

        var result = userService.findCredentialsByEmail("customer@example.com");

        assertThat(result).contains(new UserCredentialsResponse(
                "user-123",
                "encoded-password",
                "USER"
        ));
        verify(userRepository).findByEmail("customer@example.com");
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Should return empty when no user matches the email")
    void findCredentialsByEmailNotFoundTest() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        var result = userService.findCredentialsByEmail("missing@example.com");

        assertThat(result).isEmpty();
        verify(userRepository).findByEmail("missing@example.com");
        verifyNoInteractions(passwordEncoder);
    }
}
