package com.example.gomoku.services;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;

import java.util.List;

public interface UserServiceInterface {
    List<Account> findAllUsers();
    Account findById(String id);
    Account findByLogin(String nickName);
    void register(String nickName, String password);
    boolean changeNickname(String oldNickName, String newNickName, String password);
}
