package com.example.holeinthewall;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HoleInTheWallMod implements ModInitializer {
    public static final String MOD_ID = "holeinthewall";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GorillaBlocks.register();
        GorillaEntities.register();
        GorillaMechanicsAddon.register();
        LOGGER.info("Hole in the Wall + Gorilla Tag addon initialized!");
    }
}
