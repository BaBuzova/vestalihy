package com.vestalihy.mixin;

import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.compat.synaxis.OpticsModuleBusState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Отслеживает активные оптические модули для Synaxis. Без мода Synaxis
 * VestalihyMixinPlugin не применяет миксин (имя содержит Synaxis).
 */
@Mixin(value = OpticsModuleBlockEntity.class, remap = false)
public class MixinSynaxisOpticsModuleEndpoint {
    private OpticsModuleBlockEntity vestalihy$self() {
        return (OpticsModuleBlockEntity)(Object)this;
    }

    @Inject(method = "onBusLevelChanged", at = @At("HEAD"), remap = false)
    private void vestalihy$onLevel(Level level, CallbackInfo ci) {
        if (level == null) {
            OpticsModuleBusState.remove(this.vestalihy$self());
        } else {
            OpticsModuleBusState.add(this.vestalihy$self());
        }
    }

    @Inject(method = "onBusRemoved", at = @At("HEAD"), remap = false)
    private void vestalihy$onRemoved(CallbackInfo ci) {
        OpticsModuleBusState.remove(this.vestalihy$self());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"), remap = false)
    private void vestalihy$onLoaded(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        OpticsModuleBusState.add(this.vestalihy$self());
    }
}
