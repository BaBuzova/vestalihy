/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.vestalihy.network;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.compat.SableHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpticsRotationPacket(BlockPos pos, float yaw, float pitch) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<OpticsRotationPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"optics_rotation"));
    public static final StreamCodec<FriendlyByteBuf, OpticsRotationPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)BlockPos.STREAM_CODEC, OpticsRotationPacket::pos, (StreamCodec)ByteBufCodecs.FLOAT, OpticsRotationPacket::yaw, (StreamCodec)ByteBufCodecs.FLOAT, OpticsRotationPacket::pitch, OpticsRotationPacket::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static double getDistanceSqrSafely(ServerPlayer player, BlockPos pos) {
        Object subLevel;
        Vec3 blockWorldPos = Vec3.atCenterOf((Vec3i)pos);
        if (SableHelper.isAvailable() && (subLevel = SableHelper.getSubLevelManagingPos(player.level(), pos)) != null) {
            blockWorldPos = SableHelper.sublevelToWorld(subLevel, blockWorldPos);
        }
        return player.position().distanceToSqr(blockWorldPos);
    }

    public static void handle(OpticsRotationPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player patt0$temp = context.player();
            if (patt0$temp instanceof ServerPlayer player) {
                if (!player.isAlive()) return;

                float yaw = payload.yaw();
                float pitch = payload.pitch();
                if (Float.isNaN(yaw) || Float.isInfinite(yaw) || Float.isNaN(pitch) || Float.isInfinite(pitch)) {
                    return;
                }
                pitch = net.minecraft.util.Mth.clamp(pitch, -90.0f, 90.0f);
                yaw = net.minecraft.util.Mth.wrapDegrees(yaw);

                if (OpticsRotationPacket.getDistanceSqrSafely(player, payload.pos()) > 4096.0) {
                    return;
                }
                BlockEntity be = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(player.level(), payload.pos()) : player.level().getBlockEntity(payload.pos());
                if (be instanceof OpticsModuleBlockEntity optics) {
                    optics.setRotation(yaw, pitch);
                } else if (be instanceof AimingBlockEntity aiming) {
                    aiming.setRotation(yaw, pitch);
                } else if (be instanceof CommanderScopeBlockEntity scope) {
                    scope.setRotation(yaw, pitch);
                }
            }
        });
    }
}

