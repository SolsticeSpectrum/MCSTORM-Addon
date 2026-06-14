package org.darkreaper.darkhack.utils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.UnloadChunkS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class ChunkProcessor {

    private ExecutorService executor;

    private final int threads;
    private final BiConsumer<ChunkPos, WorldChunk> loadChunkConsumer;
    private final BiConsumer<ChunkPos, WorldChunk> unloadChunkConsumer;
    private final BiConsumer<BlockPos, BlockState> updateBlockConsumer;

    public ChunkProcessor(int threads,
                          BiConsumer<ChunkPos, WorldChunk> loadChunkConsumer,
                          BiConsumer<ChunkPos, WorldChunk> unloadChunkConsumer,
                          BiConsumer<BlockPos, BlockState> updateBlockConsumer) {
        this.threads = threads;
        this.loadChunkConsumer = loadChunkConsumer;
        this.unloadChunkConsumer = unloadChunkConsumer;
        this.updateBlockConsumer = updateBlockConsumer;
    }

    public void start() {
        executor = Executors.newFixedThreadPool(threads);
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    public void stop() {
        MeteorClient.EVENT_BUS.unsubscribe(this);
        executor.shutdownNow();
        executor = null;
    }

    public void restartExecutor() {
        executor.shutdownNow();
        executor = Executors.newFixedThreadPool(threads);
    }

    public void submitAllLoadedChunks() {
        if (loadChunkConsumer != null) {
            for (WorldChunk chunk: WorldUtils.getLoadedChunks()) {
                executor.execute(() -> loadChunkConsumer.accept(chunk.getPos(), chunk));
            }
        }
    }

    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (MinecraftClient.getInstance().world == null)
            return;

        if (updateBlockConsumer != null && event.packet instanceof BlockUpdateS2CPacket packet) {

            executor.execute(() -> updateBlockConsumer.accept(packet.getPos(), packet.getState()));
        } else if (updateBlockConsumer != null && event.packet instanceof ExplosionS2CPacket packet) {

            for (BlockPos pos: packet.getAffectedBlocks()) {
                executor.execute(() -> updateBlockConsumer.accept(pos, Blocks.AIR.getDefaultState()));
            }
        } else if (updateBlockConsumer != null && event.packet instanceof ChunkDeltaUpdateS2CPacket packet) {

            packet.visitUpdates((pos, state) -> {
                BlockPos blockPos = pos.toImmutable();
                executor.execute(() -> updateBlockConsumer.accept(blockPos, state));
            });
        } else if (loadChunkConsumer != null && event.packet instanceof ChunkDataS2CPacket packet) {

            ChunkPos cp = new ChunkPos(packet.getX(), packet.getZ());
            WorldChunk chunk = new WorldChunk(MinecraftClient.getInstance().world, cp);
            chunk.loadFromPacket(packet.getChunkData().getSectionsDataBuf(), new NbtCompound(), packet.getChunkData().getBlockEntities(packet.getX(), packet.getZ()));

            executor.execute(() -> loadChunkConsumer.accept(cp, chunk));
        } else if (unloadChunkConsumer != null && event.packet instanceof UnloadChunkS2CPacket packet) {

            ChunkPos cp = new ChunkPos(packet.getX(), packet.getZ());
            WorldChunk chunk = MinecraftClient.getInstance().world.getChunk(cp.x, cp.z);

            executor.execute(() -> unloadChunkConsumer.accept(cp, chunk));
        }
    }
}
