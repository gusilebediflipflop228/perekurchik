package org.example.Controller;

import org.example.DTO.UserShortResponse;
import org.example.Repository.UserRepository;
import org.example.Repository.UserResponse;
import org.example.Service.UserService;
import org.example.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserShortResponse> getCurrentUser() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) {
                UserShortResponse response = new UserShortResponse();
                response.setId(0L);
                response.setNickname("no-user");
                return ResponseEntity.ok(response);
            }

            User firstUser = users.get(0);
            UserShortResponse response = new UserShortResponse();
            response.setId(firstUser.getId());
            response.setNickname(firstUser.getNickname());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserShortResponse> getUserById(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            UserShortResponse response = new UserShortResponse();
            response.setId(user.getId());
            response.setNickname(user.getNickname());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping
    public ResponseEntity<List<UserShortResponse>> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            List<UserShortResponse> responses = users.stream().map(user -> {
                UserShortResponse response = new UserShortResponse();
                response.setId(user.getId());
                response.setNickname(user.getNickname());
                return response;
            }).toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/test")
    public String test() {
        return "User controller working!";
    }
}