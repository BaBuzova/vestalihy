package com.vestalihy.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, "vestalihy");

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PTUR_FLAME = PARTICLE_TYPES.register("ptur_flame", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VIHR_THRUSTER_SMOKE = PARTICLE_TYPES.register("vihr_thruster_smoke", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> C75_THRUSTER_SMOKE = PARTICLE_TYPES.register("c75_thruster_smoke", () -> new SimpleParticleType(false));
}
