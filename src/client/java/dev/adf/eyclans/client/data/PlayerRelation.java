package dev.adf.eyclans.client.data;

public class PlayerRelation {
    private String playerUuid;
    private String playerName;
    private RelationType type;
    private String addedByUuid;
    private long timestamp;

    public PlayerRelation() {}

    public PlayerRelation(String playerUuid, String playerName, RelationType type, String addedByUuid) {
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.type = type;
        this.addedByUuid = addedByUuid;
        this.timestamp = System.currentTimeMillis();
    }

    public String getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(String playerUuid) { this.playerUuid = playerUuid; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public RelationType getType() { return type; }
    public void setType(RelationType type) { this.type = type; }

    public String getAddedByUuid() { return addedByUuid; }
    public void setAddedByUuid(String addedByUuid) { this.addedByUuid = addedByUuid; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
