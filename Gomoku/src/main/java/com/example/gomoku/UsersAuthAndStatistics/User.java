package com.example.gomoku.UsersAuthAndStatistics;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor

@Entity
@DiscriminatorValue("USER")
public class User extends Account {
    @Column(name = "user_state")
    @Enumerated(EnumType.STRING)
    private UserState state;

    @Column(name = "user_activity")
    @Enumerated(EnumType.STRING)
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

    @Override
    public String getRole() {
        return "USER";
    }
}