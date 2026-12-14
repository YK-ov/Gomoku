package com.example.gomoku.services;

import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.User;

import java.util.List;

public interface AdminServiceInterface {
    //List<Match> getAllMatches();
    void ban(String adminNickname, String userNickname);
    void unban(String adminNickname, String userNickname);
    //Match getMatch(String adminNickname, String userNickname);
}
