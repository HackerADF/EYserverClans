package dev.adf.eyclans.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.*;
import dev.adf.eyclans.client.gui.*;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.EnumSet;
import java.util.List;

public class ClanCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register(ClanCommand::registerCommands);
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher,
                                         CommandRegistryAccess registryAccess) {
        dispatcher.register(ClientCommandManager.literal("clan")
                // /clan create <name> <tag> [color]
                .then(ClientCommandManager.literal("create")
                        .then(ClientCommandManager.argument("name", StringArgumentType.string())
                                .then(ClientCommandManager.argument("tag", StringArgumentType.word())
                                        .executes(ctx -> createTeam(ctx, "#FFFFFF"))
                                        .then(ClientCommandManager.argument("color", StringArgumentType.word())
                                                .executes(ctx -> createTeam(ctx,
                                                        StringArgumentType.getString(ctx, "color")))))))

                // /clan disband
                .then(ClientCommandManager.literal("disband")
                        .executes(ClanCommand::disbandTeam))

                // /clan invite <player>
                .then(ClientCommandManager.literal("invite")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::inviteMember)))

                // /clan kick <player>
                .then(ClientCommandManager.literal("kick")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::kickMember)))

                // /clan leave
                .then(ClientCommandManager.literal("leave")
                        .executes(ClanCommand::leaveTeam))

                // /clan promote <player>
                .then(ClientCommandManager.literal("promote")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::promoteMember)))

                // /clan demote <player>
                .then(ClientCommandManager.literal("demote")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::demoteMember)))

                // /clan kos <player>
                .then(ClientCommandManager.literal("kos")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::markKos)))

                // /clan ally <player>
                .then(ClientCommandManager.literal("ally")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::markAlly)))

                // /clan enemy <player>
                .then(ClientCommandManager.literal("enemy")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::markEnemy)))

                // /clan unmark <player>
                .then(ClientCommandManager.literal("unmark")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .executes(ClanCommand::unmarkRelation)))

                // /clan info [team]
                .then(ClientCommandManager.literal("info")
                        .executes(ctx -> showInfo(ctx, null))
                        .then(ClientCommandManager.argument("team", StringArgumentType.greedyString())
                                .executes(ctx -> showInfo(ctx,
                                        StringArgumentType.getString(ctx, "team")))))

                // /clan list
                .then(ClientCommandManager.literal("list")
                        .executes(ClanCommand::listTeams))

                // /clan rank create <id> <name> <level>
                .then(ClientCommandManager.literal("rank")
                        .then(ClientCommandManager.literal("create")
                                .then(ClientCommandManager.argument("rankId", StringArgumentType.word())
                                        .then(ClientCommandManager.argument("rankName", StringArgumentType.string())
                                                .then(ClientCommandManager.argument("level", IntegerArgumentType.integer(1, 99))
                                                        .executes(ClanCommand::createRank)))))
                        .then(ClientCommandManager.literal("delete")
                                .then(ClientCommandManager.argument("rankId", StringArgumentType.word())
                                        .executes(ClanCommand::deleteRank)))
                        .then(ClientCommandManager.literal("permission")
                                .then(ClientCommandManager.argument("rankId", StringArgumentType.word())
                                        .then(ClientCommandManager.argument("permission", StringArgumentType.word())
                                                .then(ClientCommandManager.literal("grant")
                                                        .executes(ctx -> toggleRankPerm(ctx, true)))
                                                .then(ClientCommandManager.literal("revoke")
                                                        .executes(ctx -> toggleRankPerm(ctx, false)))))))

                // /clan gui
                .then(ClientCommandManager.literal("gui")
                        .executes(ClanCommand::openGui))

                // /clan config
                .then(ClientCommandManager.literal("config")
                        .executes(ClanCommand::openConfig))

                // /clan admin
                .then(ClientCommandManager.literal("admin")
                        .executes(ClanCommand::openAdmin))

                // /clan reload
                .then(ClientCommandManager.literal("reload")
                        .executes(ClanCommand::reloadData))

                // Default: show help
                .executes(ClanCommand::showHelp)
        );

        // Alias: /team -> /clan
        dispatcher.register(ClientCommandManager.literal("team")
                .redirect(dispatcher.getRoot().getChild("clan")));
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private static String getPlayerUuid() {
        return MinecraftClient.getInstance().getSession().getUuidOrNull().toString();
    }

    private static String getPlayerName() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    private static String resolvePlayerUuid(String name) {
        // Try to find the player in the current server's player list
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerList().stream()
                    .filter(p -> p.getProfile().getName().equalsIgnoreCase(name))
                    .findFirst().orElse(null);
            if (entry != null) {
                return entry.getProfile().getId().toString();
            }
        }
        // Fallback: use name as identifier (not ideal but functional)
        return name;
    }

    private static void msg(CommandContext<FabricClientCommandSource> ctx, Text text) {
        ctx.getSource().sendFeedback(text);
    }

    private static void success(CommandContext<FabricClientCommandSource> ctx, String message) {
        msg(ctx, Text.literal("[EYClans] ").formatted(Formatting.GOLD)
                .append(Text.literal(message).formatted(Formatting.GREEN)));
    }

    private static void error(CommandContext<FabricClientCommandSource> ctx, String message) {
        msg(ctx, Text.literal("[EYClans] ").formatted(Formatting.GOLD)
                .append(Text.literal(message).formatted(Formatting.RED)));
    }

    // ── Command handlers ────────────────────────────────────────────────

    private static int createTeam(CommandContext<FabricClientCommandSource> ctx, String color) {
        String name = StringArgumentType.getString(ctx, "name");
        String tag = StringArgumentType.getString(ctx, "tag");

        TeamManager mgr = TeamManager.getInstance();
        if (mgr.getTeamByOwner(getPlayerUuid()) != null) {
            error(ctx, "You already own a team! Disband it first.");
            return 0;
        }
        if (mgr.getTeamByMember(getPlayerUuid()) != null) {
            error(ctx, "You are already in a team! Leave it first.");
            return 0;
        }

        Team team = mgr.createTeam(name, tag, color, getPlayerUuid(), getPlayerName());
        if (team == null) {
            error(ctx, "Failed to create team. Tag may be taken or too long (max "
                    + mgr.getConfig().getMaxTagLength() + " chars).");
            return 0;
        }

        success(ctx, "Team '" + name + "' [" + team.getTag() + "] created!");
        return 1;
    }

    private static int disbandTeam(CommandContext<FabricClientCommandSource> ctx) {
        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByOwner(getPlayerUuid());
        if (team == null) {
            error(ctx, "You don't own a team.");
            return 0;
        }

        mgr.disbandTeam(team.getId(), getPlayerUuid());
        success(ctx, "Team '" + team.getName() + "' has been disbanded.");
        return 1;
    }

    private static int inviteMember(CommandContext<FabricClientCommandSource> ctx) {
        String playerName = StringArgumentType.getString(ctx, "player");
        String playerUuid = resolvePlayerUuid(playerName);

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.addMember(team.getId(), playerUuid, playerName, getPlayerUuid())) {
            success(ctx, playerName + " has been added to the team.");
        } else {
            error(ctx, "Failed to add " + playerName + ". Check permissions or if they're already in a team.");
        }
        return 1;
    }

    private static int kickMember(CommandContext<FabricClientCommandSource> ctx) {
        String playerName = StringArgumentType.getString(ctx, "player");

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        // Find member by name
        TeamMember target = team.getMembers().stream()
                .filter(m -> m.getName().equalsIgnoreCase(playerName))
                .findFirst().orElse(null);
        if (target == null) {
            error(ctx, playerName + " is not in your team.");
            return 0;
        }

        if (mgr.removeMember(team.getId(), target.getUuid(), getPlayerUuid())) {
            success(ctx, playerName + " has been kicked from the team.");
        } else {
            error(ctx, "Failed to kick " + playerName + ". Check your permissions.");
        }
        return 1;
    }

    private static int leaveTeam(CommandContext<FabricClientCommandSource> ctx) {
        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }
        if (team.isOwner(getPlayerUuid())) {
            error(ctx, "You are the owner. Use /clan disband instead.");
            return 0;
        }

        if (mgr.leaveClan(team.getId(), getPlayerUuid())) {
            success(ctx, "You have left '" + team.getName() + "'.");
        } else {
            error(ctx, "Failed to leave the team.");
        }
        return 1;
    }

    private static int promoteMember(CommandContext<FabricClientCommandSource> ctx) {
        String playerName = StringArgumentType.getString(ctx, "player");

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        TeamMember target = team.getMembers().stream()
                .filter(m -> m.getName().equalsIgnoreCase(playerName))
                .findFirst().orElse(null);
        if (target == null) {
            error(ctx, playerName + " is not in your team.");
            return 0;
        }

        if (mgr.promoteMember(team.getId(), target.getUuid(), getPlayerUuid())) {
            TeamRank newRank = team.getMemberRank(target.getUuid());
            success(ctx, playerName + " promoted to " + (newRank != null ? newRank.getName() : "unknown") + ".");
        } else {
            error(ctx, "Failed to promote " + playerName + ". Check your permissions or rank hierarchy.");
        }
        return 1;
    }

    private static int demoteMember(CommandContext<FabricClientCommandSource> ctx) {
        String playerName = StringArgumentType.getString(ctx, "player");

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        TeamMember target = team.getMembers().stream()
                .filter(m -> m.getName().equalsIgnoreCase(playerName))
                .findFirst().orElse(null);
        if (target == null) {
            error(ctx, playerName + " is not in your team.");
            return 0;
        }

        if (mgr.demoteMember(team.getId(), target.getUuid(), getPlayerUuid())) {
            TeamRank newRank = team.getMemberRank(target.getUuid());
            success(ctx, playerName + " demoted to " + (newRank != null ? newRank.getName() : "unknown") + ".");
        } else {
            error(ctx, "Failed to demote " + playerName + ". Check your permissions or rank hierarchy.");
        }
        return 1;
    }

    private static int markKos(CommandContext<FabricClientCommandSource> ctx) {
        return setRelation(ctx, RelationType.KOS);
    }

    private static int markAlly(CommandContext<FabricClientCommandSource> ctx) {
        return setRelation(ctx, RelationType.ALLY);
    }

    private static int markEnemy(CommandContext<FabricClientCommandSource> ctx) {
        return setRelation(ctx, RelationType.ENEMY);
    }

    private static int setRelation(CommandContext<FabricClientCommandSource> ctx, RelationType type) {
        String playerName = StringArgumentType.getString(ctx, "player");
        String playerUuid = resolvePlayerUuid(playerName);

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.setRelation(team.getId(), playerUuid, playerName, type, getPlayerUuid())) {
            Formatting color = switch (type) {
                case ALLY -> Formatting.GREEN;
                case ENEMY -> Formatting.RED;
                case KOS -> Formatting.DARK_RED;
            };
            msg(ctx, Text.literal("[EYClans] ").formatted(Formatting.GOLD)
                    .append(Text.literal(playerName).formatted(Formatting.WHITE))
                    .append(Text.literal(" marked as ").formatted(Formatting.GRAY))
                    .append(Text.literal(type.getDisplayName()).formatted(color)));
        } else {
            error(ctx, "Failed to set relation. Check your permissions.");
        }
        return 1;
    }

    private static int unmarkRelation(CommandContext<FabricClientCommandSource> ctx) {
        String playerName = StringArgumentType.getString(ctx, "player");
        String playerUuid = resolvePlayerUuid(playerName);

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.removeRelation(team.getId(), playerUuid, getPlayerUuid())) {
            success(ctx, "Relation with " + playerName + " removed.");
        } else {
            error(ctx, "No relation found or insufficient permissions.");
        }
        return 1;
    }

    private static int showInfo(CommandContext<FabricClientCommandSource> ctx, String teamQuery) {
        TeamManager mgr = TeamManager.getInstance();
        Team team;

        if (teamQuery != null) {
            team = mgr.getTeamByName(teamQuery);
            if (team == null) team = mgr.getTeamByTag(teamQuery);
        } else {
            team = mgr.getTeamByMember(getPlayerUuid());
        }

        if (team == null) {
            error(ctx, teamQuery != null ? "Team not found." : "You are not in a team.");
            return 0;
        }

        msg(ctx, Text.literal("").append(Text.literal("═══ ").formatted(Formatting.GOLD))
                .append(Text.literal(team.getName()).formatted(Formatting.YELLOW, Formatting.BOLD))
                .append(Text.literal(" [" + team.getTag() + "]").formatted(Formatting.GOLD))
                .append(Text.literal(" ═══").formatted(Formatting.GOLD)));
        msg(ctx, Text.literal("  Owner: ").formatted(Formatting.GRAY)
                .append(Text.literal(team.getOwnerName()).formatted(Formatting.WHITE)));
        msg(ctx, Text.literal("  Members: ").formatted(Formatting.GRAY)
                .append(Text.literal(String.valueOf(team.getMembers().size() + 1)).formatted(Formatting.WHITE)));

        // List members with ranks
        msg(ctx, Text.literal("  ── Members ──").formatted(Formatting.GOLD));
        msg(ctx, Text.literal("    ").append(Text.literal("★ " + team.getOwnerName())
                .formatted(Formatting.YELLOW))
                .append(Text.literal(" (Leader)").formatted(Formatting.GRAY)));

        for (TeamMember member : team.getMembers()) {
            TeamRank rank = team.getRank(member.getRankId());
            String rankName = rank != null ? rank.getName() : "Unknown";
            msg(ctx, Text.literal("    ").append(Text.literal("• " + member.getName())
                    .formatted(Formatting.WHITE))
                    .append(Text.literal(" (" + rankName + ")").formatted(Formatting.GRAY)));
        }

        // Show relations
        if (!team.getRelations().isEmpty()) {
            msg(ctx, Text.literal("  ── Relations ──").formatted(Formatting.GOLD));
            for (PlayerRelation rel : team.getRelations().values()) {
                Formatting color = switch (rel.getType()) {
                    case ALLY -> Formatting.GREEN;
                    case ENEMY -> Formatting.RED;
                    case KOS -> Formatting.DARK_RED;
                };
                msg(ctx, Text.literal("    ").append(Text.literal(rel.getPlayerName())
                        .formatted(Formatting.WHITE))
                        .append(Text.literal(" - ").formatted(Formatting.GRAY))
                        .append(Text.literal(rel.getType().getDisplayName()).formatted(color)));
            }
        }

        return 1;
    }

    private static int listTeams(CommandContext<FabricClientCommandSource> ctx) {
        TeamManager mgr = TeamManager.getInstance();
        List<Team> teams = mgr.getAllTeams();

        if (teams.isEmpty()) {
            msg(ctx, Text.literal("[EYClans] ").formatted(Formatting.GOLD)
                    .append(Text.literal("No teams found.").formatted(Formatting.GRAY)));
            return 1;
        }

        msg(ctx, Text.literal("═══ All Teams ═══").formatted(Formatting.GOLD));
        for (Team team : teams) {
            MutableText line = Text.literal("  [" + team.getTag() + "] ").formatted(Formatting.YELLOW)
                    .append(Text.literal(team.getName()).formatted(Formatting.WHITE))
                    .append(Text.literal(" (" + (team.getMembers().size() + 1) + " members)")
                            .formatted(Formatting.GRAY));
            line.styled(style -> style
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                            "/clan info " + team.getName()))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                            Text.literal("Click for info"))));
            msg(ctx, line);
        }
        return 1;
    }

    private static int createRank(CommandContext<FabricClientCommandSource> ctx) {
        String rankId = StringArgumentType.getString(ctx, "rankId");
        String rankName = StringArgumentType.getString(ctx, "rankName");
        int level = IntegerArgumentType.getInteger(ctx, "level");

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.addRank(team.getId(), rankId, rankName, level,
                EnumSet.noneOf(TeamPermission.class), "#FFFFFF", getPlayerUuid())) {
            success(ctx, "Rank '" + rankName + "' (level " + level + ") created.");
        } else {
            error(ctx, "Failed to create rank. Check permissions or if the ID is already taken.");
        }
        return 1;
    }

    private static int deleteRank(CommandContext<FabricClientCommandSource> ctx) {
        String rankId = StringArgumentType.getString(ctx, "rankId");

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.removeRank(team.getId(), rankId, getPlayerUuid())) {
            success(ctx, "Rank '" + rankId + "' deleted.");
        } else {
            error(ctx, "Failed to delete rank. It may be the leader rank or you lack permissions.");
        }
        return 1;
    }

    private static int toggleRankPerm(CommandContext<FabricClientCommandSource> ctx, boolean grant) {
        String rankId = StringArgumentType.getString(ctx, "rankId");
        String permName = StringArgumentType.getString(ctx, "permission");

        TeamPermission perm;
        try {
            perm = TeamPermission.valueOf(permName.toUpperCase());
        } catch (IllegalArgumentException e) {
            error(ctx, "Unknown permission: " + permName + ". Valid: INVITE, KICK, PROMOTE, DEMOTE, MODIFY_TEAM, SET_RELATION, MANAGE_RANKS, DISBAND");
            return 0;
        }

        TeamManager mgr = TeamManager.getInstance();
        Team team = mgr.getTeamByMember(getPlayerUuid());
        if (team == null) {
            error(ctx, "You are not in a team.");
            return 0;
        }

        if (mgr.updateRankPermission(team.getId(), rankId, perm, grant, getPlayerUuid())) {
            success(ctx, "Permission " + perm.name() + " " + (grant ? "granted to" : "revoked from")
                    + " rank '" + rankId + "'.");
        } else {
            error(ctx, "Failed to update permission. Check your rank and permissions.");
        }
        return 1;
    }

    private static int openGui(CommandContext<FabricClientCommandSource> ctx) {
        MinecraftClient.getInstance().send(() ->
                MinecraftClient.getInstance().setScreen(new ClanScreen(null)));
        return 1;
    }

    private static int openConfig(CommandContext<FabricClientCommandSource> ctx) {
        MinecraftClient.getInstance().send(() ->
                MinecraftClient.getInstance().setScreen(new ConfigScreen(null)));
        return 1;
    }

    private static int openAdmin(CommandContext<FabricClientCommandSource> ctx) {
        TeamManager mgr = TeamManager.getInstance();
        if (!mgr.getConfig().isAdmin(getPlayerUuid())) {
            error(ctx, "You are not the mod administrator.");
            return 0;
        }
        MinecraftClient.getInstance().send(() ->
                MinecraftClient.getInstance().setScreen(new AdminPanelScreen(null)));
        return 1;
    }

    private static int reloadData(CommandContext<FabricClientCommandSource> ctx) {
        TeamManager.getInstance().reload();
        success(ctx, "Data reloaded from disk.");
        return 1;
    }

    private static int showHelp(CommandContext<FabricClientCommandSource> ctx) {
        msg(ctx, Text.literal("═══ EYserver Clans ═══").formatted(Formatting.GOLD));
        String[][] commands = {
                {"/clan create <name> <tag> [color]", "Create a new clan"},
                {"/clan disband", "Disband your clan"},
                {"/clan invite <player>", "Add a player to your clan"},
                {"/clan kick <player>", "Remove a player from your clan"},
                {"/clan leave", "Leave your current clan"},
                {"/clan promote <player>", "Promote a member"},
                {"/clan demote <player>", "Demote a member"},
                {"/clan kos <player>", "Mark player as Kill on Sight"},
                {"/clan ally <player>", "Mark player as ally"},
                {"/clan enemy <player>", "Mark player as enemy"},
                {"/clan unmark <player>", "Remove relation marker"},
                {"/clan info [team]", "Show team info"},
                {"/clan list", "List all teams"},
                {"/clan rank create/delete/permission", "Manage ranks"},
                {"/clan gui", "Open clan GUI"},
                {"/clan config", "Open settings"},
                {"/clan admin", "Admin panel"},
                {"/clan reload", "Reload data from disk"},
        };

        for (String[] cmd : commands) {
            msg(ctx, Text.literal("  " + cmd[0]).formatted(Formatting.YELLOW)
                    .append(Text.literal(" - " + cmd[1]).formatted(Formatting.GRAY)));
        }
        return 1;
    }
}
