package models;

public interface AccountI {
    /**
     * @param template of the drawing
     */
    void addTemplate(int templateID, TemplateI template);

    /**
     * @param settings the user wishes to alter
     */
    void setSettings(SettingsI settings);

    /**
     * @param templateID of the template being worked on
     * @param progress the progress done
     */
    void updateTemplateProgress(int templateID, UserTemplateProgressI progress);
}