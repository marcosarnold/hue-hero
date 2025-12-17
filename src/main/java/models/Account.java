package models;

import java.util.HashMap;

public class Account implements AccountI, Comparable<Account> {
    private String username;
    private int score;

    /**
     * @param username sets the username for the account
     */
    public Account(String username){
        this.username = username;
    }

    /**
     * set the score passed in
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * @return the score set
     */
    public int getScore() {
        return score;
    }

    /**
     * @return the username of the account
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param other the other account instance
     * @return the value 0 if x == y; a value less than 0 if x &lt; y; and a value greater than 0 if x &gt; y
     */
    @Override
    public int compareTo(Account other) {
        return Integer.compare(other.score, this.score);
    }
}