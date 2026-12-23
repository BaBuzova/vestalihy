package com.vestalihy.network;

import com.vestalihy.client.AimingHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> client: входный сигнал шины thermal_vision. */
public record ThermalVisionBusPacket(BlockPos modulePos, boolean enabled) implements CustomPacketPayload {
    public static final Type<ThermalVisionBusPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "thermal_vision_bus"));
    public static final StreamCodec<FriendlyByteBuf, ThermalVisionBusPacket> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, ThermalVisionBusPacket::modulePos,
                    ByteBufCodecs.BOOL, ThermalVisionBusPacket::enabled, ThermalVisionBusPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ThermalVisionBusPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> AimingHandler.applyBusThermal(packet.modulePos(), packet.enabled()));
    }
}
