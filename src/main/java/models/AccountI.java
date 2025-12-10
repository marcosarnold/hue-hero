package models;

public interface AccountI {
    /**
     * @param template of the drawing
     * @return none
     */
    void addTemplate(TemplateI template);

    /**
     * @param settings the user wishes to alter
     * @return none
     */
    void setSettings(SettingsI settings);

    /**
     * @param ID of the template being worked on
     * @param the progress done
     */
    void updateTemplateProgress(int templateID, UserTemplateProgressI progress);
}