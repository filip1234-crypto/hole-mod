package com.example.holeinthewall;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.Random;

public class GameSession {
    private static final int TRACK_WIDTH = 5;
    private static final int WALL_HEIGHT = 4;
    private static final int TRACK_LENGTH = 26;

    private final ServerWorld world;
    private final ServerPlayerEntity player;
    private final GameModeType mode;
    private final BlockPos origin;
    private final Random random = new Random();

    private boolean active = true;
    private long totalTicks = 0;
    private int moveTimer = 0;
    private int currentMoveInterval;

    private int wallsCleared = 0;
    private int wallZOffset = TRACK_LENGTH - 2;
    private boolean[][] currentWallShape;
    private Block currentWallBlock = Blocks.CYAN_CONCRETE;

    private static final Block[] WALL_COLORS = new Block[]{
        Blocks.CYAN_CONCRETE,
        Blocks.LIME_CONCRETE,
        Blocks.ORANGE_CONCRETE,
        Blocks.MAGENTA_CONCRETE,
        Blocks.YELLOW_CONCRETE,
        Blocks.LIGHT_BLUE_CONCRETE
    };

    public GameSession(ServerWorld world, ServerPlayerEntity player, GameModeType mode, BlockPos startPos) {
        this.world = world;
        this.player = player;
        this.mode = mode;
        this.origin = new BlockPos(startPos.getX() - 2, startPos.getY(), startPos.getZ() - 2);
        this.currentMoveInterval = mode.startMoveIntervalTicks;

        buildArena();
        player.teleport(world, origin.getX() + 2.5, origin.getY() + 1.0, origin.getZ() + 2.5, 0.0f, 0.0f);
        spawnNextWall();
    }

    private void buildArena() {
        clearArena();
        for (int z = 0; z < TRACK_LENGTH; z++) {
            for (int x = -2; x <= TRACK_WIDTH + 1; x++) {
                BlockPos floorPos = origin.add(x, 0, z);
                if (x >= 0 && x < TRACK_WIDTH) {
                    Block floorBlock = (z % 2 == 0) ? Blocks.WHITE_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE;
                    world.setBlockState(floorPos, floorBlock.getDefaultState());
                } else {
                    world.setBlockState(floorPos, Blocks.WATER.getDefaultState());
                }
            }
        }
    }

    public void clearArena() {
        for (int z = 0; z < TRACK_LENGTH; z++) {
            for (int x = -2; x <= TRACK_WIDTH + 1; x++) {
                for (int y = 0; y <= WALL_HEIGHT + 1; y++) {
                    world.setBlockState(origin.add(x, y, z), Blocks.AIR.getDefaultState());
                }
            }
        }
    }

    private void spawnNextWall() {
        wallZOffset = TRACK_LENGTH - 2;
        currentWallShape = WallShapes.getRandomShape(random, mode.hardShapesOnly);
        currentWallBlock = WALL_COLORS[random.nextInt(WALL_COLORS.length)];
        renderWall(wallZOffset, true);
    }

    private void renderWall(int zOffset, boolean place) {
        if (currentWallShape == null || zOffset < 0 || zOffset >= TRACK_LENGTH) return;
        for (int x = 0; x < TRACK_WIDTH; x++) {
            for (int y = 0; y < WALL_HEIGHT; y++) {
                if (currentWallShape[x][y]) {
                    BlockPos pos = origin.add(x, y + 1, zOffset);
                    world.setBlockState(pos, place ? currentWallBlock.getDefaultState() : Blocks.AIR.getDefaultState());
                }
            }
        }
    }

    public void tick() {
        if (!active) return;
        if (player.isDisconnected() || !player.isAlive()) {
            stop(false, "Przerwano gre.");
            return;
        }

        totalTicks++;
        moveTimer++;

        if (player.getY() < origin.getY() + 0.3) {
            player.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.MASTER, 1.0f, 1.0f);
            stop(false, "Spadles z toru! Wynik: " + wallsCleared + " scian.");
            return;
        }

        if (checkCollision()) {
            player.playSoundToPlayer(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.MASTER, 0.8f, 1.2f);
            stop(false, "Uderzyles w sciane! Zaliczono: " + wallsCleared + " scian w " + formatTime() + " s.");
            return;
        }

        if (moveTimer >= currentMoveInterval) {
            moveTimer = 0;
            renderWall(wallZOffset, false);
            wallZOffset--;

            if (wallZOffset < 0) {
                wallsCleared++;
                player.playSoundToPlayer(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 1.0f, 1.2f);

                if (mode.targetWalls > 0 && wallsCleared >= mode.targetWalls) {
                    player.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.0f, 1.0f);
                    stop(true, "WYGRANA! Ukonczono " + wallsCleared + "/" + mode.targetWalls + " scian w czasie " + formatTime() + " s!");
                    return;
                }

                if (mode.speedUpEveryWalls > 0 && wallsCleared % mode.speedUpEveryWalls == 0 && currentMoveInterval > 2) {
                    currentMoveInterval--;
                }

                spawnNextWall();
            } else {
                renderWall(wallZOffset, true);
            }
        }

        String goalText = (mode.targetWalls > 0) ? (wallsCleared + "/" + mode.targetWalls) : String.valueOf(wallsCleared);
        Text hud = Text.literal("[" + mode.displayName + "] ")
                .formatted(Formatting.GOLD, Formatting.BOLD)
                .append(Text.literal("Sciana: " + goalText).formatted(Formatting.AQUA))
                .append(Text.literal("  |  ").formatted(Formatting.DARK_GRAY))
                .append(Text.literal("Czas: " + formatTime() + " s").formatted(Formatting.YELLOW));

        player.sendMessage(hud, true);
    }

    private boolean checkCollision() {
        if (currentWallShape == null) return false;
        Box playerBox = player.getBoundingBox().contract(0.08);
        for (int x = 0; x < TRACK_WIDTH; x++) {
            for (int y = 0; y < WALL_HEIGHT; y++) {
                if (currentWallShape[x][y]) {
                    BlockPos pos = origin.add(x, y + 1, wallZOffset);
                    Box blockBox = new Box(pos);
                    if (playerBox.intersects(blockBox)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private String formatTime() {
        double seconds = totalTicks / 20.0;
        return String.format("%.1f", seconds);
    }

    public void stop(boolean win, String message) {
        if (!active) return;
        active = false;
        renderWall(wallZOffset, false);
        clearArena();
        player.sendMessage(Text.literal(message).formatted(win ? Formatting.GREEN : Formatting.RED, Formatting.BOLD), false);
    }

    public boolean isActive() {
        return active;
    }
}
