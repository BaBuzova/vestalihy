package com.vestalihy.network;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.compat.SableHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Клиент просит сервер переключить активный модуль оптики на прицеле
 * (клавиша смены оптики). Сервер валидирует дистанцию и крутит индекс в BE.
 */
public record CycleOpticsPacket(BlockPos scopePos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CycleOpticsPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath("vestalihy", "cycle_optics"));
    public static final StreamCodec<FriendlyByteBuf, CycleOpticsPacket> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, CycleOpticsPacket::scopePos, CycleOpticsPacket::new);

    @Override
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

    public static void handle(CycleOpticsPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player p = context.player();
            if (p instanceof ServerPlayer player) {
                if (!player.isAlive() || CycleOpticsPacket.getDistanceSqrSafely(player, payload.scopePos()) > 4096.0) {
                    return;
                }
                BlockEntity be = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(player.level(), payload.scopePos()) : player.level().getBlockEntity(payload.scopePos());
                if (be instanceof AimingBlockEntity aiming) {
                    aiming.cycleOpticsModule();
                } else if (be instanceof CommanderScopeBlockEntity scope) {
                    scope.cycleOpticsModule();
                }
            }
        });
    }
}
