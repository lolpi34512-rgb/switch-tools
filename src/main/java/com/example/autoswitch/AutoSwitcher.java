package com.example.autoswitch;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class AutoSwitcher {
    private static final List<TagKey<Item>> CATEGORIES = List.of(
        ItemTags.SHOVELS, ItemTags.PICKAXES, ItemTags.AXES, ItemTags.HOES, ItemTags.SWORDS);

    /** Предмет считается "почти сломанным", если осталось <= столько прочности. */
    private static final int NEAR_BREAK = 3;

    private static Item prevItem;
    private static int prevSlot = -1;
    private static boolean prevNearBreak;

    private AutoSwitcher() {}

    public static void reset() {
        prevItem = null;
        prevSlot = -1;
        prevNearBreak = false;
    }

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) { reset(); return; }

        AutoSwitchConfig cfg = AutoSwitchConfig.get();
        Inventory inv = player.getInventory();
        int cur = Compat.getSelectedSlot(inv);
        ItemStack held = inv.getItem(cur);

        // Раньше в этом слоте был почти сломанный инструмент, теперь слот пуст -> он сломался
        if (cfg.enabled && prevItem != null && prevNearBreak && prevSlot == cur && held.isEmpty()) {
            replace(mc, player, inv, cur, prevItem, cfg);
            cur = Compat.getSelectedSlot(inv);
            held = inv.getItem(cur);
        }

        prevSlot = cur;
        if (!held.isEmpty() && held.isDamageableItem()) {
            prevItem = held.getItem();
            prevNearBreak = held.getMaxDamage() - held.getDamageValue() <= NEAR_BREAK;
        } else {
            prevItem = null;
            prevNearBreak = false;
        }
    }

    private static void replace(Minecraft mc, LocalPlayer player, Inventory inv, int cur, Item broken, AutoSwitchConfig cfg) {
        int found = find(inv, cur, broken, false);
        if (found < 0 && cfg.sameCategoryFallback) found = find(inv, cur, broken, true);
        if (found < 0) return;

        if (found < 9) {
            Compat.setSelectedSlot(inv, found);            // уже в хотбаре — просто выбираем
        } else if (!Compat.swapWithHotbar(mc, player, found, cur)) { // из инвентаря — кладём в текущий слот хотбара
            return;
        }
        if (cfg.notify) {
            player.displayClientMessage(Component.literal("Auto Switch: предмет заменён"), true);
        }
    }

    /** Индекс слота инвентаря (0-8 хотбар, 9-35 инвентарь) или -1. Сначала хотбар, потом инвентарь. */
    private static int find(Inventory inv, int skip, Item broken, boolean byCategory) {
        ItemStack ref = broken.getDefaultInstance();
        for (int i = 0; i < 36; i++) {
            if (i == skip) continue;
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (!byCategory) {
                if (s.is(broken)) return i;
            } else {
                for (TagKey<Item> tag : CATEGORIES) {
                    if (ref.is(tag) && s.is(tag)) return i;
                }
            }
        }
        return -1;
    }
}
