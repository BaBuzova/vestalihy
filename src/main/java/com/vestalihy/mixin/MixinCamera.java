package com.vestalihy.mixin;

import com.mojang.logging.LogUtils;
import com.vestalihy.client.AimingHandler;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Camera.class})
public abstract class MixinCamera {
    @Shadow
    private Vec3 position;
    @Shadow
    @Final
    private BlockPos.MutableBlockPos blockPosition;
    @Shadow
    @Final
    private Quaternionf rotation;
    @Shadow
    @Final
    private Vector3f forwards;
    @Shadow
    @Final
    private Vector3f up;
    @Shadow
    @Final
    private Vector3f left;
    @Shadow
    private float yRot;
    @Shadow
    private float xRot;
    @Inject(method={"setup"}, at={@At(value="RETURN")})
    private void vestalihy$onSetup(BlockGetter blockGetter, Entity entity, boolean bl, boolean bl2, float f, CallbackInfo callbackInfo) {
        if (AimingHandler.isAiming()) {
            Vec3 vec3 = AimingHandler.getAbsoluteWorldCameraPosition(f);
            Quaternionf quaternionf = AimingHandler.getAbsoluteWorldCameraRotation(f);
            if (vec3 != null && quaternionf != null) {
                this.position = vec3;
                this.blockPosition.set(vec3.x, vec3.y, vec3.z);
                this.rotation.set((Quaternionfc)quaternionf);
                this.forwards.set(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)quaternionf);
                this.up.set(0.0f, 1.0f, 0.0f).rotate((Quaternionfc)quaternionf);
                this.left.set(-1.0f, 0.0f, 0.0f).rotate((Quaternionfc)quaternionf);
                Vector3f vector3f = quaternionf.getEulerAnglesYXZ(new Vector3f());
                this.yRot = -180.0f - (float)Math.toDegrees(vector3f.y);
                this.xRot = (float)(-Math.toDegrees(vector3f.x));
            } else {
            }
        }
    }

    @Inject(method={"synaxis$applyCameraBlockPose(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZFLorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private void vestalihy$cancelSynaxisTransform(CallbackInfo callbackInfo) {
        if (AimingHandler.isAiming()) {
            callbackInfo.cancel();
        }
    }
}
