package dev.adf.eyclans.client.gui;

import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.Team;
import dev.adf.eyclans.client.data.TeamMember;
import dev.adf.eyclans.client.data.TeamRank;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class AdminPanelScreen extends Screen {
    private final Screen parent;
    private int scrollOffset = 0;
    private Team selectedTeam = null;
    private int memberScroll = 0;

    public AdminPanelScreen(Screen parent) {
        super(Text.literal("Admin Panel"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TeamManager mgr = TeamManager.getInstance();
        String uuid = MinecraftClient.getInstance().getSession().getUuidOrNull().toString();

        if (!mgr.getConfig().isAdmin(uuid)) {
            this.close();
            return;
        }

        int centerX = this.width / 2;

        if (selectedTeam == null) {
            initTeamList(mgr, centerX, uuid);
        } else {
            initTeamDetail(mgr, centerX, uuid);
        }

        // Back button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(selectedTeam != null ? "Back to List" : "Close"),
                btn -> {
                    if (selectedTeam != null) {
                        selectedTeam = null;
                        this.clearAndInit();
                    } else {
                        this.close();
                    }
                }
        ).dimensions(centerX - 50, this.height - 28, 100, 20).build());
    }

    private void initTeamList(TeamManager mgr, int centerX, String uuid) {
        List<Team> teams = mgr.getAllTeams();
        int listY = 45;
        int visible = Math.min(teams.size(), 10);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, teams.size()); i++) {
            Team team = teams.get(i);
            int y = listY + (i - scrollOffset) * 22;

            // View button
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("View"),
                    btn -> { selectedTeam = team; memberScroll = 0; this.clearAndInit(); }
            ).dimensions(centerX + 60, y, 40, 18).build());

            // Delete button
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Del").formatted(Formatting.RED),
                    btn -> {
                        mgr.adminDeleteTeam(team.getId(), uuid);
                        this.clearAndInit();
                    }
            ).dimensions(centerX + 105, y, 35, 18).build());
        }
    }

    private void initTeamDetail(TeamManager mgr, int centerX, String uuid) {
        int listY = 90;
        List<TeamMember> members = selectedTeam.getMembers();
        int visible = Math.min(members.size(), 8);

        for (int i = memberScroll; i < Math.min(memberScroll + visible, members.size()); i++) {
            TeamMember member = members.get(i);
            int y = listY + (i - memberScroll) * 22;

            // Promote
            this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25B2"),
                    btn -> {
                        mgr.promoteMember(selectedTeam.getId(), member.getUuid(), uuid);
                        this.clearAndInit();
                    }
            ).dimensions(centerX + 60, y, 20, 18).build());

            // Demote
            this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25BC"),
                    btn -> {
                        mgr.demoteMember(selectedTeam.getId(), member.getUuid(), uuid);
                        this.clearAndInit();
                    }
            ).dimensions(centerX + 82, y, 20, 18).build());

            // Remove
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("X").formatted(Formatting.RED),
                    btn -> {
                        mgr.adminForceRemoveMember(selectedTeam.getId(), member.getUuid(), uuid);
                        this.clearAndInit();
                    }
            ).dimensions(centerX + 105, y, 20, 18).build());
        }

        // Disband button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Disband This Team").formatted(Formatting.DARK_RED, Formatting.BOLD),
                btn -> {
                    mgr.adminDeleteTeam(selectedTeam.getId(), uuid);
                    selectedTeam = null;
                    this.clearAndInit();
                }
        ).dimensions(centerX - 75, this.height - 55, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Admin Panel").formatted(Formatting.GOLD, Formatting.BOLD),
                centerX, 10, 0xFFFFFF);

        if (selectedTeam == null) {
            renderTeamList(context, centerX);
        } else {
            renderTeamDetail(context, centerX);
        }
    }

    private void renderTeamList(DrawContext context, int centerX) {
        TeamManager mgr = TeamManager.getInstance();
        List<Team> teams = mgr.getAllTeams();

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("All Teams (" + teams.size() + ")").formatted(Formatting.YELLOW),
                centerX, 30, 0xFFFFFF);

        int listY = 45;
        int visible = Math.min(teams.size(), 10);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, teams.size()); i++) {
            Team team = teams.get(i);
            int y = listY + (i - scrollOffset) * 22;

            context.drawTextWithShadow(this.textRenderer,
                    Text.literal("[" + team.getTag() + "] ").formatted(Formatting.YELLOW)
                            .append(Text.literal(team.getName()).formatted(Formatting.WHITE))
                            .append(Text.literal(" (" + (team.getMembers().size() + 1) + ")")
                                    .formatted(Formatting.GRAY)),
                    centerX - 140, y + 4, 0xFFFFFF);
        }

        if (teams.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("No teams exist.").formatted(Formatting.GRAY),
                    centerX, 80, 0xFFFFFF);
        }
    }

    private void renderTeamDetail(DrawContext context, int centerX) {
        // Team header
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("[" + selectedTeam.getTag() + "] " + selectedTeam.getName())
                        .formatted(Formatting.YELLOW, Formatting.BOLD),
                centerX, 35, 0xFFFFFF);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Owner: " + selectedTeam.getOwnerName()).formatted(Formatting.GRAY),
                centerX - 140, 50, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("ID: " + selectedTeam.getId()).formatted(Formatting.DARK_GRAY),
                centerX - 140, 62, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Members: " + (selectedTeam.getMembers().size() + 1)
                        + " | Relations: " + selectedTeam.getRelations().size())
                        .formatted(Formatting.GRAY),
                centerX - 140, 74, 0xFFFFFF);

        // Members
        int listY = 90;
        List<TeamMember> members = selectedTeam.getMembers();
        int visible = Math.min(members.size(), 8);

        for (int i = memberScroll; i < Math.min(memberScroll + visible, members.size()); i++) {
            TeamMember member = members.get(i);
            TeamRank rank = selectedTeam.getRank(member.getRankId());
            String rankName = rank != null ? rank.getName() : "?";
            int y = listY + (i - memberScroll) * 22;

            context.drawTextWithShadow(this.textRenderer,
                    Text.literal("\u2022 " + member.getName()).formatted(Formatting.WHITE)
                            .append(Text.literal(" (" + rankName + ")").formatted(Formatting.GRAY)),
                    centerX - 140, y + 4, 0xFFFFFF);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        TeamManager mgr = TeamManager.getInstance();
        int maxItems = selectedTeam != null ? selectedTeam.getMembers().size() : mgr.getAllTeams().size();
        int maxVisible = selectedTeam != null ? 8 : 10;

        if (maxItems > maxVisible) {
            if (selectedTeam != null) {
                memberScroll = Math.max(0, Math.min(maxItems - maxVisible,
                        memberScroll - (int) verticalAmount));
            } else {
                scrollOffset = Math.max(0, Math.min(maxItems - maxVisible,
                        scrollOffset - (int) verticalAmount));
            }
            this.clearAndInit();
        }
        return true;
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
