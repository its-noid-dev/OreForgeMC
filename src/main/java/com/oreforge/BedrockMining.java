package com.oreforge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = OreForge.MOD_ID)
public class BedrockMining {
    private static final int MINING_TICKS = 200;
    private static final int MAX_IDLE_TICKS = 5;
    private static final Map<UUID, Progress> MINING = new HashMap<>();

    private static class Progress {
        private final ResourceKey<Level> dimension;
        private final BlockPos pos;
        private int ticks;
        private int idleTicks;

        private Progress(ResourceKey<Level> dimension, BlockPos pos) {
            this.dimension = dimension;
            this.pos = pos;
        }
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            stop(player);
            if (canMine(player, event.getPos())) {
                MINING.put(player.getUUID(), new Progress(player.level().dimension(), event.getPos().immutable()));
            }
        } else if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) {
            stop(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Progress progress = MINING.get(player.getUUID());
        if (progress == null) {
            return;
        }
        progress.idleTicks = player.swinging ? 0 : progress.idleTicks + 1;
        if (progress.idleTicks > MAX_IDLE_TICKS || progress.dimension != player.level().dimension()
                || !canMine(player, progress.pos) || !isLookingAt(player, progress.pos)) {
            stop(player);
            return;
        }

        ServerLevel level = player.serverLevel();
        progress.ticks++;
        level.destroyBlockProgress(-player.getId() - 1, progress.pos, progress.ticks * 10 / MINING_TICKS);
        if (progress.ticks >= MINING_TICKS) {
            stop(player);
            BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(level, progress.pos, level.getBlockState(progress.pos), player);
            if (!NeoForge.EVENT_BUS.post(breakEvent).isCanceled()) {
                level.destroyBlock(progress.pos, false, player);
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stop(player);
        }
    }

    private static boolean canMine(ServerPlayer player, BlockPos pos) {
        return player.isAlive()
                && player.getMainHandItem().is(ModItems.GOD_PICKAXE.get())
                && player.level().getBlockState(pos).is(Blocks.BEDROCK)
                && player.level().mayInteract(player, pos)
                && !player.blockActionRestricted(player.level(), pos, player.gameMode.getGameModeForPlayer());
    }

    private static boolean isLookingAt(ServerPlayer player, BlockPos pos) {
        HitResult hit = player.pick(player.blockInteractionRange() + 0.5, 1.0F, false);
        return hit instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK && blockHit.getBlockPos().equals(pos);
    }

    private static void stop(ServerPlayer player) {
        Progress progress = MINING.remove(player.getUUID());
        if (progress != null) {
            ServerLevel level = player.server.getLevel(progress.dimension);
            if (level != null) {
                level.destroyBlockProgress(-player.getId() - 1, progress.pos, -1);
            }
        }
    }
}