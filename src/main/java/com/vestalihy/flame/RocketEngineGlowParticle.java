package com.vestalihy.flame;

import com.vestalihy.mixin.flame.ParticleEngineAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Depth-tested flare attached every render frame; its lifetime is the rocket's flight. */
public final class RocketEngineGlowParticle extends TextureSheetParticle {
    private final net.minecraft.world.entity.Entity rocket;
    public RocketEngineGlowParticle(ClientLevel level, net.minecraft.world.entity.Entity rocket) {
        super(level, rocket.getX(), rocket.getY(), rocket.getZ());
        this.rocket = rocket;
        this.hasPhysics = false;
        var atlas = ((ParticleEngineAccessor)Minecraft.getInstance().particleEngine).vestalihy$getParticleTextureAtlas();
        setSprite(atlas.getSprite(ResourceLocation.parse("vestalihy:mts_exact/mtsofficialpack/bullets/flash64_translucent")));
        setColor(1F, .86F, .42F);
    }
    @Override public void tick() {
        if (!ExplosionLighting.engineActive(rocket)) { remove(); return; }
        setPos(rocket.getX(), rocket.getY(), rocket.getZ());
    }
    @Override public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (!ExplosionLighting.engineActive(rocket)) return;
        var position = OrdnanceGlow.position(rocket,partialTick);
        this.x = this.xo = position.x; this.y = this.yo = position.y; this.z = this.zo = position.z;
        this.quadSize = OrdnanceGlow.size(OrdnanceGlow.kind(rocket)) * ExplosionLightCurve.enginePulse(OrdnanceGlow.age(rocket) + partialTick);
        this.alpha = .85F*OrdnanceGlow.gain(rocket);
        super.render(buffer, camera, partialTick);
    }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    @Override protected int getLightColor(float partialTick) { return 0xF000F0; }

    public static RocketEngineGlowParticleProvider provider(){return new RocketEngineGlowParticleProvider();}
    public static class RocketEngineGlowParticleProvider implements net.minecraft.client.particle.ParticleProvider<SimpleParticleType> {
        @Override
        public RocketEngineGlowParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return null; // Глоу создаётся напрямую из Engine-записи (нужна ссылка на ракету).
        }
    }
}
