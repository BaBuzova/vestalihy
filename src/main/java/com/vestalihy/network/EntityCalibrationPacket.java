package com.vestalihy.network;

import com.vestalihy.entity.CalibratableEntity;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Калибровка энтити (ПТУР/перископ): РЕАЛЬНОЕ перемещение энтити (setPos — хитбокс
 * едет вместе с ним) и реальный поворот по 3 осям (setRot + синхедата). Смена
 * позиции по дельте (кнопка = шаг), углы — абсолютные значения.
 */
public record EntityCalibrationPacket(UUID entityId, float dx, float dy, float dz,
                                      float yaw, float pitch, float roll) implements CustomPacketPayload {
    public static final Type<EntityCalibrationPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("vestalihy", "entity_calibration"));

    public static final StreamCodec<FriendlyByteBuf, EntityCalibrationPacket> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.entityId());
                buf.writeFloat(p.dx());
                buf.writeFloat(p.dy());
                buf.writeFloat(p.dz());
                buf.writeFloat(p.yaw());
                buf.writeFloat(p.pitch());
                buf.writeFloat(p.roll());
            },
            buf -> new EntityCalibrationPacket(buf.readUUID(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EntityCalibrationPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!player.isAlive()) return;

            float dx = payload.dx();
            float dy = payload.dy();
            float dz = payload.dz();
            if (Float.isNaN(dx) || Float.isInfinite(dx) || Float.isNaN(dy) || Float.isInfinite(dy)
                    || Float.isNaN(dz) || Float.isInfinite(dz)
                    || Float.isNaN(payload.yaw()) || Float.isInfinite(payload.yaw())
                    || Float.isNaN(payload.pitch()) || Float.isInfinite(payload.pitch())
                    || Float.isNaN(payload.roll()) || Float.isInfinite(payload.roll())) {
                return;
            }
            dx = Mth.clamp(dx, -2.0f, 2.0f);
            dy = Mth.clamp(dy, -2.0f, 2.0f);
            dz = Mth.clamp(dz, -2.0f, 2.0f);

            // Поиск строго по UUID: энтити на Sable-корабле живёт в координатах плота
            // (~20M) того же уровня, поэтому AABB вокруг игрока его не покрывает.
            Entity entity = null;
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                for (Entity e : serverLevel.getAllEntities()) {
                    if (e instanceof CalibratableEntity && e.isAlive() && e.getUUID().equals(payload.entityId())) {
                        entity = e;
                        break;
                    }
                }
            }
            if (entity == null) {
                entity = com.vestalihy.compat.SableHelper.findEntityByUuidInSubLevels(player.level(), payload.entityId());
            }
            if (entity == null) return;

            // Дистанция в МИРОВОМ фрейме: позиция игрока — мировая (как в OpticsOffsetPacket),
            // позиция трекаемого энтити — локальная (плот) -> конвертируем через позу сублевела.
            Object containing = com.vestalihy.compat.SableHelper.getContainingSubLevel(entity);
            Vec3 entityWorldPos = containing != null
                    ? com.vestalihy.compat.SableHelper.sublevelToWorld(containing, entity.position())
                    : entity.position();
            if (player.position().distanceToSqr(entityWorldPos) > 64.0) return;

            // Реальное перемещение: энтити на корабле живёт в локальных координатах
            // плота — двигаем обычным setPos в ЭТОМ фрейме. В пределах плота трекинг
            // Sable сохраняется (он переоценивается каждый тик по позиции энтити).
            // ВАЖНО: sable$setPlotPosition НЕ использовать — это stick-якорь в МИРОВЫХ
            // координатах, локальные координаты там телепортируют энтити в мусор и
            // трекинг теряется (энтити пропадает).
            double nx = entity.getX() + dx;
            double ny = entity.getY() + dy;
            double nz = entity.getZ() + dz;
            entity.setPos(nx, ny, nz);
            // Реальный поворот: setRot ставит yRot/xRot энтити (синхронизируются сервером),
            // синхедата гарантирует углы для рендера.
            ((CalibratableEntity) entity).applyCalibration(payload.yaw(), payload.pitch(), payload.roll());
        });
    }
}
