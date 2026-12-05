package com.example.autoswitch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class AutoSwitchConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autoswitch.json");
    private static AutoSwitchConfig instance = new AutoSwitchConfig();

    /** Главный выключатель (/switch on|off). */
    public boolean enabled = true;
    /** Если такого же предмета нет — брать инструмент той же категории (лопата/кирка/топор/мотыга/меч). */
    public boolean sameCategoryFallback = true;
    /** Показывать сообщение над хотбаром. */
    public boolean notify = true;

    public static AutoSwitchConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                AutoSwitchConfig c = GSON.fromJson(Files.readString(FILE), AutoSwitchConfig.class);
                if (c != null) instance = c;
            } else {
                save();
            }
        } catch (Exception e) {
            AutoSwitchMod.LOGGER.warn("Не удалось прочитать конфиг", e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (Exception e) {
            AutoSwitchMod.LOGGER.warn("Не удалось сохранить конфиг", e);
        }
    }
}
