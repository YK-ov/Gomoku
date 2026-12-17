package com.example.gomoku.UsersAuthAndStatistics;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Leaderboard {
    private List<Statistics> statisticsList;

    public Leaderboard() {
        this.statisticsList = new ArrayList<>();
    }

    public List<Statistics> getTopN(int n) {
        int limit = Math.min(n, statisticsList.size());
        return new ArrayList<>(statisticsList.subList(0, limit));
    }

    public Statistics getStatisticsByName(String nickName) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getNickName().equals(nickName)) {
                return statisticsList.get(i);
            }
        }

        return null;
    }

    public Statistics getStatisticsOf(Account account) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getId().equals(account.getId())) {
                return statisticsList.get(i);
            }
        }

        return null;
    }

    public void refresh() {
        Collections.sort(statisticsList, Comparator.comparingInt(Statistics::getRating).reversed());
    }

    public int getRating(Account account) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getId().equals(account.getId())) {
                return statisticsList.get(i).getRating();
            }
        }

        return 0;
    }

    public void addStatistics(Statistics statistics) {
        statisticsList.add(statistics);
    }

    public void removeStatistics(Statistics statistics) {
        statisticsList.remove(statistics);
    }

    public List<Statistics> getStatisticsList() {
        return statisticsList;
    }
}