package com.vestalihy.flame;

import com.vestalihy.client.AimingHandler;
import com.vestalihy.flame.ExplosionLightCurve;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/** One world-space light list feeds both ordinary and DH surface reconstruction. */
@EventBusSubscriber(modid="vestalihy",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class ExplosionLighting {
    private record Pulse(Vec3 position,long start,float strength,double scale) {}
    private record Engine(net.minecraft.world.entity.Entity rocket) {}
    private static final List<Pulse> LIGHTS=new ArrayList<>();
    private static final Map<Integer,Engine> ENGINES=new HashMap<>();
    private static final Map<Integer,Long> STOPPED=new HashMap<>();
    private static Object world;
    private static long smokeCacheTick=Long.MIN_VALUE;
    private static final Map<Long,Float> SMOKE_LIGHT_CACHE=new HashMap<>();

    public static float daylightGain(){
        var level=Minecraft.getInstance().level;
        return level==null?0:level.dimensionType().hasSkyLight()?ExplosionLightCurve.nightFactor(level.getDayTime()):1F;
    }
    public static boolean hasLights(){return !LIGHTS.isEmpty() || !ENGINES.isEmpty();}
    private static void checkWorld(){
        var current=Minecraft.getInstance().level;
        if(world!=current){
            LIGHTS.clear();SMOKE_LIGHT_CACHE.clear();smokeCacheTick=Long.MIN_VALUE;
            ENGINES.clear();STOPPED.clear();
            world=current;VeilLightBuffers.close();BlockLightOcclusion.close();
        }
    }
    /** Вспышка взрыва/детонации: вызывается клиентски из детонаций ракет. */
    public static void spawn(Vec3 pos,float strength,double scale){
        checkWorld();
        if(LIGHTS.size()>=24)LIGHTS.removeFirst();
        LIGHTS.add(new Pulse(pos,System.nanoTime(),strength,scale));
        prepareLights(0);
    }
    public static boolean engineActive(Entity rocket){
        var mc=Minecraft.getInstance();
        return mc.level!=null && mc.level==rocket.level() && mc.level.getEntity(rocket.getId())==rocket
            && !STOPPED.containsKey(rocket.getId())
            && OrdnanceGlow.kind(rocket)>=0 && OrdnanceGlow.gain(rocket)>0;
    }
    public static void stopEngine(int id){
        if(!ENGINES.containsKey(id) && !(Minecraft.getInstance().level!=null && OrdnanceGlow.kind(Minecraft.getInstance().level.getEntity(id))>=0))return;
        STOPPED.put(id,System.nanoTime()+60_000_000_000L);
        ENGINES.remove(id);
    }
    @SubscribeEvent public static void removed(EntityLeaveLevelEvent event){
        if(event.getLevel().isClientSide()){
            var engine=ENGINES.remove(event.getEntity().getId());
            if(engine!=null){
                // Детонация/исчезновение ракеты — короткая яркая вспышка на её позиции.
                Vec3 p=engine.rocket.position();
                LIGHTS.add(new Pulse(p,System.nanoTime(),4,1));
                if(LIGHTS.size()>=24)LIGHTS.removeFirst();
            }
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        checkWorld();var mc=Minecraft.getInstance();if(mc.level==null)return;
        STOPPED.entrySet().removeIf(e->e.getValue()<System.nanoTime());
        for(var entity:mc.level.entitiesForRendering())if(OrdnanceGlow.kind(entity)>=0 && engineActive(entity) && !ENGINES.containsKey(entity.getId())){
            ENGINES.put(entity.getId(),new Engine(entity));
        }
        prepareLights(mc.getTimer().getGameTimeDeltaPartialTick(false));
    }
    public static void prepareLights(float partial){
        checkWorld();var mc=Minecraft.getInstance();if(mc.level==null)return;
        long now=System.nanoTime();
        LIGHTS.removeIf(p->(now-p.start)/1E9>=ExplosionLightCurve.duration(p.strength));
        ENGINES.values().removeIf(e->{
            if(!engineActive(e.rocket))return true;
            return false;
        });
    }
    private static Vec3 enginePosition(Entity rocket,float partial){
        return OrdnanceGlow.position(rocket,partial);
    }
    public record VisibleLight(Vec3 position,float radius,float energy,float red,float green,float blue,float optical,float opticalSize,Vec3 exhaust,float exhaustLength,Vec3 swirl) {}
    public static List<VisibleLight> visibleLights(Vec3 eye,float partial){
        prepareLights(partial);var result=new ArrayList<VisibleLight>();
        // Тепловизор: свет факелов на окружение не распространяется (только видимое пламя).
        float thermal=AimingHandler.isThermalVisionActive()?0F:1F;
        for(var p:LIGHTS){
            double age=(System.nanoTime()-p.start)/1E9;
            float cooling=(float)Math.clamp(age/.65,0,1);
            cooling=cooling*cooling*(3-2*cooling);
            result.add(new VisibleLight(p.position,ExplosionLightCurve.radius(p.strength),ExplosionLightCurve.energy(p.strength,age)*daylightGain(),1F,.88F-.43F*cooling,.48F-.36F*cooling,
                ExplosionLightCurve.flash(p.strength,age)*daylightGain(),(float)Math.clamp((5+Math.sqrt(p.strength)*3)*Math.max(1,p.scale),5,80)*(1+.25F*cooling),Vec3.ZERO,0,Vec3.ZERO));
        }
        for(var e:ENGINES.values()){
            int kind=OrdnanceGlow.kind(e.rocket);
            // Сопла вращаются со спином у крутящихся ракет («Атака» 40°/тик, Инвар-М 40°/тик).
            // TOW-2A и Малютка — фиксированные факелы на боках корпуса (модель не крутится).
            boolean rolls = e.rocket instanceof com.vestalihy.entity.PturEntity ptur && ptur.visualRoll()
                || e.rocket instanceof com.vestalihy.entity.InvarMProjectile
                || e.rocket instanceof com.vestalihy.entity.InvarMMediumProjectile;
            Vec3 axis=e.rocket.getLookAngle();
            Vec3 baseRight=axis.cross(new Vec3(0,1,0));
            if(baseRight.lengthSqr()<1e-5)baseRight=new Vec3(1,0,0).cross(axis);
            baseRight=baseRight.normalize();
            Vec3 baseUp=baseRight.cross(axis).normalize();
            double rollRad=rolls?Math.toRadians((OrdnanceGlow.age(e.rocket)+partial)*40.0):0.0;
            Vec3 rotatedRight=baseRight.scale(Math.cos(rollRad)).add(baseUp.scale(Math.sin(rollRad))).normalize();
            Vec3 rotatedUp=baseUp.scale(Math.cos(rollRad)).subtract(baseRight.scale(Math.sin(rollRad))).normalize();
            // Загиб кончика факела у крутящихся ракет: выхлоп «отстаёт» от вращения,
            // вектор вращается вместе со спином — визуально похоже на ИРЛ-закрутку.
            // Левый факел загибается зеркально (в противоположную сторону).
            // Ракета крутится против часовой — отставание берём по +rotatedUp.
            Vec3 swirl=rolls?rotatedUp.scale(0.16):Vec3.ZERO;
            Vec3 tail=OrdnanceGlow.position(e.rocket,partial);
            float gain=OrdnanceGlow.gain(e.rocket);
            if(kind==5){
                // «Верба» 9М340: ОДИН маршевый факел ровно из хвоста ракеты (без боковых сопел).
                Vec3 exhaustBack=axis.scale(-1.0).normalize();
                addEngineLight(result,tail,exhaustBack.scale(-1),kind,OrdnanceGlow.age(e.rocket)+partial,gain,exhaustBack,Vec3.ZERO,thermal);
            }else{
                Vec3 leftNozzle=tail.add(rotatedRight.scale(0.3));
                Vec3 rightNozzle=tail.subtract(rotatedRight.scale(0.3));
                Vec3 exhaustLeft=axis.scale(-1.0).add(rotatedRight.scale(0.577)).normalize();
                Vec3 exhaustRight=axis.scale(-1.0).subtract(rotatedRight.scale(0.577)).normalize();
                addEngineLight(result,leftNozzle,exhaustLeft.scale(-1),kind,OrdnanceGlow.age(e.rocket)+partial,gain,exhaustLeft,swirl.scale(-1),thermal);
                addEngineLight(result,rightNozzle,exhaustRight.scale(-1),kind,OrdnanceGlow.age(e.rocket)+partial,gain,exhaustRight,swirl,thermal);
            }
            // ИК-маячок вернулся биллбордом в PturGlowRenderer (bloom Veil) —
            // здесь точки маячка больше нет.
        }
        result.sort(Comparator.comparingDouble(l->l.position.distanceToSqr(eye)));
        return result.size()>24?result.subList(0,24):result;
    }
    private static void addEngineLight(List<VisibleLight> result,Vec3 position,Vec3 velocity,int kind,float age,float gain,Vec3 exhaust,Vec3 swirl,float thermal){
        float pulse=ExplosionLightCurve.enginePulse(age)*(kind==2?.85F+.15F*(float)Math.sin(age*1.7):1);
        // Длина выхлопного луча: тяжёлая Малютка длиннее; TOW-2A и «Верба» — как у «Атаки».
        float length=kind==0?2.4F:(kind==1||kind==4||kind==5)?1.2F:1.05F;
        // Оптический факел виден и днём (без daylightGain); свет на земле — только ночью и не в теплаке.
        result.add(new VisibleLight(position,OrdnanceGlow.radius(kind),OrdnanceGlow.energy(kind)*daylightGain()*pulse*gain*thermal,1F,.68F,.24F,.6F*pulse*gain,OrdnanceGlow.size(kind),exhaust,length,swirl));
    }
    public static float smokeIllumination(double x,double y,double z){
        var current=Minecraft.getInstance().level;if(current==null)return 0;
        if(smokeCacheTick!=current.getGameTime()){SMOKE_LIGHT_CACHE.clear();smokeCacheTick=current.getGameTime();}
        int cx=net.minecraft.util.Mth.floor(x/4),cy=net.minecraft.util.Mth.floor(y/4),cz=net.minecraft.util.Mth.floor(z/4);
        long key=net.minecraft.core.BlockPos.asLong(cx,cy,cz);
        Float cached=SMOKE_LIGHT_CACHE.get(key);if(cached!=null)return cached;
        float value=calculateSmokeIllumination(cx*4+2,cy*4+2,cz*4+2);
        if(SMOKE_LIGHT_CACHE.size()<4096)SMOKE_LIGHT_CACHE.put(key,value);
        return value;
    }
    private static float calculateSmokeIllumination(double x,double y,double z){
        float result=particleIllumination(x,y,z),night=daylightGain();
        if(night==0)return result;
        for(var engine:ENGINES.values()){
            float gain=OrdnanceGlow.gain(engine.rocket);
            if(gain<=0)continue;
            double d=engine.rocket.position().distanceToSqr(x,y,z);
            result=Math.max(result,(float)Math.exp(-d/(48*48))*gain*night);
        }
        return Math.clamp(result,0,1);
    }
    public static float particleIllumination(double x,double y,double z){
        float gain=daylightGain();if(gain==0)return 0;
        float result=0;long now=System.nanoTime();
        for(var p:LIGHTS){
            double radius=Math.clamp((5+Math.sqrt(p.strength)*5)*Math.max(1,p.scale),12,128);
            double distance=p.position.distanceToSqr(x,y,z);
            result=Math.max(result,(float)(ExplosionLightCurve.energy(p.strength,(now-p.start)/1E9)*.08*Math.exp(-distance/(radius*radius)))*gain);
        }
        return Math.clamp(result,0,1);
    }
    private ExplosionLighting(){}
}
