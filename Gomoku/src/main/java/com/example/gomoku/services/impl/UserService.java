package com.example.gomoku.services.impl;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.security.JwtService;
import com.example.gomoku.services.UserServiceInterface;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService implements UserServiceInterface {
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;

    public UserService(AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, AccountRepository accountRepository) {
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAllUsers() {
        return accountRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Account findById(String id) {
        Optional<Account> foundAccount = accountRepository.findById(id);

        if (foundAccount.isEmpty()){
            throw new IllegalArgumentException("Użytkownika o id " + id + " nie znaleziono w systemie");
        }


        return foundAccount.get();
    }

    @Override
    @Transactional (readOnly = true)
    public Account findByLogin(String nickName) {
        Optional<Account> foundAccount = accountRepository.findByNickName(nickName);

        if (foundAccount.isEmpty()){
            throw new IllegalArgumentException("Użytkownika o nicknamie " + nickName + " nie znaleziono w systemie");
        }

        return foundAccount.get();
    }

    @Override
    @Transactional
    public void register(String nickName, String password) {
        if (nickName == null || nickName.isBlank() || nickName.length() < 3) {
            throw new IllegalArgumentException("Nickname nie może być pusty");
        }

        if (nickName.length() > 8){
            throw new IllegalArgumentException("Nickname nie może być dłuższy od 8 znaków");
        }

        if (password == null || password.isBlank()){
            throw new IllegalArgumentException("Hasło nie może być puste");
        }

        if (password.length() > 16){
            throw new IllegalArgumentException("Hasło nie może być dłuższe od 16 znaków");
        }

        if (accountRepository.findByNickName(nickName).isPresent()){
            throw new IllegalArgumentException("Użytkownik już istnieje");
        }

        User user = new User(nickName, passwordEncoder.encode(password));

        accountRepository.save(user);
    }

    @Override
    @Transactional
    public boolean changeNickname(String oldNickName, String newNickName, String password) {
        if (newNickName == null || newNickName.isBlank() || newNickName.length() < 3 || newNickName.length() > 8) {
            return false;
        }

        Optional<Account> account = accountRepository.findByNickName(oldNickName);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Użytkownika o nicknamie " + oldNickName + " nie znaleziono w systemie");
        }

        if (password == null || password.isBlank() ||!passwordEncoder.matches(password, newNickName)){
            return false;
        }

        if (accountRepository.findByNickName(newNickName).isPresent()){
            return false;
        }

        account.get().setNickName(newNickName);

        accountRepository.save(account.get());

        return true;
    }


}
