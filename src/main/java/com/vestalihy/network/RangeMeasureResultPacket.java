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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/** Client -> server: результат замера дальности, сделанного в прицеле. */
public record RangeMeasureResultPacket(BlockPos modulePos, int rangeMeters, BlockPos targetPos) implements CustomPacketPayload {
    public static final Type<RangeMeasureResultPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "range_measure_result"));
    public static final StreamCodec<FriendlyByteBuf, RangeMeasureResultPacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, RangeMeasureResultPacket::modulePos,
                    ByteBufCodecs.INT, RangeMeasureResultPacket::rangeMeters,
                    ByteBufCodecs.optional(BlockPos.STREAM_CODEC), RangeMeasureResultPacket::targetPosOpt,
                    (pos, range, target) -> new RangeMeasureResultPacket(pos, range, target.orElse(null)));

    private Optional<BlockPos> targetPosOpt() {
        return Optional.ofNullable(this.targetPos);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RangeMeasureResultPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            Vec3 worldPos = Vec3.atCenterOf((Vec3i)payload.modulePos());
            Object subLevel = SableHelper.getSubLevelManagingPos(player.level(), payload.modulePos());
            if (subLevel != null) {
                worldPos = SableHelper.sublevelToWorld(subLevel, worldPos);
            }
            if (!player.isAlive()) return;
            // Оба конца проверяем в мировом фрейме: Sable-корабль может быть в саблевеле.
            Vec3 playerEye = com.vestalihy.compat.SableHelper.getEyePosInWorld(player, (float)0.0f);
            if (playerEye.distanceToSqr(worldPos) > 4096.0) return;
            if (SableHelper.getBlockEntitySafely(player.level(), payload.modulePos()) instanceof OpticsModuleBlockEntity module) {
                module.setBusMeasurement(payload.rangeMeters(), payload.targetPos());
            }
        });
    }
}
