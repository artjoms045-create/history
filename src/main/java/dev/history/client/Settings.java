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
    ITEM_SCROLLER("Item Scroller", true),
    JUMP_CIRCLES("Jump Circles", true),
    NO_PARTICLES("Партиклы", false),
    NO_EXPLOSIONS("Взрывы", false),
    NO_POTIONS("Зелья", false),
    ZOOM("Зум (C)", true),
    EFFECTS("Список зелий", true),
    COUNTER("Счётчик", true),
    CROSSHAIR("Прицел", true),
    HITMARKER("Хит-маркер", true);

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
        for (HudPos h : HudPos.values()) {
            try {
                h.dx = Integer.parseInt(p.getProperty(h.name() + ".dx", "0"));
                h.dy = Integer.parseInt(p.getProperty(h.name() + ".dy", "0"));
            } catch (NumberFormatException e) {
                h.dx = 0;
                h.dy = 0;
            }
        }
        for (CountedItem c : CountedItem.values()) {
            c.enabled = Boolean.parseBoolean(p.getProperty("item." + c.name(), "true"));
        }
        try {
            Crosshair.size = Math.floorMod(Integer.parseInt(p.getProperty("crossSize", "1")), 3);
        } catch (NumberFormatException e) {
            Crosshair.size = 1;
        }
        for (Settings s : values()) {
            s.enabled = Boolean.parseBoolean(p.getProperty(s.name(), String.valueOf(s.enabled)));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Settings s : values()) p.setProperty(s.name(), String.valueOf(s.enabled));
        p.setProperty("aspect", Aspect.current.name());
        for (HudPos h : HudPos.values()) {
            p.setProperty(h.name() + ".dx", String.valueOf(h.dx));
            p.setProperty(h.name() + ".dy", String.valueOf(h.dy));
        }
        for (CountedItem c : CountedItem.values()) p.setProperty("item." + c.name(), String.valueOf(c.enabled));
        p.setProperty("crossSize", String.valueOf(Crosshair.size));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "history");
        } catch (IOException e) {
            System.err.println("history: не удалось сохранить настройки: " + e.getMessage());
        }
    }
}
