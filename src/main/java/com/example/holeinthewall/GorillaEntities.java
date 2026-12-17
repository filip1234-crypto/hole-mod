package com.example.holeinthewall;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class GorillaEntities {
    public static final EntityType<ArmlessMonkeyEntity> ARMLESS_MONKEY = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of("holeinthewall", "armless_monkey"),
        EntityType.Builder.create(ArmlessMonkeyEntity::new, SpawnGroup.CREATURE)
            .dimensions(0.75f, 1.1f)
            .build()
    );

    public static final EntityType<GorillaMonsterEntity> GORILLA_MONSTER = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of("holeinthewall", "gorilla_monster"),
        EntityType.Builder.create(GorillaMonsterEntity::new, SpawnGroup.MONSTER)
            .dimensions(1.1f, 1.85f)
            .build()
    );

    private GorillaEntities() {}

    public static void register() {
        FabricDefaultAttributeRegistry.register(ARMLESS_MONKEY, PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
        );

        FabricDefaultAttributeRegistry.register(GORILLA_MONSTER, HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
        );
    }

    // "Małpa bez rąk" – brak ataku rękami, skoczny ruch po arenie
    public static class ArmlessMonkeyEntity extends PathAwareEntity {
        public ArmlessMonkeyEntity(EntityType<? extends PathAwareEntity> type, World world) {
            super(type, world);
        }

        @Override
        protected void initGoals() {
            this.goalSelector.add(1, new WanderAroundFarGoal(this, 1.1));
            this.goalSelector.add(2, new LookAroundGoal(this));
        }

        @Override
        public void tickMovement() {
            super.tickMovement();
            if (!this.getWorld().isClient && this.isOnGround() && this.random.nextInt(35) == 0) {
                this.setVelocity(this.getVelocity().x, 0.52, this.getVelocity().z);
                this.velocityDirty = true;
            }
        }
    }

    // Potwór – pościg i atak na wybranej mapie
    public static class GorillaMonsterEntity extends HostileEntity {
        public GorillaMonsterEntity(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        protected void initGoals() {
            this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, false));
            this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
            this.goalSelector.add(3, new LookAroundGoal(this));
        }
    }
}
