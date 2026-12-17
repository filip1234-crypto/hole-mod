package com.example.holeinthewall;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class GorillaBlocks {
    public static final Block GORILLA_BOUNCE_BLOCK = registerBlock(
            "gorilla_bounce_block",
            new Block(AbstractBlock.Settings.create()
                    .strength(1.0f)
                    .jumpVelocityMultiplier(1.6f)
                    .sounds(BlockSoundGroup.SLIME))
    );

    public static final Block WALL_HOLE_FRAME = registerBlock(
            "wall_hole_frame",
            new Block(AbstractBlock.Settings.create()
                    .strength(2.0f)
                    .sounds(BlockSoundGroup.WOOD))
    );

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(HoleInTheWallMod.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void register() {
        HoleInTheWallMod.LOGGER.info("Registering Gorilla blocks for " + HoleInTheWallMod.MOD_ID);
    }
}
