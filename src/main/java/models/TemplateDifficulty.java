package models;

/** enum to hold the difficulty levels for a drawable template
*/
public enum TemplateDifficulty {
    EASY(1),
    MEDIUM(2),
    HARD(3);

    private final int dbValue;

    // This constructor is actually private, but all enum constructors are, so specifying the "private" keyword is
    // redundant.
    TemplateDifficulty(int dbValue) {
        this.dbValue = dbValue;
    }

    /**
     * Get the value of this enum member as it would be stored in the database.
     * @return The value of this enum member as it would be stored in the database.
     */
    public int getDBValue() {
        return dbValue;
    }
}