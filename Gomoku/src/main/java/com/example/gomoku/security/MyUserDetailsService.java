package com.example.gomoku.security;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {
    private final AccountRepository accountRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByNickName(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));

        if (!account.canLogin()){
            throw new DisabledException("Konto jest zablokowane " + username);
        }

        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole()));

        return new User(account.getNickName(), account.getHashedPassword(), authorities);
    }
}
