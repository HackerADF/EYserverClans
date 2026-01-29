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

public class ClanScreen extends Screen {
    private final Screen parent;

    public ClanScreen(Screen parent) {
        super(Text.literal("EYserver Clans"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TeamManager mgr = TeamManager.getInstance();
        String uuid = MinecraftClient.getInstance().getSession().getUuidOrNull().toString();
        Team myTeam = mgr.getTeamByMember(uuid);

        int centerX = this.width / 2;
        int y = this.height / 4;

        if (myTeam == null) {
            // Not in a team - show create option
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Create Clan"),
                    btn -> this.client.setScreen(new CreateClanScreen(this))
            ).dimensions(centerX - 100, y, 200, 20).build());

            y += 30;
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Browse Clans"),
                    btn -> {} // Could open a list screen
            ).dimensions(centerX - 100, y, 200, 20).build());
        } else {
            // In a team - show management
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Manage Clan"),
                    btn -> this.client.setScreen(new ManageClanScreen(this, myTeam))
            ).dimensions(centerX - 100, y, 200, 20).build());
            y += 25;

            if (myTeam.isOwner(uuid)) {
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Disband Clan").styled(s -> s.withColor(Formatting.RED)),
                        btn -> {
                            mgr.disbandTeam(myTeam.getId(), uuid);
                            this.client.setScreen(new ClanScreen(parent));
                        }
                ).dimensions(centerX - 100, y, 200, 20).build());
            } else {
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Leave Clan").styled(s -> s.withColor(Formatting.RED)),
                        btn -> {
                            mgr.leaveClan(myTeam.getId(), uuid);
                            this.client.setScreen(new ClanScreen(parent));
                        }
                ).dimensions(centerX - 100, y, 200, 20).build());
            }
            y += 25;
        }

        y += 10;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Settings"),
                btn -> this.client.setScreen(new ConfigScreen(this))
        ).dimensions(centerX - 100, y, 200, 20).build());

        y += 25;
        if (mgr.getConfig().isAdmin(uuid)) {
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Admin Panel").styled(s -> s.withColor(Formatting.GOLD)),
                    btn -> this.client.setScreen(new AdminPanelScreen(this))
            ).dimensions(centerX - 100, y, 200, 20).build());
            y += 25;
        }

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                btn -> this.close()
        ).dimensions(centerX - 100, this.height - 30, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        // Title
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("EYserver Clans").formatted(Formatting.GOLD, Formatting.BOLD),
                this.width / 2, 15, 0xFFFFFF);

        // Show current team info
        TeamManager mgr = TeamManager.getInstance();
        String uuid = MinecraftClient.getInstance().getSession().getUuidOrNull().toString();
        Team myTeam = mgr.getTeamByMember(uuid);

        if (myTeam != null) {
            int infoY = 35;
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("[" + myTeam.getTag() + "] " + myTeam.getName())
                            .formatted(Formatting.YELLOW),
                    this.width / 2, infoY, 0xFFFFFF);
            infoY += 12;

            TeamRank rank = myTeam.getMemberRank(uuid);
            String rankName = rank != null ? rank.getName() : "Leader";
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Your Rank: " + rankName).formatted(Formatting.GRAY),
                    this.width / 2, infoY, 0xFFFFFF);
            infoY += 12;

            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Members: " + (myTeam.getMembers().size() + 1))
                            .formatted(Formatting.GRAY),
                    this.width / 2, infoY, 0xFFFFFF);
        } else {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("You are not in a clan.").formatted(Formatting.GRAY),
                    this.width / 2, 40, 0xFFFFFF);
        }
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
