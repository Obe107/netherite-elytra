package net.obe107.netherite_plated_elytra.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.obe107.netherite_plated_elytra.Constants;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + ".json";
    private static final double DEFAULT_ARMOR = 4.0;

    private static volatile ModConfig instance = new ModConfig();

    public double armor = DEFAULT_ARMOR;
    public boolean enableElytraTrimsCompat = true;
    public boolean enableCuriosTrinketsCompat = true;
    public boolean enableVanillaElytraCuriosTrinkets = false;

    public static ModConfig get() {
        return instance;
    }

    public static synchronized ModConfig load(Path configDir) {
        Path configFile = configDir.resolve(FILE_NAME);
        ModConfig config = new ModConfig();

        if (!Files.exists(configFile)) {
            save(configFile, config);
            instance = config;
            return config;
        }

        boolean needsSave = false;
        try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                Constants.LOG.warn("Config {} is not a JSON object; using defaults.", configFile);
                instance = config;
                return config;
            }
            JsonObject obj = parsed.getAsJsonObject();

            if (obj.has("armor") && obj.get("armor").isJsonPrimitive() && obj.get("armor").getAsJsonPrimitive().isNumber()) {
                double parsedArmor = obj.get("armor").getAsDouble();
                if (!Double.isFinite(parsedArmor) || parsedArmor < 0.0) {
                    Constants.LOG.warn("Invalid armor value {} in {}; clamping to 0.0.", parsedArmor, configFile);
                    config.armor = 0.0;
                    needsSave = true;
                } else {
                    config.armor = parsedArmor;
                }
            } else {
                needsSave = true;
            }

            if (obj.has("enableElytraTrimsCompat") && obj.get("enableElytraTrimsCompat").isJsonPrimitive() && obj.get("enableElytraTrimsCompat").getAsJsonPrimitive().isBoolean()) {
                config.enableElytraTrimsCompat = obj.get("enableElytraTrimsCompat").getAsBoolean();
            } else {
                needsSave = true;
            }

            if (obj.has("enableCuriosTrinketsCompat") && obj.get("enableCuriosTrinketsCompat").isJsonPrimitive() && obj.get("enableCuriosTrinketsCompat").getAsJsonPrimitive().isBoolean()) {
                config.enableCuriosTrinketsCompat = obj.get("enableCuriosTrinketsCompat").getAsBoolean();
            } else {
                needsSave = true;
            }

            if (obj.has("enableVanillaElytraCuriosTrinkets") && obj.get("enableVanillaElytraCuriosTrinkets").isJsonPrimitive() && obj.get("enableVanillaElytraCuriosTrinkets").getAsJsonPrimitive().isBoolean()) {
                config.enableVanillaElytraCuriosTrinkets = obj.get("enableVanillaElytraCuriosTrinkets").getAsBoolean();
            } else {
                needsSave = true;
            }
        } catch (IOException | JsonParseException e) {
            Constants.LOG.error("Failed to read config {}; using defaults.", configFile, e);
            instance = config;
            return config;
        }

        if (needsSave) {
            save(configFile, config);
        }

        instance = config;
        return config;
    }

    private static void save(Path configFile, ModConfig config) {
        try {
            Path parent = configFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(configFile, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            Constants.LOG.error("Failed to write config {}.", configFile, e);
        }
    }
}
