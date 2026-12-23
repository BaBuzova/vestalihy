package com.vestalihy.network;

import com.vestalihy.client.AimingHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server-to-client notification sent only to the operator of a drowned ATGM. */
public record WaterFailurePacket(boolean show) implements CustomPacketPayload {
    public static final Type<WaterFailurePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "water_failure"));
    public static final StreamCodec<FriendlyByteBuf, WaterFailurePacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, WaterFailurePacket::show, WaterFailurePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(WaterFailurePacket packet, IPayloadContext context) {
        if (packet.show()) context.enqueueWork(AimingHandler::showWaterFailure);
    }
}