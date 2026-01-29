package dev.adf.eyclans.client.core;

import dev.adf.eyclans.client.config.ClansConfig;
import dev.adf.eyclans.client.data.*;
import dev.adf.eyclans.client.storage.StorageManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class TeamManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("EYClans");
    private static TeamManager instance;

    private final StorageManager storage;
    private final List<Team> teams;
    private ClansConfig config;

    private TeamManager() {
        this.storage = new StorageManager();
        this.teams = new ArrayList<>(storage.loadTeams());
        this.config = storage.loadConfig();
    }

    public static TeamManager getInstance() {
        if (instance == null) {
            instance = new TeamManager();
        }
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    // ── Config ──────────────────────────────────────────────────────────

    public ClansConfig getConfig() {
        return config;
    }

    public void saveConfig() {
        storage.saveConfig(config);
    }

    // ── Server scope ────────────────────────────────────────────────────

    public boolean shouldDisplayTags() {
        if (!config.isShowClanTags()) return false;
        String address = getCurrentServerAddress();
        if (address == null) return false;
        return config.shouldDisplayOnServer(address);
    }

    public String getCurrentServerAddress() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return null;
        ServerInfo serverInfo = client.getCurrentServerEntry();
        if (serverInfo != null) {
            return serverInfo.address;
        }
        return null;
    }

    // ── Team CRUD ───────────────────────────────────────────────────────

    public Team createTeam(String name, String tag, String colorHex, String ownerUuid, String ownerName) {
        if (getTeamByOwner(ownerUuid) != null) {
            return null; // Already owns a team
        }
        if (tag.length() > config.getMaxTagLength()) {
            return null;
        }
        if (getTeamByTag(tag) != null) {
            return null; // Tag taken
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        Team team = new Team(id, name, tag.toUpperCase(), colorHex, ownerUuid, ownerName);
        teams.add(team);
        save();
        LOGGER.info("Team '{}' [{}] created by {}", name, tag, ownerName);
        return team;
    }

    public boolean disbandTeam(String teamId, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.isOwner(requesterUuid) && !config.isAdmin(requesterUuid)) return false;

        teams.remove(team);
        save();
        LOGGER.info("Team '{}' disbanded", team.getName());
        return true;
    }

    // ── Member management ───────────────────────────────────────────────

    public boolean addMember(String teamId, String playerUuid, String playerName, String inviterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(inviterUuid, TeamPermission.INVITE) && !config.isAdmin(inviterUuid)) {
            return false;
        }
        if (team.isMember(playerUuid)) return false;
        if (getTeamByMember(playerUuid) != null) return false; // Already in a team

        TeamMember member = new TeamMember(playerUuid, playerName, "recruit");
        team.getMembers().add(member);
        save();
        return true;
    }

    public boolean removeMember(String teamId, String targetUuid, String kickerUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (team.isOwner(targetUuid)) return false; // Can't kick owner

        // Check permissions: kicker needs KICK permission and higher rank
        if (!config.isAdmin(kickerUuid)) {
            if (!team.hasPermission(kickerUuid, TeamPermission.KICK)) return false;
            if (team.getMemberLevel(kickerUuid) <= team.getMemberLevel(targetUuid)) return false;
        }

        boolean removed = team.getMembers().removeIf(m -> m.getUuid().equals(targetUuid));
        if (removed) save();
        return removed;
    }

    public boolean promoteMember(String teamId, String targetUuid, String promoterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (team.isOwner(targetUuid)) return false;

        if (!config.isAdmin(promoterUuid)) {
            if (!team.hasPermission(promoterUuid, TeamPermission.PROMOTE)) return false;
        }

        TeamMember member = team.getMember(targetUuid);
        if (member == null) return false;

        TeamRank currentRank = team.getRank(member.getRankId());
        if (currentRank == null) return false;

        // Find next rank up
        int promoterLevel = team.getMemberLevel(promoterUuid);
        TeamRank nextRank = team.getRanks().stream()
                .filter(r -> r.getLevel() > currentRank.getLevel())
                .filter(r -> r.getLevel() < promoterLevel) // Can only promote to below their own level
                .min(Comparator.comparingInt(TeamRank::getLevel))
                .orElse(null);

        if (nextRank == null) return false;

        member.setRankId(nextRank.getId());
        save();
        return true;
    }

    public boolean demoteMember(String teamId, String targetUuid, String demoterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (team.isOwner(targetUuid)) return false;

        if (!config.isAdmin(demoterUuid)) {
            if (!team.hasPermission(demoterUuid, TeamPermission.DEMOTE)) return false;
            if (team.getMemberLevel(demoterUuid) <= team.getMemberLevel(targetUuid)) return false;
        }

        TeamMember member = team.getMember(targetUuid);
        if (member == null) return false;

        TeamRank currentRank = team.getRank(member.getRankId());
        if (currentRank == null) return false;

        // Find next rank down
        TeamRank prevRank = team.getRanks().stream()
                .filter(r -> r.getLevel() < currentRank.getLevel())
                .max(Comparator.comparingInt(TeamRank::getLevel))
                .orElse(null);

        if (prevRank == null) return false;

        member.setRankId(prevRank.getId());
        save();
        return true;
    }

    public boolean leaveClan(String teamId, String playerUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (team.isOwner(playerUuid)) return false; // Owner must disband

        boolean removed = team.getMembers().removeIf(m -> m.getUuid().equals(playerUuid));
        if (removed) save();
        return removed;
    }

    // ── Relations ───────────────────────────────────────────────────────

    public boolean setRelation(String teamId, String targetUuid, String targetName,
                               RelationType type, String setterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(setterUuid, TeamPermission.SET_RELATION) && !config.isAdmin(setterUuid)) {
            return false;
        }

        team.getRelations().put(targetUuid, new PlayerRelation(targetUuid, targetName, type, setterUuid));
        save();
        return true;
    }

    public boolean removeRelation(String teamId, String targetUuid, String removerUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(removerUuid, TeamPermission.SET_RELATION) && !config.isAdmin(removerUuid)) {
            return false;
        }

        PlayerRelation removed = team.getRelations().remove(targetUuid);
        if (removed != null) save();
        return removed != null;
    }

    // ── Rank management ─────────────────────────────────────────────────

    public boolean addRank(String teamId, String rankId, String rankName, int level,
                           Set<TeamPermission> permissions, String colorHex, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MANAGE_RANKS) && !config.isAdmin(requesterUuid)) {
            return false;
        }
        if (team.getRank(rankId) != null) return false; // ID taken
        if (level >= team.getMemberLevel(requesterUuid) && !config.isAdmin(requesterUuid)) {
            return false; // Can't create rank at or above own level
        }

        team.getRanks().add(new TeamRank(rankId, rankName, level, permissions, colorHex));
        team.getRanks().sort(Comparator.comparingInt(TeamRank::getLevel));
        save();
        return true;
    }

    public boolean removeRank(String teamId, String rankId, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MANAGE_RANKS) && !config.isAdmin(requesterUuid)) {
            return false;
        }
        // Prevent removing default ranks that have members using them
        if (rankId.equals("leader")) return false;

        // Demote members on this rank to the lowest rank
        TeamRank lowestRank = team.getRanks().stream()
                .filter(r -> !r.getId().equals(rankId))
                .min(Comparator.comparingInt(TeamRank::getLevel))
                .orElse(null);

        if (lowestRank != null) {
            for (TeamMember member : team.getMembers()) {
                if (member.getRankId().equals(rankId)) {
                    member.setRankId(lowestRank.getId());
                }
            }
        }

        boolean removed = team.getRanks().removeIf(r -> r.getId().equals(rankId));
        if (removed) save();
        return removed;
    }

    public boolean updateRankPermission(String teamId, String rankId, TeamPermission permission,
                                        boolean grant, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MANAGE_RANKS) && !config.isAdmin(requesterUuid)) {
            return false;
        }

        TeamRank rank = team.getRank(rankId);
        if (rank == null) return false;

        if (grant) {
            rank.getPermissions().add(permission);
        } else {
            rank.getPermissions().remove(permission);
        }
        save();
        return true;
    }

    // ── Team modification ───────────────────────────────────────────────

    public boolean updateTeamName(String teamId, String newName, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MODIFY_TEAM) && !config.isAdmin(requesterUuid)) {
            return false;
        }
        team.setName(newName);
        save();
        return true;
    }

    public boolean updateTeamTag(String teamId, String newTag, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MODIFY_TEAM) && !config.isAdmin(requesterUuid)) {
            return false;
        }
        if (newTag.length() > config.getMaxTagLength()) return false;
        if (getTeamByTag(newTag) != null) return false;

        team.setTag(newTag.toUpperCase());
        save();
        return true;
    }

    public boolean updateTeamColor(String teamId, String colorHex, String requesterUuid) {
        Team team = getTeamById(teamId);
        if (team == null) return false;
        if (!team.hasPermission(requesterUuid, TeamPermission.MODIFY_TEAM) && !config.isAdmin(requesterUuid)) {
            return false;
        }
        team.setColorHex(colorHex);
        save();
        return true;
    }

    // ── Lookups ─────────────────────────────────────────────────────────

    public Team getTeamById(String id) {
        return teams.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    public Team getTeamByOwner(String ownerUuid) {
        return teams.stream().filter(t -> t.getOwnerUuid().equals(ownerUuid)).findFirst().orElse(null);
    }

    public Team getTeamByMember(String playerUuid) {
        return teams.stream().filter(t -> t.isMember(playerUuid)).findFirst().orElse(null);
    }

    public Team getTeamByTag(String tag) {
        String normalized = tag.toUpperCase();
        return teams.stream().filter(t -> t.getTag().equals(normalized)).findFirst().orElse(null);
    }

    public Team getTeamByName(String name) {
        return teams.stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public List<Team> getAllTeams() {
        return Collections.unmodifiableList(teams);
    }

    public PlayerRelation getRelationForPlayer(String myUuid, String targetUuid) {
        Team myTeam = getTeamByMember(myUuid);
        if (myTeam == null) return null;
        return myTeam.getRelations().get(targetUuid);
    }

    // ── Admin ───────────────────────────────────────────────────────────

    public boolean adminDeleteTeam(String teamId, String adminUuid) {
        if (!config.isAdmin(adminUuid)) return false;
        return teams.removeIf(t -> t.getId().equals(teamId));
    }

    public void adminForceRemoveMember(String teamId, String targetUuid, String adminUuid) {
        if (!config.isAdmin(adminUuid)) return;
        Team team = getTeamById(teamId);
        if (team == null) return;
        team.getMembers().removeIf(m -> m.getUuid().equals(targetUuid));
        save();
    }

    // ── Persistence ─────────────────────────────────────────────────────

    private void save() {
        storage.saveTeams(teams);
    }

    public void reload() {
        teams.clear();
        teams.addAll(storage.loadTeams());
        config = storage.loadConfig();
    }
}
