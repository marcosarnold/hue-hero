package models;

public class Settings implements SettingsI {
    boolean stopwatch;

    /**
     * @param stopwatch the boolean status for the stopwatch
     */
    public Settings(boolean stopwatch) {
        this.stopwatch = stopwatch;
    }

    /**
     * Flips the setting of the stopwatch based off what was set beforehand
     */
    public boolean getStopwatchIsEnabled() {
        return stopwatch;
    }
}