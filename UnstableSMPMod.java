package dev.teowok0k.unstablesmp;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class UnstableSMPMod implements ModInitializer {
    private static final Random RANDOM = new Random();
    private static final String[] BOT_NAMES = {
            "CinderScout", "VoidWalker", "Orbital_07", "ScandalGuest", "AshenGuard",
            "FarlandsKid", "NullObserver", "CrimsonTrader", "EndResearcher", "EchoRunner",
            "CrestVillager", "StarCourier", "Unknown_404", "RedstonePilot"
    };
    private static final String[] LOCATIONS = {"spawn", "cindercrest", "scandal", "endbase", "orbital"};
    private static boolean randomBotsEnabled = true;
    private static int ticksUntilBot = randomDelay();

    private static int randomDelay() {
        return ThreadLocalRandom.current().nextInt(3 * 60 * 20, 7 * 60 * 20 + 1);
    }

    @Override
    public void onInitialize() {
        registerCommands();
        ServerTickEvents.END_SERVER_TICK.register(this::tickBots);
    }

    private void tickBots(MinecraftServer server) {
        if (!randomBotsEnabled) return;
        if (--ticksUntilBot > 0) return;
        ticksUntilBot = randomDelay();

        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) return;

        ServerPlayerEntity target = players.get(RANDOM.nextInt(players.size()));
        ServerWorld world = (ServerWorld) target.getWorld();

        // Pick a nearby column, then move to the top solid surface rather than spawning in blocks/lava.
        int dx = RANDOM.nextInt(17) - 8;
        int dz = RANDOM.nextInt(17) - 8;
        BlockPos column = target.getBlockPos().add(dx, 0, dz);
        BlockPos surface = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
        if (!world.getBlockState(surface.down()).isSolidBlock(world, surface.down())) return;
        if (!world.getFluidState(surface).isEmpty()) return;

        String name = BOT_NAMES[RANDOM.nextInt(BOT_NAMES.length)] + "_" + (10 + RANDOM.nextInt(90));
        spawnVexBot(server, name, Vec3d.ofCenter(surface), target.getYaw());
    }

    private void spawnVexBot(MinecraftServer server, String name, Vec3d position, float yaw) {
        try {
            Class<?> api = Class.forName("vexbot.api.VexBotApi");
            Method spawn = findMethod(api, "spawnBot", 5);
            if (spawn == null) {
                System.err.println("[Unstable SMP] VexBot API spawnBot not found.");
                return;
            }
            Object result = spawn.invoke(null, server, name, position, yaw, "");
            if (Boolean.TRUE.equals(result)) {
                Method resolve = findMethod(api, "resolveBot", 2);
                Method gear = findMethod(api, "giveRandomGear", 1);
                if (resolve != null && gear != null) {
                    Object bot = resolve.invoke(null, server, name);
                    if (bot != null) gear.invoke(null, bot);
                }
                System.out.println("[Unstable SMP] Spawned VexBot: " + name);
            }
        } catch (ClassNotFoundException e) {
            System.out.println("[Unstable SMP] VexBot is not installed; random bot spawning is paused.");
            randomBotsEnabled = false;
        } catch (Exception e) {
            System.err.println("[Unstable SMP] VexBot integration error: " + e.getClass().getSimpleName());
        }
    }

    private static Method findMethod(Class<?> owner, String name, int parameterCount) {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) return method;
        }
        return null;
    }

    private void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("usmp")
                .then(CommandManager.literal("tp")
                    .then(CommandManager.argument("location", StringArgumentType.word())
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            String location = StringArgumentType.getString(context, "location").toLowerCase(Locale.ROOT);
                            if (!List.of(LOCATIONS).contains(location)) {
                                context.getSource().sendError(Text.literal("Unknown location. Use: spawn, cindercrest, scandal, endbase, orbital."));
                                return 0;
                            }
                            String coords = coordinates(location);
                            String dimension = location.equals("endbase") ? "minecraft:the_end" : "minecraft:overworld";
                            String command = "execute in " + dimension + " run tp @s " + coords;
                            context.getSource().getServer().getCommandManager()
                                    .executeWithPrefix(context.getSource(), command);
                            return 1;
                        })))
                .then(CommandManager.literal("orbital")
                    .requires(source -> source.hasPermissionLevel(2))
                    .executes(context -> {
                        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                        ItemStack token = new ItemStack(Items.ECHO_SHARD);
                        token.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Orbital Beacon").styled(style -> style.withColor(0xB66CFF).withItalic(false)));
                        player.getInventory().insertStack(token);
                        player.sendMessage(Text.literal("§5[UNSTABLE] §dOrbital Beacon выдан."), false);
                        return 1;
                    }))
                .then(CommandManager.literal("bots")
                    .requires(source -> source.hasPermissionLevel(2))
                    .then(CommandManager.literal("on").executes(context -> {
                        randomBotsEnabled = true;
                        ticksUntilBot = randomDelay();
                        context.getSource().sendFeedback(() -> Text.literal("§5[UNSTABLE] §aRandom VexBot encounters enabled (3–7 min)."), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("off").executes(context -> {
                        randomBotsEnabled = false;
                        context.getSource().sendFeedback(() -> Text.literal("§5[UNSTABLE] §cRandom VexBot encounters disabled."), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("list").executes(context -> {
                        try {
                            Class<?> api = Class.forName("vexbot.api.VexBotApi");
                            Method list = findMethod(api, "listBots", 0);
                            Object result = list == null ? "API unavailable" : list.invoke(null);
                            context.getSource().sendFeedback(() -> Text.literal("§5[UNSTABLE] §dVexBot roster: §f" + result), false);
                        } catch (Exception e) {
                            context.getSource().sendError(Text.literal("VexBot not found or API unavailable."));
                        }
                        return 1;
                    })))
                .then(CommandManager.literal("botspawn")
                    .requires(source -> source.hasPermissionLevel(2))
                    .executes(context -> {
                        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                        String name = BOT_NAMES[RANDOM.nextInt(BOT_NAMES.length)] + "_" + (10 + RANDOM.nextInt(90));
                        Vec3d pos = player.getPos().add(3, 0, 3);
                        spawnVexBot(context.getSource().getServer(), name, pos, player.getYaw());
                        context.getSource().sendFeedback(() -> Text.literal("§5[UNSTABLE] §dRequested VexBot spawn: §f" + name), false);
                        return 1;
                    }))
                .then(CommandManager.literal("archive").executes(context -> {
                    context.getSource().sendFeedback(() -> Text.literal("§5UNSTABLE SMP ARCHIVE §7| Lore • Orbitals • Plans • Builds • Cindercrest"), false);
                    context.getSource().sendFeedback(() -> Text.literal("§7Imported schematics are in the ZIP's /schematics folder. Use Litematica to place them."), false);
                    return 1;
                }))
                .then(CommandManager.literal("help").executes(context -> {
                    context.getSource().sendFeedback(() -> Text.literal("§5[UNSTABLE] §f/usmp tp <spawn|cindercrest|scandal|endbase|orbital>"), false);
                    context.getSource().sendFeedback(() -> Text.literal("§f/usmp orbital • /usmp bots <on|off|list> • /usmp botspawn • /usmp archive"), false);
                    return 1;
                }))
            )
        );
    }

    private static String coordinates(String key) {
        // Edit these in UnstableSMPMod.java if your world uses different coordinates.
        return switch (key) {
            case "cindercrest" -> "120 90 -80";
            case "scandal" -> "-240 80 160";
            case "endbase" -> "100 65 -100";
            case "orbital" -> "0 180 0";
            default -> "0 100 0";
        };
    }
}
