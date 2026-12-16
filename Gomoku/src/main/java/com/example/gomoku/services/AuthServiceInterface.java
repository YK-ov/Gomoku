package com.example.gomoku.services;

import com.example.gomoku.UsersAuthAndStatistics.Account;

public interface AuthServiceInterface {
    Account login(String nickName, String password);
    Account register(String nickName, String password);
    String issueTokenFor(String nickName);
}
