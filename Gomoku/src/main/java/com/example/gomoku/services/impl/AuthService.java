package com.example.gomoku.services.impl;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.security.JwtService;
import com.example.gomoku.services.AuthServiceInterface;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class AuthService implements AuthServiceInterface {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public AuthService(AccountRepository accountRepository, PasswordEncoder passwordEncoder, JwtService jwtService, UserDetailsService userDetailsService) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public AccountResponse login(String nickName, String password) {
        Optional<Account> accountFound = accountRepository.findByNickName(nickName);

        if (accountFound.isEmpty()){
            throw new IllegalArgumentException("Niepoprawny nickname lub hasło");
        }

        if (!accountFound.get().canLogin()){
            throw new IllegalArgumentException("Konto jest zablokowane");
        }

        if (!passwordEncoder.matches(password, accountFound.get().getHashedPassword())){
            throw new IllegalArgumentException("Niepoprawny nickname lub hasło");
        }

        String state = null;
        String activity = null;

        if (accountFound.get() instanceof User user){
            state = user.getState().toString();
            activity = user.getActivity().toString();
        }

        AccountResponse response = new AccountResponse(accountFound.get().getNickName(), accountFound.get().getRole(), state, activity);

        return response;
    }

    @Override
    @Transactional
    public AccountResponse register(String nickName, String password) {
        Optional<Account> foundAccount = accountRepository.findByNickName(nickName);

        if (foundAccount.isPresent()){
            throw new IllegalArgumentException("Konto o nicknamie " + nickName + " już istnieje w systemie");
        }

        User user = new User(nickName, passwordEncoder.encode(password));

        AccountResponse response = new AccountResponse(user.getNickName(), user.getRole(), user.getState().toString(), user.getActivity().toString());

        return response;
    }

    @Override
    public String issueTokenFor(String nickName) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(nickName);

        return jwtService.generateToken(userDetails);
    }
}
