package com.example.holeinthewall;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.*;

public final class GorillaMechanicsAddon {
    public static final Map<String, BlockPos> MAPS = Map.of(
        "volcanic_jungle", new BlockPos(0, 80, 0),
        "sky_ruins", new BlockPos(200, 120, 200)
    );
    private static final List<String> MAP_LIST = List.of("volcanic_jungle", "sky_ruins");
    private static final List<String> COSMETICS = List.of(
        "Czapka Mikołaja", "Rogi Renifera", "Korona Małpy", "Słuchawki", "Opaska"
    );

    private static final Map<UUID, Integer> COINS = new HashMap<>();
    private static final Map<UUID, Integer> BOTTLES = new HashMap<>();
    private static final Map<UUID, String> MONKEY_COLOR = new HashMap<>();
    private static final Map<UUID, List<String>> UNLOCKED_COSMETICS = new HashMap<>();
    private static final Set<UUID> MONSTERS = new HashSet<>();
    private static final Set<UUID> NEXT_ROUND_MONKEYS = new HashSet<>();

    private static String activeRoomCode = "LOBBY";
    private static String currentMap = "volcanic_jungle";
    private static final Random RANDOM = new Random();

    private GorillaMechanicsAddon() {}

    public static void register() {
        GorillaEntities.register();
        registerCommands();
        registerMonsterStretchAndSmash();
    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("gorillablock")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    giveGorillaKit(player);
                    player.sendMessage(Text.literal("§a[GillaOS] Otrzymałeś Gorilla Block, Kilof i Butelkę!"), false);
                    return 1;
                })
                .then(CommandManager.literal("map")
                    .then(CommandManager.argument("name", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            String name = StringArgumentType.getString(ctx, "name").toLowerCase(Locale.ROOT);
                            BlockPos pos = MAPS.get(name);
                            if (pos == null) {
                                player.sendMessage(Text.literal("§cNieznana mapa. Wybierz: volcanic_jungle lub sky_ruins"), false);
                                return 0;
                            }
                            player.teleport(player.getServerWorld(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYaw(), player.getPitch());
                            player.sendMessage(Text.literal("§aPrzeniesiono na mapę: §f" + name), false);
                            return 1;
                        })))
                .then(CommandManager.literal("pc")
                    .then(CommandManager.argument("code", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            activeRoomCode = StringArgumentType.getString(ctx, "code").toUpperCase(Locale.ROOT);
                            NEXT_ROUND_MONKEYS.add(player.getUuid());
                            MONKEY_COLOR.putIfAbsent(player.getUuid(), "orange");
                            player.sendMessage(Text.literal("§e[GillaOS PC] Pokój: §f" + activeRoomCode + " §e| Dołączysz jako małpa w kolejnej rundzie!"), false);
                            return 1;
                        })))
                .then(CommandManager.literal("nextround")
                    .executes(ctx -> {
                        ServerPlayerEntity caller = ctx.getSource().getPlayerOrThrow();
                        ServerWorld world = caller.getServerWorld();
                        currentMap = MAP_LIST.get(RANDOM.nextInt(MAP_LIST.size()));

                        List<ServerPlayerEntity> players = world.getPlayers();
                        MONSTERS.clear();

                        for (ServerPlayerEntity p : players) {
                            if (NEXT_ROUND_MONKEYS.remove(p.getUuid())) {
                                MONKEY_COLOR.putIfAbsent(p.getUuid(), "orange");
                            }
                        }

                        if (!players.isEmpty()) {
                            ServerPlayerEntity chosenMonster = players.get(RANDOM.nextInt(players.size()));
                            MONSTERS.add(chosenMonster.getUuid());
                            for (ServerPlayerEntity p : players) {
                                p.sendMessage(Text.literal("§6[TABLICA LOSOWANIA] Mapa: §a" + currentMap + " §6| Potwór: §c" + chosenMonster.getName().getString()), false);
                            }
                        }
                        return 1;
                    }))
                .then(CommandManager.literal("bottle")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        UUID id = player.getUuid();
                        int bottles = BOTTLES.getOrDefault(id, 0) + 1;
                        BOTTLES.put(id, bottles);

                        int earnedCoins = 15;
                        int totalCoins = COINS.getOrDefault(id, 0) + earnedCoins;
                        COINS.put(id, totalCoins);

                        String unlocked = COSMETICS.get(RANDOM.nextInt(COSMETICS.size()));
                        UNLOCKED_COSMETICS.computeIfAbsent(id, k -> new ArrayList<>()).add(unlocked);

                        player.sendMessage(Text.literal("§b[Butelkomat] +" + earnedCoins + " coinów (łącznie: " + totalCoins + ") | Nowa dekoracja: §d" + unlocked), false);
                        return 1;
                    }))
                .then(CommandManager.literal("color")
                    .then(CommandManager.argument("hexOrName", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            String col = StringArgumentType.getString(ctx, "hexOrName").toLowerCase(Locale.ROOT);
                            MONKEY_COLOR.put(player.getUuid(), col);
                            player.sendMessage(Text.literal("§aUstawiono kolor małpki: §f" + col), false);
                            return 1;
                        })))
            );
        });
    }

    private static void giveGorillaKit(ServerPlayerEntity player) {
        ItemStack block = new ItemStack(Items.SLIME_BLOCK);
        block.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Gorilla Block"));

        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Kilof Łowcy"));

        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        bottle.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Butelka do Butelkomatu"));

        player.giveItemStack(block);
        player.giveItemStack(pickaxe);
        player.giveItemStack(bottle);
    }

    private static void registerMonsterStretchAndSmash() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer && entity instanceof LivingEntity target) {
                if (MONSTERS.contains(serverPlayer.getUuid()) && serverPlayer.distanceTo(target) <= 5.5) {
                    performStretchAndHeadBonk(serverPlayer, target);
                }
            }
            return ActionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer && hand == Hand.MAIN_HAND) {
                if (MONSTERS.contains(serverPlayer.getUuid())) {
                    findNearbyTarget(serverPlayer, 5.5).ifPresent(target -> performStretchAndHeadBonk(serverPlayer, target));
                }
            }
            return TypedActionResult.pass(player.getStackInHand(hand));
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> ActionResult.PASS);
    }

    private static Optional<LivingEntity> findNearbyTarget(ServerPlayerEntity monster, double range) {
        List<LivingEntity> candidates = monster.getServerWorld().getEntitiesByClass(
            LivingEntity.class,
            monster.getBoundingBox().expand(range),
            e -> e != monster && e.isAlive()
        );
        return candidates.stream().min(Comparator.comparingDouble(monster::distanceTo));
    }

    private static void performStretchAndHeadBonk(ServerPlayerEntity monster, LivingEntity target) {
        ServerWorld world = monster.getServerWorld();

        Vec3d dir = target.getPos().subtract(monster.getPos()).normalize();
        monster.setVelocity(dir.x * 0.85, 0.35, dir.z * 0.85);
        monster.velocityDirty = true;
        monster.setPitch(-65.0f);

        Vector3f rgb = colorToRgb(MONKEY_COLOR.getOrDefault(target.getUuid(), "orange"));
        DustParticleEffect effect = new DustParticleEffect(rgb, 1.8f);
        world.spawnParticles(effect, target.getX(), target.getY() + target.getHeight(), target.getZ(), 28, 0.35, 0.25, 0.35, 0.05);

        if (target instanceof ServerPlayerEntity monkeyPlayer) {
            int bonus = 10;
            COINS.merge(monster.getUuid(), bonus, Integer::sum);
            monkeyPlayer.sendMessage(Text.literal("§eZłapany przez potwora! Efekt w kolorze: §f" + MONKEY_COLOR.getOrDefault(monkeyPlayer.getUuid(), "orange")), false);
        }
    }

    private static Vector3f colorToRgb(String color) {
        return switch (color) {
            case "red" -> new Vector3f(1.0f, 0.15f, 0.15f);
            case "blue" -> new Vector3f(0.15f, 0.45f, 1.0f);
            case "green" -> new Vector3f(0.2f, 0.95f, 0.3f);
            case "yellow" -> new Vector3f(1.0f, 0.9f, 0.15f);
            case "pink" -> new Vector3f(1.0f, 0.4f, 0.75f);
            default -> new Vector3f(1.0f, 0.5f, 0.05f);
        };
    }
}
