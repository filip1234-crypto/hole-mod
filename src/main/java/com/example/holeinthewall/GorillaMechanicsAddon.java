package com.example.holeinthewall;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

public class GorillaMechanicsAddon {
    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 40 == 0) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    if (player.getWorld().getBlockState(player.getBlockPos().down()).isOf(GorillaBlocks.GORILLA_BOUNCE_BLOCK)) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 2, false, false, true));
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 1, false, false, true));
                    }
                }
            }
        });
        HoleInTheWallMod.LOGGER.info("Gorilla mechanics addon registered!");
    }
}
