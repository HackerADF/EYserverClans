package dev.adf.eyclans.client;

import dev.adf.eyclans.client.command.ClanCommand;
import dev.adf.eyclans.client.core.TeamManager;
import dev.adf.eyclans.client.gui.ClanScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EyclansClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("EYClans");
    private static KeyBinding openClanMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("EYserver Clans initializing...");

        // Initialize team manager (loads data from disk)
        TeamManager.getInstance();

        // Register client commands
        ClanCommand.register();

        // Register keybinding
        openClanMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.eyclans.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.create(Identifier.of("eyclans", "keybinds"))
        ));

        // Key press handler
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openClanMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClanScreen(null));
                }
            }
        });

        LOGGER.info("EYserver Clans loaded successfully.");
    }
}
