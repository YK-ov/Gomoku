package com.example.gomoku.LobbyAndChats;

import com.example.gomoku.UsersAuthAndStatistics.Account;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ActiveAccountsBoard {
    private Map<Account, Instant> accountsLastSeen;
    Duration limit;

    public ActiveAccountsBoard() {
        this.accountsLastSeen = new ConcurrentHashMap<>();
        limit = Duration.ofSeconds(30);
    }

    void add(Account account){
        accountsLastSeen.put(account, Instant.now());
    }

    void remove(Account account){
        accountsLastSeen.remove(account);
    }

    public void markSeen(Account account){
        Instant now = Instant.now();

        accountsLastSeen.computeIfPresent(account, (key, val) -> now);
    }

    public Map<Account, Instant> getAccountsLastSeen() {
        return Map.copyOf(accountsLastSeen);
    }

    public Account getAccountByNickname(String nickname){
        for (Map.Entry<Account, Instant> entry : accountsLastSeen.entrySet()) {
            if (entry.getKey().getNickName().equals(nickname)){
                return entry.getKey();
            }
        }

        return null;
    }

    public List<Account> getAccounts(){
        return new ArrayList<>(accountsLastSeen.keySet());
    }

    public List<Account> refresh() {
        Instant now = Instant.now();
        List<Account> toRemove = new CopyOnWriteArrayList<>();

        for (Map.Entry<Account, Instant> entry: accountsLastSeen.entrySet()){
            Instant lastSeenTime = entry.getValue();

            Instant limitedTime = lastSeenTime.plusSeconds(limit.toSeconds());

            if (limitedTime.isBefore(now)){
                toRemove.add(entry.getKey());
            }
        }

        return toRemove;
    }

}