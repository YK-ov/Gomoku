package com.example.gomoku.services;

public interface MatchMakingServiceInterface {
    void joinQueue(String nickname);
    void leaveQueue(String nickname);
    void findMatches();
}
