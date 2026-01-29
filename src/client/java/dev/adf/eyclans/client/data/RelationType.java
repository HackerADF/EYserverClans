package dev.adf.eyclans.client.data;

public enum RelationType {
    ALLY("Ally", 0x55FF55),
    ENEMY("Enemy", 0xFF5555),
    KOS("K.O.S.", 0xFF0000);

    private final String displayName;
    private final int color;

    RelationType(String displayName, int color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColor() {
        return color;
    }
}
