package com.example.holeinthewall;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class GorillaEntities {
    public static final EntityType<SlimeEntity> GORILLA_RUNNER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(HoleInTheWallMod.MOD_ID, "gorilla_runner"),
            EntityType.Builder.create(SlimeEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.8f, 0.8f)
                    .build()
    );

    public static void register() {
        HoleInTheWallMod.LOGGER.info("Registering Gorilla entities for " + HoleInTheWallMod.MOD_ID);
    }
}
