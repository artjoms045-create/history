package dev.history.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public enum Settings {
    WATERMARK("Ватермарка", true),
    NAME("Ник", true),
    FPS("FPS", true),
    PING("Пинг", true),
    COORDS("Координаты", false),
    SPRINT("Авто спринт", false),
    NIGHT_VISION("Ночное зрение", false),
    TARGET_ESP("Target ESP", false),
    TARGET_HUD("Target HUD", true),
    ARMOR_HUD("Armor HUD", true),
    ITEM_SCROLLER("Item Scroller", true);

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("history.properties");

    public final String title;
    public boolean enabled;

    Settings(String title, boolean enabled) {
        this.title = title;
        this.enabled = enabled;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        try {
            Aspect.current = Aspect.valueOf(p.getProperty("aspect", "OFF"));
        } catch (IllegalArgumentException e) {
            Aspect.current = Aspect.OFF;
        }
        for (Settings s : values()) {
            s.enabled = Boolean.parseBoolean(p.getProperty(s.name(), String.valueOf(s.enabled)));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Settings s : values()) p.setProperty(s.name(), String.valueOf(s.enabled));
        p.setProperty("aspect", Aspect.current.name());
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "history");
        } catch (IOException e) {
            System.err.println("history: не удалось сохранить настройки: " + e.getMessage());
        }
    }
}
