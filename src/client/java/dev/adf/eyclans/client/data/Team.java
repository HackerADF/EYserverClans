package dev.adf.eyclans.client.data;

import java.util.*;

public class Team {
    private String id;
    private String name;
    private String tag;
    private String colorHex;
    private String ownerUuid;
    private String ownerName;
    private List<TeamMember> members;
    private List<TeamRank> ranks;
    private Map<String, PlayerRelation> relations;
    private long createdAt;

    public Team() {
        this.members = new ArrayList<>();
        this.ranks = new ArrayList<>();
        this.relations = new HashMap<>();
    }

    public Team(String id, String name, String tag, String colorHex, String ownerUuid, String ownerName) {
        this();
        this.id = id;
        this.name = name;
        this.tag = tag;
        this.colorHex = colorHex;
        this.ownerUuid = ownerUuid;
        this.ownerName = ownerName;
        this.createdAt = System.currentTimeMillis();
        initializeDefaultRanks();
    }

    private void initializeDefaultRanks() {
        ranks.add(new TeamRank("leader", "Leader", 100,
                EnumSet.allOf(TeamPermission.class), "#FFD700"));

        ranks.add(new TeamRank("officer", "Officer", 50,
                EnumSet.of(TeamPermission.INVITE, TeamPermission.KICK,
                        TeamPermission.PROMOTE, TeamPermission.DEMOTE,
                        TeamPermission.SET_RELATION),
                "#00BFFF"));

        ranks.add(new TeamRank("member", "Member", 10,
                EnumSet.of(TeamPermission.INVITE), "#FFFFFF"));

        ranks.add(new TeamRank("recruit", "Recruit", 1,
                EnumSet.noneOf(TeamPermission.class), "#AAAAAA"));
    }

    public TeamMember getMember(String uuid) {
        if (uuid.equals(ownerUuid)) {
            return new TeamMember(ownerUuid, ownerName, "leader");
        }
        return members.stream()
                .filter(m -> m.getUuid().equals(uuid))
                .findFirst().orElse(null);
    }

    public TeamRank getRank(String rankId) {
        return ranks.stream()
                .filter(r -> r.getId().equals(rankId))
                .findFirst().orElse(null);
    }

    public TeamRank getMemberRank(String uuid) {
        TeamMember member = getMember(uuid);
        if (member == null) return null;
        return getRank(member.getRankId());
    }

    public boolean isMember(String uuid) {
        return uuid.equals(ownerUuid) || members.stream().anyMatch(m -> m.getUuid().equals(uuid));
    }

    public boolean isOwner(String uuid) {
        return uuid.equals(ownerUuid);
    }

    public boolean hasPermission(String uuid, TeamPermission permission) {
        if (isOwner(uuid)) return true;
        TeamRank rank = getMemberRank(uuid);
        return rank != null && rank.hasPermission(permission);
    }

    public int getMemberLevel(String uuid) {
        if (isOwner(uuid)) return Integer.MAX_VALUE;
        TeamRank rank = getMemberRank(uuid);
        return rank != null ? rank.getLevel() : 0;
    }

    public int parseColor() {
        try {
            return Integer.parseInt(colorHex.replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getOwnerUuid() { return ownerUuid; }
    public void setOwnerUuid(String ownerUuid) { this.ownerUuid = ownerUuid; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public List<TeamMember> getMembers() { return members; }
    public void setMembers(List<TeamMember> members) { this.members = members; }

    public List<TeamRank> getRanks() { return ranks; }
    public void setRanks(List<TeamRank> ranks) { this.ranks = ranks; }

    public Map<String, PlayerRelation> getRelations() { return relations; }
    public void setRelations(Map<String, PlayerRelation> relations) { this.relations = relations; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
