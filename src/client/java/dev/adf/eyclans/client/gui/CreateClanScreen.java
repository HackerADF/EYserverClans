package dev.adf.eyclans.client.gui;

import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.data.Team;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class CreateClanScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;
    private TextFieldWidget tagField;
    private TextFieldWidget colorField;
    private String errorMessage = "";
    private int selectedColorIndex = 0;

    private static final String[] PRESET_COLORS = {
            "#FF5555", "#FFAA00", "#FFFF55", "#55FF55",
            "#55FFFF", "#5555FF", "#FF55FF", "#FFFFFF",
            "#FFD700", "#00BFFF", "#FF4500", "#32CD32"
    };

    private static final String[] COLOR_NAMES = {
            "Red", "Orange", "Yellow", "Green",
            "Cyan", "Blue", "Pink", "White",
            "Gold", "Sky Blue", "Crimson", "Lime"
    };

    public CreateClanScreen(Screen parent) {
        super(Text.literal("Create Clan"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 4;

        // Clan name field
        this.nameField = new TextFieldWidget(this.textRenderer, centerX - 100, y, 200, 20,
                Text.literal("Clan Name"));
        this.nameField.setMaxLength(32);
        this.nameField.setPlaceholder(Text.literal("Clan Name").formatted(Formatting.DARK_GRAY));
        this.addDrawableChild(this.nameField);
        y += 30;

        // Tag field
        this.tagField = new TextFieldWidget(this.textRenderer, centerX - 100, y, 100, 20,
                Text.literal("Tag"));
        this.tagField.setMaxLength(TeamManager.getInstance().getConfig().getMaxTagLength());
        this.tagField.setPlaceholder(Text.literal("TAG").formatted(Formatting.DARK_GRAY));
        this.addDrawableChild(this.tagField);
        y += 30;

        // Color hex field
        this.colorField = new TextFieldWidget(this.textRenderer, centerX - 100, y, 100, 20,
                Text.literal("Color"));
        this.colorField.setMaxLength(7);
        this.colorField.setText(PRESET_COLORS[0]);
        this.colorField.setPlaceholder(Text.literal("#FFFFFF").formatted(Formatting.DARK_GRAY));
        this.addDrawableChild(this.colorField);

        // Color preset buttons
        int colorY = y + 25;
        int colorsPerRow = 6;
        for (int i = 0; i < PRESET_COLORS.length; i++) {
            final int idx = i;
            int bx = centerX - 100 + (i % colorsPerRow) * 34;
            int by = colorY + (i / colorsPerRow) * 22;
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("\u2588").styled(s -> s.withColor(parseHexColor(PRESET_COLORS[idx]))),
                    btn -> {
                        this.colorField.setText(PRESET_COLORS[idx]);
                        this.selectedColorIndex = idx;
                    }
            ).dimensions(bx, by, 30, 18).build());
        }

        y = colorY + 50;

        // Create button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Create Clan").formatted(Formatting.GREEN),
                btn -> createClan()
        ).dimensions(centerX - 100, y, 200, 20).build());
        y += 25;

        // Cancel button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Cancel"),
                btn -> this.close()
        ).dimensions(centerX - 100, y, 200, 20).build());

        this.setInitialFocus(this.nameField);
    }

    private void createClan() {
        String name = this.nameField.getText().trim();
        String tag = this.tagField.getText().trim();
        String color = this.colorField.getText().trim();

        if (name.isEmpty()) {
            this.errorMessage = "Clan name cannot be empty.";
            return;
        }
        if (tag.isEmpty()) {
            this.errorMessage = "Tag cannot be empty.";
            return;
        }
        if (!color.matches("^#[0-9A-Fa-f]{6}$")) {
            this.errorMessage = "Invalid color format. Use #RRGGBB.";
            return;
        }

        TeamManager mgr = TeamManager.getInstance();
        MinecraftClient client = MinecraftClient.getInstance();
        String uuid = client.getSession().getUuidOrNull().toString();
        String playerName = client.getSession().getUsername();

        Team team = mgr.createTeam(name, tag, color, uuid, playerName);
        if (team == null) {
            this.errorMessage = "Failed to create clan. Tag may be taken or you already own one.";
            return;
        }

        this.client.setScreen(new ClanScreen(parent));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Create a Clan").formatted(Formatting.GOLD, Formatting.BOLD),
                centerX, 15, 0xFFFFFF);

        int y = this.height / 4;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Name:").formatted(Formatting.GRAY),
                centerX - 100, y - 12, 0xFFFFFF);
        y += 30;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Tag:").formatted(Formatting.GRAY),
                centerX - 100, y - 12, 0xFFFFFF);
        y += 30;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Color:").formatted(Formatting.GRAY),
                centerX - 100, y - 12, 0xFFFFFF);

        // Preview
        String tag = this.tagField.getText().trim();
        String color = this.colorField.getText().trim();
        if (!tag.isEmpty()) {
            int previewColor = parseHexColor(color);
            String formatted = String.format(
                    TeamManager.getInstance().getConfig().getTagFormat(), tag.toUpperCase());
            context.drawTextWithShadow(this.textRenderer,
                    Text.literal("Preview: ").formatted(Formatting.GRAY)
                            .append(Text.literal(formatted).styled(s -> s.withColor(previewColor))),
                    centerX + 10, this.height / 4 + 34, 0xFFFFFF);
        }

        // Error message
        if (!errorMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(errorMessage).formatted(Formatting.RED),
                    centerX, this.height - 50, 0xFFFFFF);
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
    public void close() {
        this.client.setScreen(parent);
    }
}
