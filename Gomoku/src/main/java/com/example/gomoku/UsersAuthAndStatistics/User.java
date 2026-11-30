package com.example.gomoku.UsersAuthAndStatistics;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@DiscriminatorValue("USER")
public class User extends Account {
    private UserState state;

    private UserActivity activity;

    public User(String nickName, String hashedPassword) {
        super(nickName, hashedPassword);

        this.activity = UserActivity.InLobby;
        this.state = UserState.Active;
    }

    public void updateActivity(UserActivity newActivity) {
        this.activity = newActivity;
    }

    public boolean canLogin() {
        if (state == UserState.Active){
            return true;
        }

        return false;
    }
}