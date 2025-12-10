package models;

public interface UserTemplateProgressI {
    /**
     * @return 1 for done, 0 for not done
     */
    boolean getStatus();

    /**
     * @param status set the status for the user template
     */
    void setStatus(boolean status);
}
