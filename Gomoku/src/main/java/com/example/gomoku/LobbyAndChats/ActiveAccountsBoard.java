package com.example.gomoku.LobbyAndChats;

import com.example.gomoku.UsersAuthAndStatistics.Account;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ActiveAccountsBoard {

//    /**
//     * Default constructor
//     */
//    public ActiveAccountsBoard() {
//    }
//
//    /**
//     *
//     */
    private List<Account> accountOnlineList;


    /**
     * 
     */
    public ActiveAccountsBoard() {
        this.accountOnlineList = new CopyOnWriteArrayList<>();
    }

    void add(Account account){
        accountOnlineList.add(account);
    }

    void remove(Account account){
        accountOnlineList.remove(account);
    }

    /**
     * @return
     */
    public void refresh() {

    }

}