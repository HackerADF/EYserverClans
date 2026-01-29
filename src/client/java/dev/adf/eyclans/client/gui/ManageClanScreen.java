package dev.adf.eyclans.client.gui;

import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class ManageClanScreen extends Screen {
    private final Screen parent;
    private final Team team;
    private int scrollOffset = 0;
    private String statusMessage = "";
    private Formatting statusColor = Formatting.GREEN;
    private int tab = 0; // 0=members, 1=relations, 2=ranks

    public ManageClanScreen(Screen parent, Team team) {
        super(Text.literal("Manage Clan"));
        this.parent = parent;
        this.team = team;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        scrollOffset = 0;

        // Tab buttons
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Members").formatted(tab == 0 ? Formatting.YELLOW : Formatting.GRAY),
                btn -> { tab = 0; this.clearAndInit(); }
        ).dimensions(centerX - 150, 30, 95, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Relations").formatted(tab == 1 ? Formatting.YELLOW : Formatting.GRAY),
                btn -> { tab = 1; this.clearAndInit(); }
        ).dimensions(centerX - 48, 30, 95, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Ranks").formatted(tab == 2 ? Formatting.YELLOW : Formatting.GRAY),
                btn -> { tab = 2; this.clearAndInit(); }
        ).dimensions(centerX + 55, 30, 95, 18).build());

        String uuid = MinecraftClient.getInstance().getSession().getUuidOrNull().toString();

        int listY = 55;
        int buttonWidth = 50;

        switch (tab) {
            case 0 -> initMembersTab(centerX, listY, uuid, buttonWidth);
            case 1 -> initRelationsTab(centerX, listY, uuid);
            case 2 -> initRanksTab(centerX, listY, uuid);
        }

        // Back button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                btn -> this.close()
        ).dimensions(centerX - 50, this.height - 28, 100, 20).build());
    }

    private void initMembersTab(int centerX, int listY, String uuid, int buttonWidth) {
        // Owner entry (no action buttons)
        // Members with action buttons
        List<TeamMember> members = team.getMembers();
        int visible = Math.min(members.size(), 8);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, members.size()); i++) {
            TeamMember member = members.get(i);
            int y = listY + (i - scrollOffset) * 22;

            // Action buttons if user has permission
            if (team.hasPermission(uuid, TeamPermission.PROMOTE)) {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25B2"),
                        btn -> {
                            TeamManager.getInstance().promoteMember(team.getId(), member.getUuid(), uuid);
                            this.clearAndInit();
                        }
                ).dimensions(centerX + 60, y, 20, 18).build());
            }
            if (team.hasPermission(uuid, TeamPermission.DEMOTE)) {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25BC"),
                        btn -> {
                            TeamManager.getInstance().demoteMember(team.getId(), member.getUuid(), uuid);
                            this.clearAndInit();
                        }
                ).dimensions(centerX + 82, y, 20, 18).build());
            }
            if (team.hasPermission(uuid, TeamPermission.KICK)) {
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("X").formatted(Formatting.RED),
                        btn -> {
                            TeamManager.getInstance().removeMember(team.getId(), member.getUuid(), uuid);
                            this.clearAndInit();
                        }
                ).dimensions(centerX + 105, y, 20, 18).build());
            }
        }

        // Scroll buttons
        if (members.size() > 8) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25B2 Scroll Up"),
                    btn -> { scrollOffset = Math.max(0, scrollOffset - 1); clearAndInit(); }
            ).dimensions(centerX - 50, this.height - 55, 100, 15).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("\u25BC Scroll Down"),
                    btn -> { scrollOffset = Math.min(members.size() - 8, scrollOffset + 1); clearAndInit(); }
            ).dimensions(centerX - 50, this.height - 38, 100, 15).build());
        }
    }

    private void initRelationsTab(int centerX, int listY, String uuid) {
        var relations = team.getRelations().values().stream().toList();
        int visible = Math.min(relations.size(), 8);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, relations.size()); i++) {
            PlayerRelation rel = relations.get(i);
            int y = listY + (i - scrollOffset) * 22;

            if (team.hasPermission(uuid, TeamPermission.SET_RELATION)) {
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Remove").formatted(Formatting.RED),
                        btn -> {
                            TeamManager.getInstance().removeRelation(team.getId(), rel.getPlayerUuid(), uuid);
                            this.clearAndInit();
                        }
                ).dimensions(centerX + 70, y, 55, 18).build());
            }
        }
    }

    private void initRanksTab(int centerX, int listY, String uuid) {
        List<TeamRank> ranks = team.getRanks();
        for (int i = 0; i < ranks.size(); i++) {
            TeamRank rank = ranks.get(i);
            int y = listY + i * 22;

            if (!rank.getId().equals("leader") && team.hasPermission(uuid, TeamPermission.MANAGE_RANKS)) {
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("X").formatted(Formatting.RED),
                        btn -> {
                            TeamManager.getInstance().removeRank(team.getId(), rank.getId(), uuid);
                            this.clearAndInit();
                        }
                ).dimensions(centerX + 105, y, 20, 18).build());
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        // Title
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("[" + team.getTag() + "] " + team.getName())
                        .formatted(Formatting.GOLD, Formatting.BOLD),
                centerX, 10, 0xFFFFFF);

        int listY = 55;

        switch (tab) {
            case 0 -> renderMembersTab(context, centerX, listY);
            case 1 -> renderRelationsTab(context, centerX, listY);
            case 2 -> renderRanksTab(context, centerX, listY);
        }

        // Status message
        if (!statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(statusMessage).formatted(statusColor),
                    centerX, this.height - 65, 0xFFFFFF);
        }
    }

    private void renderMembersTab(DrawContext context, int centerX, int listY) {
        // Owner line
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("\u2605 " + team.getOwnerName()).formatted(Formatting.YELLOW)
                        .append(Text.literal(" (Leader)").formatted(Formatting.GOLD)),
                centerX - 140, listY - 15, 0xFFFFFF);

        List<TeamMember> members = team.getMembers();
        int visible = Math.min(members.size(), 8);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, members.size()); i++) {
            TeamMember member = members.get(i);
            TeamRank rank = team.getRank(member.getRankId());
            String rankName = rank != null ? rank.getName() : "Unknown";
            int y = listY + (i - scrollOffset) * 22;

            context.drawTextWithShadow(this.textRenderer,
                    Text.literal("\u2022 " + member.getName()).formatted(Formatting.WHITE)
                            .append(Text.literal(" (" + rankName + ")").formatted(Formatting.GRAY)),
                    centerX - 140, y + 4, 0xFFFFFF);
        }

        if (members.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("No members yet. Use /clan invite <player>").formatted(Formatting.GRAY),
                    centerX, listY + 20, 0xFFFFFF);
        }
    }

    private void renderRelationsTab(DrawContext context, int centerX, int listY) {
        var relations = team.getRelations().values().stream().toList();
        int visible = Math.min(relations.size(), 8);

        for (int i = scrollOffset; i < Math.min(scrollOffset + visible, relations.size()); i++) {
            PlayerRelation rel = relations.get(i);
            int y = listY + (i - scrollOffset) * 22;

            Formatting color = switch (rel.getType()) {
                case ALLY -> Formatting.GREEN;
                case ENEMY -> Formatting.RED;
                case KOS -> Formatting.DARK_RED;
            };

            context.drawTextWithShadow(this.textRenderer,
                    Text.literal(rel.getPlayerName()).formatted(Formatting.WHITE)
                            .append(Text.literal(" - ").formatted(Formatting.GRAY))
                            .append(Text.literal(rel.getType().getDisplayName()).formatted(color)),
                    centerX - 140, y + 4, 0xFFFFFF);
        }

        if (relations.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("No relations set. Use /clan kos, /clan ally, or /clan enemy")
                            .formatted(Formatting.GRAY),
                    centerX, listY + 20, 0xFFFFFF);
        }
    }

    private void renderRanksTab(DrawContext context, int centerX, int listY) {
        List<TeamRank> ranks = team.getRanks();
        for (int i = 0; i < ranks.size(); i++) {
            TeamRank rank = ranks.get(i);
            int y = listY + i * 22;
            int rankColor = parseHexColor(rank.getColorHex());

            context.drawTextWithShadow(this.textRenderer,
                    Text.literal(rank.getName()).styled(s -> s.withColor(rankColor))
                            .append(Text.literal(" (Lvl " + rank.getLevel() + ")")
                                    .formatted(Formatting.GRAY))
                            .append(Text.literal(" [" + rank.getPermissions().size() + " perms]")
                                    .formatted(Formatting.DARK_GRAY)),
                    centerX - 140, y + 4, 0xFFFFFF);
        }
    }

    private static int parseHexColor(String hex) {
        try {
            return Integer.parseInt(hex.replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxItems = switch (tab) {
            case 0 -> team.getMembers().size();
            case 1 -> team.getRelations().size();
            default -> 0;
        };
        if (maxItems > 8) {
            scrollOffset = Math.max(0, Math.min(maxItems - 8,
                    scrollOffset - (int) verticalAmount));
            this.clearAndInit();
        }
        return true;
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
