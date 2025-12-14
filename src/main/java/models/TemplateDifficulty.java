package models;

/** enum to hold the difficulty levels for a drawable template
*/
public enum TemplateDifficulty {
    EASY(1),
    MEDIUM(2),
    HARD(3);

    private final int dbValue;

    TemplateDifficulty(int dbValue) {
        this.dbValue = dbValue;
    }

    public int getDBValue() {
        return dbValue;
    }
}