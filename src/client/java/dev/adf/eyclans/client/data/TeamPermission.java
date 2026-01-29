package dev.adf.eyclans.client.data;

public enum TeamPermission {
    INVITE("Invite Members"),
    KICK("Kick Members"),
    PROMOTE("Promote Members"),
    DEMOTE("Demote Members"),
    MODIFY_TEAM("Modify Team Settings"),
    SET_RELATION("Set Player Relations"),
    MANAGE_RANKS("Manage Ranks"),
    DISBAND("Disband Team");

    private final String displayName;

    TeamPermission(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
