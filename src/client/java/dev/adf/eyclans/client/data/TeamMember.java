package dev.adf.eyclans.client.data;

public class TeamMember {
    private String uuid;
    private String name;
    private String rankId;
    private long joinedAt;

    public TeamMember() {}

    public TeamMember(String uuid, String name, String rankId) {
        this.uuid = uuid;
        this.name = name;
        this.rankId = rankId;
        this.joinedAt = System.currentTimeMillis();
    }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRankId() { return rankId; }
    public void setRankId(String rankId) { this.rankId = rankId; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
