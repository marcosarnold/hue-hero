package models;

public interface SettingsI {
    /**
     * @return the status of the stopwatch setting
     */
    boolean getStopwatchIsEnabled();

    /**
     * Get whether music is enabled or not.
     * @return True if music is enabled.
     */
    boolean getMusicIsEnabled();
}
