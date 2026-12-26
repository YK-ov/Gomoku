package com.example.gomoku.web;

import com.example.gomoku.dto.ChangeNicknameRequest;
import com.example.gomoku.dto.RegisterRequest;
import com.example.gomoku.services.UserServiceInterface;
import com.example.gomoku.services.impl.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserServiceInterface userService;

    public UserController(UserServiceInterface userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> registerUser(@RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest.nickName(), registerRequest.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/change-nickname")
    public ResponseEntity<Void> changeNickname(@RequestBody ChangeNicknameRequest changeNicknameRequest, Principal principal) {
        boolean changed = userService.changeNickname(principal.getName(),changeNicknameRequest.newNickname(), changeNicknameRequest.password());

        if (!changed) {
            ResponseEntity.badRequest().build();
        }

        return ResponseEntity.noContent().build();
    }

}
