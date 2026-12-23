/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.AABB
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.vestalihy.network;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.entity.TubusEntity;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LaunchPturPacket(BlockPos aimingBlockPos) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<LaunchPturPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"launch_ptur"));
    public static final StreamCodec<FriendlyByteBuf, LaunchPturPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)BlockPos.STREAM_CODEC, LaunchPturPacket::aimingBlockPos, LaunchPturPacket::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static final java.util.Map<java.util.UUID, Long> COOLDOWNS = new java.util.concurrent.ConcurrentHashMap<>();

    public static void handle(LaunchPturPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player tempPlayer = context.player();
            if (!(tempPlayer instanceof ServerPlayer player)) return;
            BlockPos sightPos = payload.aimingBlockPos();
            if (sightPos == null || !player.isAlive() || player.isSpectator()) return;

            // Валидация расстояния до прицельного блока
            Vec3 blockWorldPos = Vec3.atCenterOf(sightPos);
            if (com.vestalihy.compat.SableHelper.isAvailable()) {
                Object subLevel = com.vestalihy.compat.SableHelper.getSubLevelManagingPos(player.level(), sightPos);
                if (subLevel != null) {
                    blockWorldPos = com.vestalihy.compat.SableHelper.sublevelToWorld(subLevel, blockWorldPos);
                }
            }
            if (player.position().distanceToSqr(blockWorldPos) > 4096.0) {
                return;
            }

            long now = System.currentTimeMillis();
            Long last = COOLDOWNS.get(player.getUUID());
            if (last != null && now - last < 1000L) {
                return;
            }

            BlockEntity be = player.level().getBlockEntity(sightPos);
            boolean isValidOperator = false;
            if (be instanceof AimingBlockEntity aiming) {
                isValidOperator = player.getUUID().equals(aiming.getOperator(player.level()) != null ? aiming.getOperator(player.level()).getUUID() : null);
            } else if (be instanceof CommanderScopeBlockEntity scope) {
                isValidOperator = player.getUUID().equals(scope.getOperator(player.level()) != null ? scope.getOperator(player.level()).getUUID() : null);
            }
            if (isValidOperator) {
                AABB scanArea = new AABB(sightPos).inflate(64.0);
                List<TubusEntity> launchers = player.level().getEntitiesOfClass(TubusEntity.class, scanArea);
                for (TubusEntity launcher : launchers) {
                    if (sightPos.equals(launcher.getCommanderScopePos()) && !launcher.isEmpty()) {
                        if (launcher.launch()) {
                            COOLDOWNS.put(player.getUUID(), now);
                            break;
                        }
                    }
                }
            }
        });
    }
}

