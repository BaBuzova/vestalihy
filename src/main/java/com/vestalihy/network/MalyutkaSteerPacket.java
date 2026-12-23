/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.vestalihy.network;

import com.vestalihy.entity.MalytkaEntity;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MalyutkaSteerPacket(boolean left, boolean right, boolean up, boolean down) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<MalyutkaSteerPacket> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"malyutka_steer"));
    public static final StreamCodec<FriendlyByteBuf, MalyutkaSteerPacket> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.BOOL, MalyutkaSteerPacket::left, (StreamCodec)ByteBufCodecs.BOOL, MalyutkaSteerPacket::right, (StreamCodec)ByteBufCodecs.BOOL, MalyutkaSteerPacket::up, (StreamCodec)ByteBufCodecs.BOOL, MalyutkaSteerPacket::down, MalyutkaSteerPacket::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MalyutkaSteerPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player patt0$temp = context.player();
            if (patt0$temp instanceof ServerPlayer player) {
                if (!player.isAlive() || player.isSpectator()) return;
                List entities = player.level().getEntitiesOfClass(MalytkaEntity.class, player.getBoundingBox().inflate(256.0));
                for (Object e : entities) {
                    MalytkaEntity malytka = (MalytkaEntity) e;
                    if (!malytka.isGuidedBy((Player)player)) continue;
                    malytka.setInputState(payload.left(), payload.right(), payload.up(), payload.down());
                }
            }
        });
    }
}

