package com.example.gomoku.UsersAuthAndStatistics;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString

@Entity
@Table(name = "statistics")
public class Statistics {
    @Id
    @Column(name = "account_id")
    private String id; // id ktore jest de facto account_id, szczegol techniczny implementacyjny, jest to samo co account_id, dodany zeby hibernate przepiszcil te klase i powiazal z baza

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId
    @JoinColumn(name = "account_id")
    private Account account;

    private int wins;

    private int losses;

    private int draws;

    private int rating;

    public Statistics(Account account) {
        this.account = account;
    }

    public void recordWin(int ratingChange) {
        wins++;

        this.rating = this.rating + ratingChange;
    }

    public void recordLoss(int ratingChange) {
        losses++;

        this.rating = this.rating + ratingChange;
    }

    public void recordDraw(int ratingChange) {
        draws++;

        this.rating = this.rating + ratingChange;
    }

    public Statistics copy(){
        Statistics copy = new Statistics();

        copy.setId(this.id);
        copy.setAccount(this.account);
        copy.setWins(this.wins);
        copy.setLosses(this.losses);
        copy.setDraws(this.draws);
        copy.setRating(this.rating);

        return copy;
    }
}