package com.example.gomoku.services.impl;

import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.Match.Match;
import com.example.gomoku.Match.MatchListener;
import com.example.gomoku.Match.SpectateManager;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.Admin;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserState;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.ActiveMatchResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.AdminServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class AdminService implements AdminServiceInterface {
    private final AccountRepository accountRepository;
    private final SpectateManager spectateManager;

    public AdminService(AccountRepository accountRepository, SpectateManager spectateManager) {
        this.accountRepository = accountRepository;
        this.spectateManager = spectateManager;
    }

    @Override
    public List<ActiveMatchResponse> getActiveMatches(String adminNickname) {
        Optional<Account> account = accountRepository.findByNickName(adminNickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + adminNickname + " nie ma w systemie");
        }

        if (!(account.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + " nie jest kontem administratora");
        }

        Admin admin = (Admin) account.get();

        List<Match> activeMatches = spectateManager.getActiveMatches(admin);
        List<ActiveMatchResponse> activeMatchResponses = new ArrayList<>();

        for (Match match : activeMatches){
            ActiveMatchResponse activeMatchResponse = new ActiveMatchResponse(match.getMatchId(), match.whitePlayerNickname(),
                    match.blackPlayerNickname(), match.isRated(), match.getStatus());

            activeMatchResponses.add(activeMatchResponse);
        }

        return activeMatchResponses;
    }

    @Override
    @Transactional
    public void ban(String adminNickname, String userNickname) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta admina o nicknamie " + adminNickname + " nie istnieje w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + adminNickname + " nie jest kontem admina");
        }

        Optional<Account> userAccount = accountRepository.findByNickName(userNickname);

        if (userAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + userNickname + " nie istnieje w systemie");
        }

        if (!(userAccount.get() instanceof User)){
            throw new IllegalArgumentException("Nie da się zbanować konta innego admina");
        }

        ((Admin) adminAccount.get()).banUser((User) userAccount.get());
        accountRepository.save(userAccount.get());
    }

    @Override
    @Transactional
    public void unban(String adminNickname, String userNickname) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta admina o nicknamie " + adminNickname + " nie istnieje w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + adminNickname + " nie jest kontem admina");
        }

        Optional<Account> userAccount = accountRepository.findByNickName(userNickname);

        if (userAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + userNickname + " nie istnieje w systemie");
        }

        ((Admin) adminAccount.get()).unbanUser((User) userAccount.get());
        accountRepository.save(userAccount.get());
    }

    @Override
    public ActiveMatchResponse getMatchOf(String adminNickname, String userNickname) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + adminNickname + " nie znaleziono w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + " nie jest kontem administratora");
        }

        Admin admin = (Admin) adminAccount.get();

        Optional<Account> userAccount = accountRepository.findByNickName(userNickname);

        if (userAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + userNickname + " nie znaleziono w systemie");
        }

        if (userAccount.get() instanceof Admin){
            throw new IllegalArgumentException("Nie można śledzić partii adminów");
        }

        User user = (User) userAccount.get();

        Match match = spectateManager.getMatchOfUser(admin, user);

        if (match == null){
            throw new IllegalArgumentException("Użytkownik " + userNickname + " nie jest w trakcie partii");
        }

        ActiveMatchResponse activeMatchResponse = new ActiveMatchResponse(match.getMatchId(), match.whitePlayerNickname(),
                match.blackPlayerNickname(), match.isRated(), match.getStatus());

        return activeMatchResponse;
    }

    @Override
    public void spectate(String adminNickname, String matchId, MatchListener listener) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + adminNickname + " nie znaleziono w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + " nie jest kontem administratora");
        }

        Admin admin = (Admin) adminAccount.get();

        Match match = spectateManager.getMatchById(matchId);
        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        spectateManager.spectate(admin, matchId, listener);
    }

    @Override
    public void stopSpectating(String adminNickname, String matchId) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + adminNickname + " nie znaleziono w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + " nie jest kontem administratora");
        }

        Admin admin = (Admin) adminAccount.get();

        Match match = spectateManager.getMatchById(matchId);

        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        spectateManager.stopSpectating(admin, matchId);
    }

    @Override
    public void terminateMatch(String adminNickname, String matchId) {
        Optional<Account> adminAccount = accountRepository.findByNickName(adminNickname);

        if (adminAccount.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + adminNickname + " nie znaleziono w systemie");
        }

        if (!(adminAccount.get() instanceof Admin)){
            throw new IllegalArgumentException("Konto o nicknamie " + " nie jest kontem administratora");
        }

        Admin admin = (Admin) adminAccount.get();

        Match match = spectateManager.getMatchById(matchId);

        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        match.finish(MatchResult.NoResult);
    }

    @Override
    public List<AccountResponse> getBannedAccounts() {
        List<AccountResponse> bannedAccountsList = new ArrayList<>();

        for (Account account : accountRepository.findAll()) {
            if (account instanceof User user){
                if (user.getState() == UserState.Banned){
                    AccountResponse accountResponse = new AccountResponse(user.getNickName(), user.getRole(),
                            user.getState().toString());

                    bannedAccountsList.add(accountResponse);
                }
            }
        }

        return bannedAccountsList;
    }

    @Override
    public List<AccountResponse> getActiveAccounts() {
        List<AccountResponse> activeAccountsList = new ArrayList<>();

        for (Account account : accountRepository.findAll()) {
            if (account instanceof User user){
                if (user.getState() == UserState.Active){
                    AccountResponse accountResponse = new AccountResponse(user.getNickName(), user.getRole(),
                            user.getState().toString());

                    activeAccountsList.add(accountResponse);
                }
            }
        }

        return activeAccountsList;
    }

}
