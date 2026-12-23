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
import com.vestalihy.compat.SableHelper;
import java.util.Optional;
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

public record AimingPacket(BlockPos cannonMountPos, BlockPos aimingBlockPos, boolean startAiming) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<AimingPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"aiming"));
    public static final StreamCodec<FriendlyByteBuf, AimingPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.optional((StreamCodec)BlockPos.STREAM_CODEC), AimingPacket::cannonMountPosOpt, (StreamCodec)ByteBufCodecs.optional((StreamCodec)BlockPos.STREAM_CODEC), AimingPacket::aimingBlockPosOpt, (StreamCodec)ByteBufCodecs.BOOL, AimingPacket::startAiming, AimingPacket::new);

    private AimingPacket(Optional<BlockPos> mountPos, Optional<BlockPos> aimingPos, boolean start) {
        this((BlockPos)mountPos.orElse(null), (BlockPos)aimingPos.orElse(null), start);
    }

    private Optional<BlockPos> cannonMountPosOpt() {
        return Optional.ofNullable(this.cannonMountPos);
    }

    private Optional<BlockPos> aimingBlockPosOpt() {
        return Optional.ofNullable(this.aimingBlockPos);
    }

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

    public static void handle(AimingPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player patt0$temp = context.player();
            if (patt0$temp instanceof ServerPlayer player) {
                if (!player.isAlive()) return;

                if (payload.startAiming()) {
                    if (payload.cannonMountPos() != null && AimingPacket.getDistanceSqrSafely(player, payload.cannonMountPos()) > 4096.0) {
                        return;
                    }
                    if (payload.aimingBlockPos() != null && AimingPacket.getDistanceSqrSafely(player, payload.aimingBlockPos()) > 4096.0) {
                        return;
                    }
                }

                if (payload.aimingBlockPos() != null) {
                    BlockEntity be = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(player.level(), payload.aimingBlockPos()) : player.level().getBlockEntity(payload.aimingBlockPos());
                    if (be instanceof CommanderScopeBlockEntity scope) {
                        if (payload.startAiming()) {
                            // Назначаем оператора, если блок свободен или уже принадлежит игроку
                            Player currentOp = scope.getOperator(player.level());
                            if (currentOp == null || currentOp.getUUID().equals(player.getUUID())) {
                                scope.setOperator(player);
                            }
                        } else {
                            // Сбросить оператора может только текущий оператор этого блока
                            Player currentOp = scope.getOperator(player.level());
                            if (currentOp != null && currentOp.getUUID().equals(player.getUUID())) {
                                scope.setOperator(null);
                            }
                        }
                    } else if (be instanceof AimingBlockEntity aiming) {
                        if (payload.startAiming()) {
                            Player currentOp = aiming.getOperator(player.level());
                            if (currentOp == null || currentOp.getUUID().equals(player.getUUID())) {
                                aiming.setOperator(player);
                                aiming.setCannonMountPos(payload.cannonMountPos());
                            }
                        } else {
                            Player currentOp = aiming.getOperator(player.level());
                            if (currentOp != null && currentOp.getUUID().equals(player.getUUID())) {
                                aiming.setOperator(null);
                                // Маунт — это сохранённое подключение, при выходе из прицела его НЕ сбрасываем.
                            }
                        }
                    }
                }
            }
        });
    }
}

