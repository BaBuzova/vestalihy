package com.vestalihy.network;

import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.VerbaRocketEntity;
import com.vestalihy.registry.ModEntities;
import com.vestalihy.registry.ModItems;
import com.vestalihy.registry.ModSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Пуск ракеты 9М340 из ПЗРК «Верба». Клиент шлёт захваченную цель
 * (UUID Sable-субуровня + точка захвата в локальных координатах корабля);
 * сервер проверяет, что в руках заряженная «Верба», и запускает ракету.
 */
public record VerbaFirePacket(UUID targetSubLevelId, double localX, double localY, double localZ)
        implements CustomPacketPayload {
    public static final Type<VerbaFirePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "verba_fire"));
    public static final StreamCodec<FriendlyByteBuf, VerbaFirePacket> STREAM_CODEC = StreamCodec.ofMember(
            VerbaFirePacket::encode, VerbaFirePacket::decode);

    private static void encode(VerbaFirePacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetSubLevelId());
        buf.writeDouble(packet.localX());
        buf.writeDouble(packet.localY());
        buf.writeDouble(packet.localZ());
    }

    private static VerbaFirePacket decode(FriendlyByteBuf buf) {
        return new VerbaFirePacket(buf.readUUID(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    private static final Map<UUID, Long> COOLDOWNS = new ConcurrentHashMap<>();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(VerbaFirePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()) {
                return;
            }
            long now = System.currentTimeMillis();
            Long last = COOLDOWNS.get(player.getUUID());
            if (last != null && now - last < 1000L) {
                return;
            }

            // В руках должна быть именно заряженная «Верба».
            ItemStack mainHeld = player.getMainHandItem();
            ItemStack offHeld = player.getOffhandItem();
            boolean inMain = mainHeld.is(ModItems.VERBA_LOADED.get());
            boolean inOff = !inMain && offHeld.is(ModItems.VERBA_LOADED.get());
            if (!inMain && !inOff) {
                return;
            }
            ItemStack held = inMain ? mainHeld : offHeld;

            // Цель — существующий Sable-субуровень.
            if (payload.targetSubLevelId() == null || !SableHelper.isAvailable()
                    || SableHelper.getSubLevelById(player.level(), payload.targetSubLevelId()) == null) {
                return;
            }

            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            VerbaRocketEntity rocket = new VerbaRocketEntity(
                    (EntityType<? extends VerbaRocketEntity>) ModEntities.VERBA_ROCKET.get(), player.level());
            Vec3 spawn = eye.add(look.scale(0.6));
            rocket.moveTo(spawn.x, spawn.y, spawn.z, player.getYRot(), player.getXRot());
            rocket.setDeltaMovement(look.scale(VerbaRocketEntity.INITIAL_SPEED));
            rocket.setTarget(payload.targetSubLevelId(), new Vec3(payload.localX(), payload.localY(), payload.localZ()));
            player.level().addFreshEntity(rocket);

            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.FIRE_PTUR.get(), SoundSource.PLAYERS, 1.2f, 1.3f);

            held.shrink(1);
            ItemStack empty = new ItemStack(ModItems.VERBA.get());
            if (inMain) {
                player.getInventory().setItem(player.getInventory().selected, empty);
            } else {
                player.getInventory().offhand.set(0, empty);
            }
            COOLDOWNS.put(player.getUUID(), now);
        });
    }
}
