package com.example.gomoku.UsersAuthAndStatistics;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends Account {
    public Admin(String nickName, String hashedPassword) {
        super(nickName, hashedPassword);
    }

    public void banUser(User user) {
        if (user == null){
            return;
        }

        if (user.getState() == UserState.Active) {
            user.setState(UserState.Banned);
        }

    }

    public void unbanUser(User user) {
        if (user == null){
            return;
        }

        if (user.getState() == UserState.Banned){
            user.setState(UserState.Active);
        }

    }

    @Override
    public boolean canLogin() {
        return true; // admin nie moze dostac bana
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}