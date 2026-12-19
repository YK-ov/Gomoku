package com.example.gomoku.UsersAuthAndStatistics;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Transactional
public class Leaderboard {
    private List<Statistics> statisticsList;

    public Leaderboard() {
        this.statisticsList = new ArrayList<>();
    }

    public synchronized List<Statistics> getTopN(int n) {
        List<Statistics> top = new ArrayList<>();

        int limit = Math.min(n, statisticsList.size());

        for (int i = 0; i < limit; i++) {
            top.add(statisticsList.get(i));
        }

        return top;
    }

    public synchronized Statistics getStatisticsByName(String nickName) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getNickName().equals(nickName)) {
                return statisticsList.get(i);
            }
        }

        return null;
    }

    public synchronized Statistics getStatisticsOf(Account account) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getId().equals(account.getId())) {
                return statisticsList.get(i);
            }
        }

        return null;
    }

    public synchronized void refresh() {
        statisticsList.sort(Comparator.comparingInt(Statistics::getRating).reversed());
    }

    public synchronized int getRating(Account account) {
        for (int i = 0; i < statisticsList.size(); i++) {
            if (statisticsList.get(i).getAccount().getId().equals(account.getId())) {
                return statisticsList.get(i).getRating();
            }
        }

        return 0;
    }

    public synchronized void addStatistics(Statistics statistics) {
        statisticsList.add(statistics);
    }

    public synchronized void removeStatistics(Statistics statistics) {
        statisticsList.remove(statistics);
    }

    public synchronized List<Statistics> getStatisticsList() {
        return statisticsList;
    }

    public synchronized List<Statistics> applyMatchResult(Account white, Account black, MatchResult result, int ratingChangeWhite, int ratingChangeBlack) {
        Statistics whiteStatistics = null;
        Statistics blackStatistics = null;

        if (white != null) {
            whiteStatistics = getStatisticsOf(white);

            if (whiteStatistics == null) {
                throw new IllegalStateException("Brak statystyk gracza " + white.getNickName() + " w rankingu");
            }
        }

        if (black != null) {
            blackStatistics = getStatisticsOf(black);

            if (blackStatistics == null) {
                throw new IllegalStateException("Brak statystyk gracza " + black.getNickName() + " w rankingu");
            }
        }

        List<Statistics> snapshot = new ArrayList<>();

        if (white != null) {
            applyResult(whiteStatistics, result, ColorType.White, ratingChangeWhite);
            snapshot.add(whiteStatistics.copy());
        }

        if (black != null) {
            applyResult(blackStatistics, result, ColorType.Black, ratingChangeBlack);
            snapshot.add(blackStatistics.copy());
        }

        return snapshot;
    }

    public void applyResult(Statistics statistics, MatchResult result, ColorType colorType, int ratingChange) {
        if (result == MatchResult.Draw){
            statistics.recordDraw(ratingChange);
        }
        else if (result == MatchResult.WhiteWon && colorType == ColorType.White){
            statistics.recordWin(ratingChange);
        }
        else if (result == MatchResult.BlackWon && colorType == ColorType.Black){
            statistics.recordWin(ratingChange);
        }
        else if (result == MatchResult.WhiteWon && colorType == ColorType.Black){
            statistics.recordLoss(ratingChange);
        }
        else if (result == MatchResult.BlackWon && colorType == ColorType.White){
            statistics.recordLoss(ratingChange);
        }
    }

    public synchronized void replaceAll(List<Statistics> statisticsList) {
        if (statisticsList == null) {
            throw new IllegalArgumentException("Statystyki nie mogą być puste");
        }

        List<Statistics> copy = new ArrayList<>(statisticsList);

        this.statisticsList.clear();
        this.statisticsList.addAll(copy);
        refresh();
    }

}