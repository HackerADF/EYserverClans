package dev.adf.eyclans.client.data;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class TeamRank {
    private String id;
    private String name;
    private int level;
    private Set<TeamPermission> permissions;
    private String colorHex;

    public TeamRank() {
        this.permissions = new HashSet<>();
    }

    public TeamRank(String id, String name, int level, Set<TeamPermission> permissions, String colorHex) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.permissions = permissions != null ? EnumSet.copyOf(permissions) : EnumSet.noneOf(TeamPermission.class);
        this.colorHex = colorHex;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public Set<TeamPermission> getPermissions() { return permissions; }
    public void setPermissions(Set<TeamPermission> permissions) { this.permissions = permissions; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public boolean hasPermission(TeamPermission permission) {
        return permissions != null && permissions.contains(permission);
    }
}
