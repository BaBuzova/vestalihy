package com.vestalihy.network;

import com.vestalihy.registry.ModItems;
import com.vestalihy.registry.ModSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Перезарядка ПЗРК «Верба» (клавиша R): сервер проверяет наличие ракеты 9М340
 * в инвентаре, тратит её и переводит «Вербу» в заряженное состояние.
 */
public record VerbaReloadPacket() implements CustomPacketPayload {
    public static final VerbaReloadPacket INSTANCE = new VerbaReloadPacket();
    public static final Type<VerbaReloadPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "verba_reload"));
    public static final StreamCodec<FriendlyByteBuf, VerbaReloadPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(VerbaReloadPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !player.isAlive()) {
                return;
            }
            // В руке — незаряженная «Верба».
            ItemStack mainHeld = player.getMainHandItem();
            ItemStack offHeld = player.getOffhandItem();
            boolean inMain = mainHeld.is(ModItems.VERBA.get());
            boolean inOff = !inMain && offHeld.is(ModItems.VERBA.get());
            if (!inMain && !inOff) {
                return;
            }
            // Ищем ракету 9М340 в инвентаре.
            int rocketSlot = -1;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(ModItems.VERBA_ROCKET_ITEM.get())) {
                    rocketSlot = i;
                    break;
                }
            }
            if (rocketSlot < 0 && !player.getAbilities().instabuild) {
                return;
            }

            ItemStack loaded = new ItemStack(ModItems.VERBA_LOADED.get());
            if (inMain) {
                player.getInventory().setItem(player.getInventory().selected, loaded);
            } else {
                player.getInventory().offhand.set(0, loaded);
            }
            if (rocketSlot >= 0 && !player.getAbilities().instabuild) {
                player.getInventory().getItem(rocketSlot).shrink(1);
            }

            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.ATGM_RELOAD.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
        });
    }
}
