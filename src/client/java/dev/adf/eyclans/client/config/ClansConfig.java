package dev.adf.eyclans.client.config;

import dev.adf.eyclans.client.data.DisplayScope;

import java.util.ArrayList;
import java.util.List;

public class ClansConfig {
    private DisplayScope displayScope = DisplayScope.MAIN_SERVER;
    private List<String> specificServers = new ArrayList<>();
    private String adminUuid = "";
    private boolean showClanTags = true;
    private boolean showKosIndicator = true;
    private boolean showRelationIndicator = true;
    private String tagFormat = "[%s]";
    private int maxTagLength = 5;
    private float tagScale = 0.75f;
    private float tagYOffset = 0.3f;
    private boolean tagBold = false;
    private boolean tagShadow = true;

    public static final String MAIN_SERVER_ADDRESS = "play.eyserver.com";

    public ClansConfig() {}

    public boolean shouldDisplayOnServer(String serverAddress) {
        if (serverAddress == null || serverAddress.isEmpty()) return false;

        String lower = serverAddress.toLowerCase().trim();
        final String normalized = lower.endsWith(":25565")
                ? lower.substring(0, lower.length() - 6) : lower;

        return switch (displayScope) {
            case GLOBAL -> true;
            case MAIN_SERVER -> normalized.equals(MAIN_SERVER_ADDRESS);
            case SPECIFIC_SERVERS -> specificServers.stream()
                    .map(s -> s.toLowerCase().trim())
                    .anyMatch(s -> s.equals(normalized));
        };
    }

    public boolean isAdmin(String uuid) {
        return adminUuid != null && !adminUuid.isEmpty() && adminUuid.equals(uuid);
    }

    // Getters and setters
    public DisplayScope getDisplayScope() { return displayScope; }
    public void setDisplayScope(DisplayScope displayScope) { this.displayScope = displayScope; }

    public List<String> getSpecificServers() { return specificServers; }
    public void setSpecificServers(List<String> specificServers) { this.specificServers = specificServers; }

    public String getAdminUuid() { return adminUuid; }
    public void setAdminUuid(String adminUuid) { this.adminUuid = adminUuid; }

    public boolean isShowClanTags() { return showClanTags; }
    public void setShowClanTags(boolean showClanTags) { this.showClanTags = showClanTags; }

    public boolean isShowKosIndicator() { return showKosIndicator; }
    public void setShowKosIndicator(boolean showKosIndicator) { this.showKosIndicator = showKosIndicator; }

    public boolean isShowRelationIndicator() { return showRelationIndicator; }
    public void setShowRelationIndicator(boolean showRelationIndicator) { this.showRelationIndicator = showRelationIndicator; }

    public String getTagFormat() { return tagFormat; }
    public void setTagFormat(String tagFormat) { this.tagFormat = tagFormat; }

    public int getMaxTagLength() { return maxTagLength; }
    public void setMaxTagLength(int maxTagLength) { this.maxTagLength = maxTagLength; }

    public float getTagScale() { return tagScale; }
    public void setTagScale(float tagScale) { this.tagScale = tagScale; }

    public float getTagYOffset() { return tagYOffset; }
    public void setTagYOffset(float tagYOffset) { this.tagYOffset = tagYOffset; }

    public boolean isTagBold() { return tagBold; }
    public void setTagBold(boolean tagBold) { this.tagBold = tagBold; }

    public boolean isTagShadow() { return tagShadow; }
    public void setTagShadow(boolean tagShadow) { this.tagShadow = tagShadow; }
}
