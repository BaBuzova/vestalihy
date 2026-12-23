package com.vestalihy.flame;

import com.vestalihy.entity.InvarMMediumProjectile;
import com.vestalihy.entity.InvarMProjectile;
import com.vestalihy.entity.MalytkaEntity;
import com.vestalihy.entity.PturEntity;
import com.vestalihy.entity.TowEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Параметры свечения выхлопа для наших ракет (адаптация CTAW OrdnanceGlow).
 * kinds: 0 = Малютка (тяжёлая), 1 = «Атака», 3 = Инвар-М, 4 = TOW-2A (факелы как у «Атаки»),
 * 5 = ракета 9М340 «Верба» (одна струя ровно из хвоста).
 */
public final class OrdnanceGlow {
    public static int kind(Entity e){
        return e instanceof TowEntity ? 4
             : e instanceof MalytkaEntity ? 0
             : e instanceof PturEntity ? 1
             : e instanceof InvarMProjectile ? 3
             : e instanceof InvarMMediumProjectile ? 3
             : e instanceof com.vestalihy.entity.VerbaRocketEntity ? 5
             : -1;
    }
    public static int age(Entity e){ return e.tickCount; }
    public static float gain(Entity e){
        if(!e.isAlive() || e.isRemoved())return 0;
        if(e.getDeltaMovement().lengthSqr()<.01)return 0;
        // Инвар-М: свет только после включения маршевого двигателя (10 тик).
        if((e instanceof InvarMProjectile || e instanceof InvarMMediumProjectile) && e.tickCount <= 10)return 0;
        return 1;
    }
    public static Vec3 position(Entity e,float partial){
        double tail=(kind(e)==0||kind(e)==4)?1.8:kind(e)==5?1.4:0.9;
        return e.getPosition(partial).add(exhaust(e,partial).scale(tail));
    }
    public static Vec3 exhaust(Entity e,float partial){
        Vec3 direction=e.getDeltaMovement().normalize();
        return direction.scale(-1);
    }
    public static float size(int kind){return kind==0?3.4F:kind==5?1.4F:(kind==1||kind==4)?1.4F:2.4F;}
    public static float energy(int kind){return kind==0?14:kind==5?4:(kind==1||kind==4)?4:10;}
    public static float radius(int kind){return kind==0?120:kind==5?60:(kind==1||kind==4)?60:100;}
    private OrdnanceGlow(){}
}
