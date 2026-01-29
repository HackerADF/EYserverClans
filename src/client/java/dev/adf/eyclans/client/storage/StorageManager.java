package dev.adf.eyclans.client.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.adf.eyclans.client.config.ClansConfig;
import dev.adf.eyclans.client.data.Team;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("EYClans");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configDir;
    private final Path teamsFile;
    private final Path configFile;

    public StorageManager() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("eyclans");
        this.teamsFile = configDir.resolve("teams.json");
        this.configFile = configDir.resolve("config.json");
        ensureDirectories();
    }

    private void ensureDirectories() {
        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            LOGGER.error("Failed to create config directory", e);
        }
    }

    public List<Team> loadTeams() {
        if (!Files.exists(teamsFile)) {
            return new ArrayList<>();
        }
        try {
            String json = Files.readString(teamsFile);
            Type listType = new TypeToken<List<Team>>() {}.getType();
            List<Team> teams = GSON.fromJson(json, listType);
            return teams != null ? teams : new ArrayList<>();
        } catch (Exception e) {
            LOGGER.error("Failed to load teams", e);
            return new ArrayList<>();
        }
    }

    public void saveTeams(List<Team> teams) {
        try {
            String json = GSON.toJson(teams);
            Files.writeString(teamsFile, json);
        } catch (IOException e) {
            LOGGER.error("Failed to save teams", e);
        }
    }

    public ClansConfig loadConfig() {
        if (!Files.exists(configFile)) {
            ClansConfig defaultConfig = new ClansConfig();
            saveConfig(defaultConfig);
            return defaultConfig;
        }
        try {
            String json = Files.readString(configFile);
            ClansConfig config = GSON.fromJson(json, ClansConfig.class);
            return config != null ? config : new ClansConfig();
        } catch (Exception e) {
            LOGGER.error("Failed to load config", e);
            return new ClansConfig();
        }
    }

    public void saveConfig(ClansConfig config) {
        try {
            String json = GSON.toJson(config);
            Files.writeString(configFile, json);
        } catch (IOException e) {
            LOGGER.error("Failed to save config", e);
        }
    }
}
