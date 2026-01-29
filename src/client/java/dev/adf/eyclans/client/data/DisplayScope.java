package dev.adf.eyclans.client.data;

public enum DisplayScope {
    MAIN_SERVER("Main Server (play.eyserver.com)"),
    GLOBAL("Global (All Servers)"),
    SPECIFIC_SERVERS("Specific Servers");

    private final String displayName;

    DisplayScope(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
