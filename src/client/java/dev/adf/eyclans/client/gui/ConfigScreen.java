package dev.adf.eyclans.client.gui;

import dev.adf.eyclans.client.config.ClansConfig;
import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.DisplayScope;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private ClansConfig config;
    private TextFieldWidget serversField;
    private TextFieldWidget tagFormatField;
    private TextFieldWidget adminUuidField;
    private String statusMessage = "";

    public ConfigScreen(Screen parent) {
        super(Text.literal("EYClans Settings"));
        this.parent = parent;
        this.config = TeamManager.getInstance().getConfig();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = 40;
        int labelX = centerX - 150;
        int fieldX = centerX - 20;

        // Display Scope toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(config.getDisplayScope().getDisplayName()),
                btn -> {
                    DisplayScope[] scopes = DisplayScope.values();
                    int next = (config.getDisplayScope().ordinal() + 1) % scopes.length;
                    config.setDisplayScope(scopes[next]);
                    btn.setMessage(Text.literal(scopes[next].getDisplayName()));
                }
        ).dimensions(fieldX, y, 170, 20).build());
        y += 28;

        // Specific servers field (shown for SPECIFIC_SERVERS mode)
        this.serversField = new TextFieldWidget(this.textRenderer, fieldX, y, 170, 20,
                Text.literal("Servers"));
        this.serversField.setMaxLength(256);
        this.serversField.setText(String.join(", ", config.getSpecificServers()));
        this.serversField.setPlaceholder(
                Text.literal("server1.com, server2.com").formatted(Formatting.DARK_GRAY));
        this.addDrawableChild(this.serversField);
        y += 28;

        // Show clan tags toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(config.isShowClanTags() ? "ON" : "OFF")
                        .formatted(config.isShowClanTags() ? Formatting.GREEN : Formatting.RED),
                btn -> {
                    config.setShowClanTags(!config.isShowClanTags());
                    btn.setMessage(Text.literal(config.isShowClanTags() ? "ON" : "OFF")
                            .formatted(config.isShowClanTags() ? Formatting.GREEN : Formatting.RED));
                }
        ).dimensions(fieldX, y, 50, 20).build());
        y += 28;

        // Show KOS indicator toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(config.isShowKosIndicator() ? "ON" : "OFF")
                        .formatted(config.isShowKosIndicator() ? Formatting.GREEN : Formatting.RED),
                btn -> {
                    config.setShowKosIndicator(!config.isShowKosIndicator());
                    btn.setMessage(Text.literal(config.isShowKosIndicator() ? "ON" : "OFF")
                            .formatted(config.isShowKosIndicator() ? Formatting.GREEN : Formatting.RED));
                }
        ).dimensions(fieldX, y, 50, 20).build());
        y += 28;

        // Show relation indicator toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(config.isShowRelationIndicator() ? "ON" : "OFF")
                        .formatted(config.isShowRelationIndicator() ? Formatting.GREEN : Formatting.RED),
                btn -> {
                    config.setShowRelationIndicator(!config.isShowRelationIndicator());
                    btn.setMessage(Text.literal(config.isShowRelationIndicator() ? "ON" : "OFF")
                            .formatted(config.isShowRelationIndicator() ? Formatting.GREEN : Formatting.RED));
                }
        ).dimensions(fieldX, y, 50, 20).build());
        y += 28;

        // Tag format field
        this.tagFormatField = new TextFieldWidget(this.textRenderer, fieldX, y, 100, 20,
                Text.literal("Tag Format"));
        this.tagFormatField.setMaxLength(20);
        this.tagFormatField.setText(config.getTagFormat());
        this.addDrawableChild(this.tagFormatField);
        y += 28;

        // Tag bold toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(config.isTagBold() ? "Bold" : "Normal")
                        .formatted(config.isTagBold() ? Formatting.BOLD : Formatting.RESET),
                btn -> {
                    config.setTagBold(!config.isTagBold());
                    btn.setMessage(Text.literal(config.isTagBold() ? "Bold" : "Normal")
                            .formatted(config.isTagBold() ? Formatting.BOLD : Formatting.RESET));
                }
        ).dimensions(fieldX, y, 80, 20).build());
        y += 28;

        // Admin UUID field
        this.adminUuidField = new TextFieldWidget(this.textRenderer, fieldX, y, 170, 20,
                Text.literal("Admin UUID"));
        this.adminUuidField.setMaxLength(36);
        this.adminUuidField.setText(config.getAdminUuid());
        this.adminUuidField.setPlaceholder(
                Text.literal("UUID of admin player").formatted(Formatting.DARK_GRAY));
        this.addDrawableChild(this.adminUuidField);

        // Set self as admin button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Me").formatted(Formatting.AQUA),
                btn -> {
                    String uuid = MinecraftClient.getInstance().getSession().getUuidOrNull().toString();
                    this.adminUuidField.setText(uuid);
                }
        ).dimensions(fieldX + 175, y, 30, 20).build());
        y += 35;

        // Save / Cancel
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save").formatted(Formatting.GREEN),
                btn -> saveConfig()
        ).dimensions(centerX - 105, y, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Cancel"),
                btn -> this.close()
        ).dimensions(centerX + 5, y, 100, 20).build());
    }

    private void saveConfig() {
        // Parse specific servers
        String serversText = this.serversField.getText().trim();
        config.getSpecificServers().clear();
        if (!serversText.isEmpty()) {
            for (String server : serversText.split(",")) {
                String trimmed = server.trim();
                if (!trimmed.isEmpty()) {
                    config.getSpecificServers().add(trimmed);
                }
            }
        }

        // Tag format
        String format = this.tagFormatField.getText().trim();
        if (format.contains("%s")) {
            config.setTagFormat(format);
        }

        // Admin UUID
        config.setAdminUuid(this.adminUuidField.getText().trim());

        TeamManager.getInstance().saveConfig();
        statusMessage = "Settings saved!";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int labelX = centerX - 150;

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("EYClans Settings").formatted(Formatting.GOLD, Formatting.BOLD),
                centerX, 12, 0xFFFFFF);

        int y = 40;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Display Scope:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Specific Servers:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Show Clan Tags:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Show K.O.S.:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Show Relations:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Tag Format:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Tag Style:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);
        y += 28;
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Admin UUID:").formatted(Formatting.GRAY), labelX, y + 6, 0xFFFFFF);

        if (!statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(statusMessage).formatted(Formatting.GREEN),
                    centerX, this.height - 20, 0xFFFFFF);
        }
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
