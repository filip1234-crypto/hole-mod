package com.example.holeinthewall;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class GorillaEntities {
    public static final String MOD_ID = "holeinthewall";

    public static final EntityType<WolfEntity> GORILLA_COMPANION = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "gorilla_companion"),
            EntityType.Builder.create(WolfEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.85f, 0.85f)
                    .build()
    );

    public static void register() {
        // Rejestracja encji w momencie startu moda
    }
}
