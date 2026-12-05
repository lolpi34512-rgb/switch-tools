package com.example.autoswitch;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoSwitchMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("autoswitch");

    @Override
    public void onInitializeClient() {
        AutoSwitchConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(AutoSwitcher::tick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(
                LiteralArgumentBuilder.<FabricClientCommandSource>literal("switch")
                    .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("on").executes(ctx -> {
                        set(true);
                        ctx.getSource().sendFeedback(Component.literal("Auto Switch: ВКЛ"));
                        return 1;
                    }))
                    .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("off").executes(ctx -> {
                        set(false);
                        ctx.getSource().sendFeedback(Component.literal("Auto Switch: ВЫКЛ"));
                        return 1;
                    }))
                    .executes(ctx -> {
                        ctx.getSource().sendFeedback(Component.literal("Auto Switch сейчас: "
                            + (AutoSwitchConfig.get().enabled ? "ВКЛ" : "ВЫКЛ") + "  (/switch on | /switch off)"));
                        return 1;
                    })
            ));
    }

    private static void set(boolean v) {
        AutoSwitchConfig.get().enabled = v;
        AutoSwitchConfig.save();
        AutoSwitcher.reset();
    }
}
