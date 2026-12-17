package com.example.holeinthewall;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public final class GorillaBlocks {
    private static final Random RANDOM = new Random();
    private static final List<String> MAPS = List.of("volcanic_jungle", "sky_ruins");
    private static final List<String> COSMETICS = List.of(
        "Czapka Mikołaja", "Rogi Renifera", "Korona Małpy", "Słuchawki", "Opaska"
    );

    public static final Block BOTTLE_MACHINE = registerBlock(
        "bottle_machine",
        new BottleMachineBlock(AbstractBlock.Settings.create().strength(2.5f).requiresTool())
    );

    public static final Block ROUND_BOARD = registerBlock(
        "round_board",
        new RoundBoardBlock(AbstractBlock.Settings.create().strength(1.5f))
    );

    private GorillaBlocks() {}

    public static void register() {
        // Klasa rejestruje bloki w polach statycznych
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of("holeinthewall", name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static class BottleMachineBlock extends Block {
        public BottleMachineBlock(Settings settings) {
            super(settings);
        }

        @Override
        protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                boolean hasBottle = serverPlayer.getMainHandStack().isOf(Items.GLASS_BOTTLE);

                if (hasBottle) {
                    serverPlayer.getMainHandStack().decrement(1);
                    String cosmetic = COSMETICS.get(RANDOM.nextInt(COSMETICS.size()));
                    world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.2f);
                    serverPlayer.sendMessage(Text.literal("§b[Butelkomat] §a+15 coinów! §fOtrzymałeś dekorację: §d" + cosmetic), false);
                } else {
                    serverPlayer.sendMessage(Text.literal("§b[Butelkomat] §eWeź do ręki §fButelkę (Glass Bottle)§e, żeby wymienić ją na coiny i dekoracje!"), false);
                }
            }
            return ActionResult.SUCCESS;
        }
    }

    public static class RoundBoardBlock extends Block {
        public RoundBoardBlock(Settings settings) {
            super(settings);
        }

        @Override
        protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
            if (!world.isClient && world instanceof ServerWorld serverWorld) {
                String chosenMap = MAPS.get(RANDOM.nextInt(MAPS.size()));
                List<ServerPlayerEntity> players = serverWorld.getPlayers();
                String monsterName = players.isEmpty()
                    ? "Brak graczy"
                    : players.get(RANDOM.nextInt(players.size())).getName().getString();

                world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), SoundCategory.BLOCKS, 1.0f, 1.4f);

                for (ServerPlayerEntity p : players) {
                    p.sendMessage(Text.literal("§6[TABLICA LOSOWANIA] Mapa: §a" + chosenMap + " §6| Potwór: §c" + monsterName), false);
                }
            }
            return ActionResult.SUCCESS;
        }
    }
}
