public interface AccountI {
    /**
     * @param template of the drawing
     * @return none
     */
    public static void addTemplate(Template template);

    /**
     * @param settings the user wishes to alter
     * @return none
     */
    public static void setSettings(Settings settings);

    /**
     * @param ID of the template being worked on
     * @param the progress done
     */
    public static void updateTemplateProgress(int templateID, UserTemplateProgress progress);
}