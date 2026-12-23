package com.vestalihy.flame;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VihrThrusterSmokeParticle extends TextureSheetParticle {
    private static final int FULL_BRIGHT = 0xF000F0;

    public static VihrThrusterSmokeParticleProvider provider(SpriteSet spriteSet) {
        return new VihrThrusterSmokeParticleProvider(spriteSet);
    }

    public static class VihrThrusterSmokeParticleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public VihrThrusterSmokeParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new VihrThrusterSmokeParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
        }
    }

    private final SpriteSet spriteSet;
    private final float startQuadSize;
    private final float endQuadSize;
    private final boolean heavyRocket;
    private float illumination;

    public static ParticleProvider<SimpleParticleType> scaledProvider(SpriteSet sprites,float scale){
        return (type,world,x,y,z,vx,vy,vz)->new VihrThrusterSmokeParticle(world,x,y,z,vx,vy,vz,sprites,scale);
    }
    protected VihrThrusterSmokeParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
        this(world,x,y,z,vx,vy,vz,spriteSet,1);
    }
    private VihrThrusterSmokeParticle(ClientLevel world,double x,double y,double z,double vx,double vy,double vz,SpriteSet spriteSet,float scale){
        super(world, x, y, z);
        this.spriteSet = spriteSet;
        this.heavyRocket=scale>1;
        this.setSize(0.14F, 0.14F);
        this.startQuadSize = scale>1 ? .85F+random.nextFloat()*.20F : .08F+random.nextFloat()*.07F;
        this.endQuadSize = scale>1 ? 3.4F+random.nextFloat()*.7F : .45F+random.nextFloat()*.3F;
        this.quadSize = this.startQuadSize;
        this.lifetime = scale>1 ? 150+this.random.nextInt(51) : 30+this.random.nextInt(22);
        this.gravity = scale > 1 ? -.025F : -.012F;
        this.hasPhysics = true;
        this.friction = 0.95F;
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        if(heavyRocket){this.roll=this.oRoll=random.nextFloat()*(float)(Math.PI*2);this.alpha=.45F;setColor(.92F,.91F,.88F);}
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ExhaustSmokeRenderType.INSTANCE;
    }

    @Override
    protected int getLightColor(float partialTick) {
        if(!heavyRocket)return age<7?FULL_BRIGHT:super.getLightColor(partialTick);
        int light=super.getLightColor(partialTick);
        int ember=(int)(96*Math.max(0,1-(age+partialTick)/8F));
        return (light & 0xFFFF0000)|Math.max(light & 0xFFFF,Math.max(ember,(int)(240*illumination)));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.spriteSet);
            float progress = (float) this.age / (float) this.lifetime;
            this.alpha = .65F*(float)Math.pow(1-progress,1.5);
            float cool=Math.min(1,age/(heavyRocket?12F:9F));
            if(heavyRocket){
                illumination=ExplosionLighting.smokeIllumination(x,y,z);
                setColor(.92F-.15F*cool,.91F-.14F*cool,.88F-.11F*cool);
                float fade=Math.clamp((progress-.35F)/.65F,0F,1F);
                this.alpha=.45F*(1-fade*fade*(3-2*fade));
                float throat=this.startQuadSize*.78F;
                float pinch=Math.min(1F,age/2F);
                float spread=Math.clamp((age-2F)/22F,0F,1F);
                spread=spread*spread*(3F-2F*spread);
                this.quadSize=age<2
                    ?net.minecraft.util.Mth.lerp(pinch,this.startQuadSize,throat)
                    :net.minecraft.util.Mth.lerp(spread,throat,this.endQuadSize);
            }else{
                setColor(1F-.32F*cool,.78F-.1F*cool,.4F+.28F*cool);
                this.quadSize=this.startQuadSize+(this.endQuadSize-this.startQuadSize)*progress;
            }
            this.xd *= 0.955D;
            this.yd *= 0.955D;
            this.zd *= 0.955D;
        }
    }
}
