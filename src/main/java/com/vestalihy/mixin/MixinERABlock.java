package com.vestalihy.mixin;

import com.vestalihy.entity.PturJetEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;

@Mixin(targets={"riftyboi.cbcmodernwarfare.content.reactive.ERABlock"}, remap=false)
public class MixinERABlock {
    @Inject(method={"onProjectileHit"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void vestalihy$killPturJet(Level level, BlockState blockState, BlockHitResult blockHitResult, Projectile projectile, CallbackInfo callbackInfo) {
        if (!level.isClientSide && projectile instanceof PturJetEntity) {
            BlockPos blockPos = blockHitResult.getBlockPos();
            projectile.discard();
            level.removeBlock(blockPos, false);
            FlakExplosion flakExplosion = new FlakExplosion(
                level, null, null,
                blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                2.0f, 2.0f,
                Explosion.BlockInteraction.DESTROY
            );
            CreateBigCannons.handleCustomExplosion(level, flakExplosion);
            SoundType soundType = blockState.getSoundType();
            level.playSound(null, blockPos, soundType.getBreakSound(), SoundSource.NEUTRAL, soundType.getVolume() * 0.25f, soundType.getPitch());
            callbackInfo.cancel();
        }
    }
}
