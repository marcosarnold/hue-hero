package models;

import java.util.HashMap;

public class Account implements AccountI, Comparable<Account> {
    String username;
    Settings settings;
    HashMap<Integer, UserTemplateProgress> templates = new HashMap<Integer, UserTemplateProgress>();
    int score;

    /**
     * @param username sets the username for the account
     */
    public Account(String username){
        this.username = username;
    }

    /**
     * @param templateID the ID number of the template
     * @param template the template instance
     */
    public void addTemplate(int templateID, TemplateI template) {
        UserTemplateProgress newProgress = new UserTemplateProgress((Template) template);
        templates.put(templateID, newProgress);
    }

    /**
     * @param settings the settings instance
     */
    public void setSettings(SettingsI settings) {
        this.settings = (Settings) settings;
    }

    /**
     * @param templateID the ID number of the template
     * @param progress the instance containing the template's progress
     */
    public void updateTemplateProgress(int templateID, UserTemplateProgressI progress) {
        templates.put(templateID, (UserTemplateProgress) progress);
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
     * @return the value 0 if x == y; a value less than 0 if x < y; and a value greater than 0 if x > y
     */
    @Override
    public int compareTo(Account other) {
        return Integer.compare(this.score, other.score);
    }
}