package com.example.gomoku.web;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.LoginRequest;
import com.example.gomoku.dto.LoginResponse;
import com.example.gomoku.dto.RegisterRequest;
import com.example.gomoku.services.AuthServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthServiceInterface authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        AccountResponse accountResponse = authService.login(loginRequest.nickName(), loginRequest.password());
        String token = authService.issueTokenFor(accountResponse.nickname());

        return ResponseEntity.ok(new LoginResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest.nickName(), registerRequest.password());

        return ResponseEntity.status(HttpStatus.CREATED).body("Zarejestrowano użytkownika pomyślnie");
    }

}
