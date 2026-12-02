package com.zeldev.user_service.service;

import com.zeldev.user_service.entity.UserEntity;
import com.zeldev.user_service.enumeration.RoleType;
import com.zeldev.user_service.repository.UserRepository;
import com.zeldev.user_service.request.UserRequest;
import com.zeldev.user_service.response.UserCredentialsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(UserRequest request) {
        var user = UserEntity.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(RoleType.USER)
                .build();

        userRepository.save(user);
        log.info("Registered user {}", user.getUserId());
    }

    @Transactional(readOnly = true)
    public Optional<UserCredentialsResponse> findCredentialsByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(user -> new UserCredentialsResponse(
                        user.getUserId(),
                        user.getPassword(),
                        user.getRole().name()
                ));
    }
}
