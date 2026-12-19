package com.reservex.identity.application;

import com.reservex.identity.api.UserDto;
import com.reservex.identity.api.UserMapper;
import com.reservex.identity.domain.UserEntity;
import com.reservex.identity.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    public ResponseEntity<UserDto> block(UUID userId) {
        return setEnabled(userId, false);
    }

    public ResponseEntity<UserDto> unBlock(UUID userId) {
        return setEnabled(userId, true);
    }

    private ResponseEntity<UserDto> setEnabled(UUID userId, boolean enabled) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setEnabled(enabled);
        return ResponseEntity.ok(userMapper.toDto(userRepository.save(user)));
    }
}
