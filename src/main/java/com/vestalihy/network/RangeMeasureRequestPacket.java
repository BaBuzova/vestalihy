package com.vestalihy.network;

import com.vestalihy.client.AimingHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> client: просьба сделать замер дальности через конкретный оптический модуль. */
public record RangeMeasureRequestPacket(BlockPos modulePos) implements CustomPacketPayload {
    public static final Type<RangeMeasureRequestPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "range_measure_request"));
    public static final StreamCodec<FriendlyByteBuf, RangeMeasureRequestPacket> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, RangeMeasureRequestPacket::modulePos, RangeMeasureRequestPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RangeMeasureRequestPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> AimingHandler.measureForBus(packet.modulePos()));
    }
}
