package com.vestalihy.mixin;

import com.vestalihy.block.InvarMShellBlock;
import com.vestalihy.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCannonPropellantBlock;

/**
 * Гейт совместимости «Инвар-М + метательное устройство»:
 *  — большой Инвар-М стреляет ТОЛЬКО с метательным устройством (никаких пороховых зарядов);
 *  — метательное устройство не стреляет никакие снаряды, кроме большого Инвар-М.
 */
@Mixin(value = MountedBigCannonContraption.class, remap = false)
public abstract class MixinMountedBigCannonContraption {

    @Inject(method = "fireShot", at = @At("HEAD"), cancellable = true)
    private void vestalihy$checkThrowingDeviceCompatibility(ServerLevel level, PitchOrientedContraptionEntity entity, CallbackInfo ci) {
        MountedBigCannonContraption cannon = (MountedBigCannonContraption) (Object) this;
        BlockPos pos = cannon.getStartPos().immutable();
        Direction walk = cannon.initialOrientation();

        boolean hasThrowingDevice = false;
        boolean hasOtherPropellant = false;
        Block munition = null;

        for (int i = 0; i < 256; ++i) {
            BlockEntity be = cannon.presentBlockEntities.get(pos);
            if (!(be instanceof IBigCannonBlockEntity cbe)) {
                break;
            }
            Block contained = cbe.cannonBehavior().block().state().getBlock();
            if (contained instanceof ProjectileBlock) {
                if (munition == null) {
                    munition = contained;
                }
            } else if (contained instanceof BigCannonPropellantBlock) {
                if (contained == ModBlocks.THROWING_DEVICE.get()) {
                    hasThrowingDevice = true;
                } else {
                    hasOtherPropellant = true;
                }
            }
            pos = pos.relative(walk);
        }

        boolean invarM = munition instanceof InvarMShellBlock;
        Component message = null;
        if (invarM && (!hasThrowingDevice || hasOtherPropellant)) {
            message = Component.translatable("message.vestalihy.invar_m_needs_throwing_device");
        } else if (hasThrowingDevice && !invarM) {
            message = Component.translatable("message.vestalihy.throwing_device_invar_m_only");
        }
        if (message == null) {
            return;
        }

        double maxDistSq = 32.0 * 32.0;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(entity.getX(), entity.getY(), entity.getZ()) < maxDistSq) {
                player.displayClientMessage(message, true);
            }
        }
        ci.cancel();
    }
}
