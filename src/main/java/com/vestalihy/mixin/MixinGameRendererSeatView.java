package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Повторяет механизм Sable «entities_turn_with_sub_levels» для стоящих игроков,
 * но для сидящего в транспорте во время прицеливания в перископ. Sable свой
 * компенсатор применяет только при getVehicle() == null, поэтому взгляд сидящего
 * «приклеивался» к кораблю. Здесь каждый кадр вычитается дельта доворота корабля
 * из углов игрока — инкрементально, ровно как у Sable, без накопленной
 * абсолютной дельты (иначе возникала бесконечная раскрутка камеры).
 */
@Mixin(value = {GameRenderer.class})
public class MixinGameRendererSeatView {
    @Unique
    private final Quaterniond vestalihy$lastOrientation = new Quaterniond();
    @Unique
    private UUID vestalihy$lastSubLevel = null;

    @Inject(method = {"renderLevel"}, at = {@At(value = "HEAD")})
    private void vestalihy$seatViewCompensation(DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        // Компенсация только пока целься в перископ и сидишь в транспорте на корабле.
        // Для одиночного (не вращающегося) перископа компенсация НЕ нужна:
        // clampRotation каждый тик ставит-view по мировому углу самого перископа,
        // который уже вращается вместе с кораблём. Двойная компенсация даёт тряску.
        if (player == null || !AimingHandler.isAiming() || AimingHandler.getActivePeriscope() == null
                || !AimingHandler.getActivePeriscope().isArc()
                || minecraft.level == null || !minecraft.level.isClientSide()) {
            this.vestalihy$lastSubLevel = null;
            return;
        }
        Entity vehicle = player.getVehicle();
        if (vehicle == null) {
            this.vestalihy$lastSubLevel = null;
            return;
        }
        SubLevel subLevel = null;
        try {
            subLevel = Sable.HELPER.getVehicleSubLevel((Entity) player);
        } catch (Throwable ignored) {
        }
        if (!(subLevel instanceof ClientSubLevel clientSubLevel) || clientSubLevel.isRemoved()) {
            this.vestalihy$lastSubLevel = null;
            return;
        }
        Quaterniondc current = clientSubLevel.renderPose().orientation();
        if (this.vestalihy$lastSubLevel == null || !this.vestalihy$lastSubLevel.equals(clientSubLevel.getUniqueId())) {
            this.vestalihy$lastOrientation.set(current);
            this.vestalihy$lastSubLevel = clientSubLevel.getUniqueId();
            return;
        }
        Quaterniond relative = current.div(this.vestalihy$lastOrientation, new Quaterniond());
        float delta = (float) Math.toDegrees(2.0 * relative.y / relative.w);
        if (Float.isFinite(delta) && delta != 0.0f) {
            player.yBodyRot -= delta;
            player.yBodyRotO -= delta;
            player.yHeadRot -= delta;
            player.yHeadRotO -= delta;
            player.setYRot(player.getYRot() - delta);
            player.yRotO -= delta;
        }
        this.vestalihy$lastOrientation.set(current);
    }
}
