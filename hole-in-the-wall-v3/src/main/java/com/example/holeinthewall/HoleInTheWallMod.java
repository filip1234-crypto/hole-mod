package com.example.holeinthewall;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class HoleInTheWallMod implements ModInitializer {
    public static final String MOD_ID = "holeinthewall";
    private static final Map<UUID, GameSession> SESSIONS = new HashMap<>();
    private static final Map<UUID, Integer> BEST_WALLS = new HashMap<>();
    private static final Map<UUID, Double> BEST_TIME = new HashMap<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("wallgame")
                .then(CommandManager.literal("start")
                    .executes(ctx -> startGame(ctx.getSource().getPlayerOrThrow(), GameModeType.KLASYCZNY))
                    .then(CommandManager.argument("tryb", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (GameModeType mode : GameModeType.values()) {
                                builder.suggest(mode.name().toLowerCase());
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            String modeStr = StringArgumentType.getString(ctx, "tryb");
                            GameModeType mode = GameModeType.fromString(modeStr);
                            return startGame(ctx.getSource().getPlayerOrThrow(), mode);
                        })
                    )
                )
                .then(CommandManager.literal("stop")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        GameSession session = SESSIONS.remove(player.getUuid());
                        if (session != null) {
                            session.stop(false, "Zatrzymano minigierke.");
                        } else {
                            player.sendMessage(Text.literal("Nie masz aktywnej gry.").formatted(Formatting.GRAY), false);
                        }
                        return 1;
                    })
                )
                .then(CommandManager.literal("rekord")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        int bestWalls = BEST_WALLS.getOrDefault(player.getUuid(), 0);
                        Double bestTime = BEST_TIME.get(player.getUuid());
                        String timeStr = (bestTime != null) ? String.format("%.1f s", bestTime) : "brak";
                        player.sendMessage(Text.literal("Twoje rekordy — Najwiecej scian: " + bestWalls + " | Najlepszy czas: " + timeStr)
                                .formatted(Formatting.GOLD, Formatting.BOLD), false);
                        return 1;
                    })
                )
            );
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, GameSession>> it = SESSIONS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, GameSession> entry = it.next();
                GameSession session = entry.getValue();
                session.tick();
                if (!session.isActive()) {
                    it.remove();
                }
            }
        });
    }

    private int startGame(ServerPlayerEntity player, GameModeType mode) {
        GameSession old = SESSIONS.remove(player.getUuid());
        if (old != null) {
            old.stop(false, "Restartowanie gry...");
        }

        GameSession session = new GameSession(player.getServerWorld(), player, mode, player.getBlockPos(), this::handleGameFinished);
        SESSIONS.put(player.getUuid(), session);

        player.sendMessage(Text.literal("Start gry Hole In The Wall! Tryb: " + mode.displayName)
                .formatted(Formatting.GREEN, Formatting.BOLD), false);
        return 1;
    }

    private void handleGameFinished(ServerPlayerEntity player, GameModeType mode, int wallsCleared, double seconds) {
        UUID uuid = player.getUuid();
        int prevBestWalls = BEST_WALLS.getOrDefault(uuid, 0);
        if (wallsCleared > prevBestWalls) {
            BEST_WALLS.put(uuid, wallsCleared);
            player.sendMessage(Text.literal("NOWY REKORD SCIAN: " + wallsCleared + "!")
                    .formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD), false);
        }

        if (wallsCleared > 0) {
            Double prevBestTime = BEST_TIME.get(uuid);
            if (prevBestTime == null || seconds < prevBestTime) {
                BEST_TIME.put(uuid, seconds);
                player.sendMessage(Text.literal(String.format("NOWY NAJLEPSZY CZAS: %.1f s!", seconds))
                        .formatted(Formatting.AQUA, Formatting.BOLD), false);
            }
        }
    }
}
