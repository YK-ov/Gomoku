package com.example.gomoku.services.impl;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.Admin;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.AdminServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class AdminService implements AdminServiceInterface {
    private AccountRepository accountRepository;

    public AdminService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public void ban(String adminNickname, String userNickname) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta admina o nicknamie " + adminNickname + " nie istnieje w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + adminNickname + " nie jest kontem admina");
        }

        Optional<Account> userAccount = accountRepository.findByNickName(userNickname);

        if (userAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + userNickname + " nie istnieje w systemie");
        }

        if (!(userAccount.get() instanceof User)){
            throw new IllegalArgumentException("Nie da się zbanować konta innego admina");
        }

        ((Admin) adminAccount.get()).banUser((User) userAccount.get());
        accountRepository.save(userAccount.get());
    }

    @Override
    @Transactional
    public void unban(String adminNickname, String userNickname) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta admina o nicknamie " + adminNickname + " nie istnieje w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + adminNickname + " nie jest kontem admina");
        }

        Optional<Account> userAccount = accountRepository.findByNickName(userNickname);

        if (userAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + userNickname + " nie istnieje w systemie");
        }

        ((Admin) adminAccount.get()).unbanUser((User) userAccount.get());
        accountRepository.save(userAccount.get());
    }

}
