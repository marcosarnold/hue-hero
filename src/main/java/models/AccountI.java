package models;

public interface AccountI {

    /**
     * set the score passed in
     */
    void setScore(int score);

    /**
     * @return the score set
     */
    int getScore();

    /**
     * @return the username of the account
     */
    String getUsername();
}