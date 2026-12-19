package com.reservex.identity.api;

import com.reservex.identity.application.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users")
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @PatchMapping("/block")
    public ResponseEntity<UserDto> block(@RequestParam("userId") UUID userId) {
        return userService.block(userId);
    }

    @PatchMapping("/unBlock")
    public ResponseEntity<UserDto> unBlock(@RequestParam("userId") UUID userId) {
        return userService.unBlock(userId);
    }
}
