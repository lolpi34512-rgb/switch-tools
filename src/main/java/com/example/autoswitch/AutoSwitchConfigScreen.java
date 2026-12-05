package com.example.autoswitch;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class AutoSwitchConfigScreen extends Screen {
    private final Screen parent;

    public AutoSwitchConfigScreen(Screen parent) {
        super(Component.literal("Auto Switch"));
        this.parent = parent;
    }

    private static Component label(String name, boolean v) {
        return Component.literal(name + ": " + (v ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    protected void init() {
        AutoSwitchConfig c = AutoSwitchConfig.get();
        int x = this.width / 2 - 110;
        int y = this.height / 4;

        addRenderableWidget(Button.builder(label("Автозамена", c.enabled), b -> {
            c.enabled = !c.enabled;
            AutoSwitcher.reset();
            b.setMessage(label("Автозамена", c.enabled));
        }).bounds(x, y, 220, 20).build());

        addRenderableWidget(Button.builder(label("Похожий инструмент", c.sameCategoryFallback), b -> {
            c.sameCategoryFallback = !c.sameCategoryFallback;
            b.setMessage(label("Похожий инструмент", c.sameCategoryFallback));
        }).bounds(x, y + 26, 220, 20).build());

        addRenderableWidget(Button.builder(label("Сообщение", c.notify), b -> {
            c.notify = !c.notify;
            b.setMessage(label("Сообщение", c.notify));
        }).bounds(x, y + 52, 220, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
            .bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    @Override
    public void onClose() {
        AutoSwitchConfig.save();
        Compat.setScreen(this.minecraft, parent);
    }
}
