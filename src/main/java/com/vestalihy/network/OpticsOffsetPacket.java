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

public record OpticsOffsetPacket(BlockPos pos, float offsetX, float offsetY, float offsetZ) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<OpticsOffsetPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"optics_offset"));
    public static final StreamCodec<FriendlyByteBuf, OpticsOffsetPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)BlockPos.STREAM_CODEC, OpticsOffsetPacket::pos, (StreamCodec)ByteBufCodecs.FLOAT, OpticsOffsetPacket::offsetX, (StreamCodec)ByteBufCodecs.FLOAT, OpticsOffsetPacket::offsetY, (StreamCodec)ByteBufCodecs.FLOAT, OpticsOffsetPacket::offsetZ, OpticsOffsetPacket::new);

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

    public static void handle(OpticsOffsetPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player patt0$temp = context.player();
            if (patt0$temp instanceof ServerPlayer player) {
                if (!player.isAlive()) return;

                float ox = payload.offsetX();
                float oy = payload.offsetY();
                float oz = payload.offsetZ();
                if (Float.isNaN(ox) || Float.isInfinite(ox) || Float.isNaN(oy) || Float.isInfinite(oy) || Float.isNaN(oz) || Float.isInfinite(oz)) {
                    return;
                }
                ox = net.minecraft.util.Mth.clamp(ox, -10.0f, 10.0f);
                oy = net.minecraft.util.Mth.clamp(oy, -10.0f, 10.0f);
                oz = net.minecraft.util.Mth.clamp(oz, -10.0f, 10.0f);

                if (OpticsOffsetPacket.getDistanceSqrSafely(player, payload.pos()) > 64.0) {
                    return;
                }
                BlockEntity be = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(player.level(), payload.pos()) : player.level().getBlockEntity(payload.pos());
                if (be instanceof OpticsModuleBlockEntity optics) {
                    optics.setOffsets(ox, oy, oz);
                }
            }
        });
    }
}

