package models;

public class Settings implements SettingsI {
    private boolean stopwatch;
    private boolean musicIsEnabled;

    /**
     * @param stopwatch the boolean status for the stopwatch
     */
    public Settings(boolean stopwatch, boolean musicIsEnabled) {
        this.stopwatch = stopwatch;
        this.musicIsEnabled = musicIsEnabled;
    }

    /**
     * @return the status of the stopwatch setting
     */
    public boolean getStopwatchIsEnabled() {
        return stopwatch;
    }

    /**
     * Get whether music is enabled or not.
     *
     * @return True if music is enabled.
     */
    @Override
    public boolean getMusicIsEnabled() {
        return this.musicIsEnabled;
    }
}