package com.example.gomoku.services;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.dto.AccountResponse;

public interface AuthServiceInterface {
    AccountResponse login(String nickName, String password);
    AccountResponse register(String nickName, String password);
    String issueTokenFor(String nickName);
}
