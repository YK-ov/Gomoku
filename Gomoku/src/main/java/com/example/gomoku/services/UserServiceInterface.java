package com.example.gomoku.services;

import com.example.gomoku.UsersAuthAndStatistics.User;

import java.util.List;

public interface UserServiceInterface {
    List<User> findAllUsers();
    User findById(String id);
    User findByLogin(String login);
    void deleteUser(String id, String loggedUserId);
    void register(String nickName, String password);
}
