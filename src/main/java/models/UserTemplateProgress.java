package models;

public class UserTemplateProgress implements UserTemplateProgressI {
    private Template template;
    private boolean status;

    /**
     * @param template the template to store the progress for
     */
    public UserTemplateProgress(Template template) {
        this.template = template;
    }

    /**
     * @return 1 for done, 0 for not done
     */
    public boolean getStatus() {
        return status;
    }

    /**
     * @param status set the status for the user template
     */
    public void setStatus(boolean status) {
        this.status = status;
    }
}