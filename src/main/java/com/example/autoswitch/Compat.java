package com.example.autoswitch;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Тонкий слой совместимости 26.2 <-> 26.3: методы, которые Mojang любит переименовывать,
 * ищутся по имени в рантайме, поэтому один jar работает на обеих версиях.
 */
final class Compat {
    private static Method clickMethod;
    private static boolean clickSearched;

    private Compat() {}

    /** Вызов публичного метода по имени и аргументам; true, если метод найден и вызван. */
    private static boolean invoke(Object target, String name, Object... args) {
        for (Method m : target.getClass().getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            Class<?>[] pt = m.getParameterTypes();
            boolean ok = true;
            for (int i = 0; i < args.length; i++) {
                if (pt[i] == boolean.class && args[i] instanceof Boolean) continue;
                if (!pt[i].isInstance(args[i])) { ok = false; break; }
            }
            if (!ok) continue;
            try {
                m.invoke(target, args);
                return true;
            } catch (Throwable t) {
                AutoSwitchMod.LOGGER.error("Ошибка вызова " + name, t);
                return false;
            }
        }
        return false;
    }

    static void setScreen(Minecraft mc, Screen screen) {
        if (invoke(mc, "setScreenAndShow", screen)) return;
        if (invoke(mc, "setScreen", screen)) return;
        AutoSwitchMod.LOGGER.error("Не найден метод открытия экрана");
    }

    static void overlay(LocalPlayer player, Component text) {
        if (invoke(player, "sendOverlayMessage", text)) return;
        if (invoke(player, "displayClientMessage", text, true)) return;
        invoke(player, "sendSystemMessage", text);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static boolean swapWithHotbar(Minecraft mc, LocalPlayer player, int menuSlot, int hotbarIndex) {
        try {
            if (!clickSearched) {
                clickSearched = true;
                for (Method m : mc.gameMode.getClass().getMethods()) {
                    String n = m.getName();
                    if ((n.equals("handleContainerInput") || n.equals("handleInventoryMouseClick"))
                        && m.getParameterCount() == 5 && m.getParameterTypes()[3].isEnum()) {
                        clickMethod = m;
                        break;
                    }
                }
                if (clickMethod == null) AutoSwitchMod.LOGGER.error("Не найден метод клика по слоту в MultiPlayerGameMode");
            }
            if (clickMethod == null) return false;
            Object swap = Enum.valueOf((Class<Enum>) clickMethod.getParameterTypes()[3], "SWAP");
            clickMethod.invoke(mc.gameMode, player.inventoryMenu.containerId, menuSlot, hotbarIndex, swap, player);
            return true;
        } catch (Throwable t) {
            AutoSwitchMod.LOGGER.error("Ошибка перемещения предмета", t);
            return false;
        }
    }

    static int getSelectedSlot(Inventory inv) {
        try {
            try {
                return (int) Inventory.class.getMethod("getSelectedSlot").invoke(inv);
            } catch (NoSuchMethodException e) {
                Field f = Inventory.class.getDeclaredField("selected");
                f.setAccessible(true);
                return f.getInt(inv);
            }
        } catch (Throwable t) {
            return 0;
        }
    }

    static void setSelectedSlot(Inventory inv, int slot) {
        try {
            try {
                Inventory.class.getMethod("setSelectedSlot", int.class).invoke(inv, slot);
            } catch (NoSuchMethodException e) {
                Field f = Inventory.class.getDeclaredField("selected");
                f.setAccessible(true);
                f.setInt(inv, slot);
            }
        } catch (Throwable t) {
            AutoSwitchMod.LOGGER.error("Не удалось выбрать слот хотбара", t);
        }
    }
}
