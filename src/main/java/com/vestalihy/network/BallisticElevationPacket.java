package com.vestalihy.network;

import com.vestalihy.compat.CBCHelper;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record BallisticElevationPacket(BlockPos mountPos, float deltaPitch) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BallisticElevationPacket> TYPE = 
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("vestalihy", "ballistic_elevation"));
    public static final StreamCodec<FriendlyByteBuf, BallisticElevationPacket> STREAM_CODEC = 
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, BallisticElevationPacket::mountPos,
                    ByteBufCodecs.FLOAT, BallisticElevationPacket::deltaPitch,
                    BallisticElevationPacket::new
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static double getDistanceSqrSafely(ServerPlayer player, BlockPos pos) {
        Object subLevel;
        Vec3 blockWorldPos = Vec3.atCenterOf((Vec3i) pos);
        if (SableHelper.isAvailable() && (subLevel = SableHelper.getSubLevelManagingPos(player.level(), pos)) != null) {
            blockWorldPos = SableHelper.sublevelToWorld(subLevel, blockWorldPos);
        }
        return player.position().distanceToSqr(blockWorldPos);
    }

    public static void handle(BallisticElevationPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player p = context.player();
            if (p instanceof ServerPlayer player) {
                if (!player.isAlive()) return;
                if (Float.isNaN(payload.deltaPitch()) || Float.isInfinite(payload.deltaPitch())) return;
                if (getDistanceSqrSafely(player, payload.mountPos()) > 4096.0) return;
                CBCHelper.adjustMountPitch(player.level(), payload.mountPos(), payload.deltaPitch());
            }
        });
    }
}
