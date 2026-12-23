package com.vestalihy.entity;

import com.vestalihy.compat.SableClipHelper;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.registry.ModEntities;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Ракета 9М340 ЗР «Верба»: пуск с рук игрока, самонаведение на захваченную
 * Sable-конструкцию. Скорость 200 м/с (10 блоков/тик), маршевый факел — одна
 * струя из хвоста (kind 5 в OrdnanceGlow/ExplosionLighting). Рендер — GeckoLib.
 */
public class VerbaRocketEntity
        extends Entity
        implements GeoEntity {
    /** 200 м/с = 10 блоков за тик. */
    public static final double MAX_SPEED = 10.0;
    /** Рост скорости за тик (разгон с 1.6 до 10.0 за ~10 тиков, как у ИРЛ-старта). */
    public static final double ACCELERATION = 0.9;
    /** Начальная скорость пуска с рук, блоков/тик. */
    public static final double INITIAL_SPEED = 1.6;
    /** Время жизни: 300 тиков * 10 бл/тик = 3000 м. */
    private static final int LIFETIME_TICKS = 300;
    /** Радиовзрыватель: детонация при подлёте к захваченной точке ближе этого (блоков). */
    private static final double PROX_FUSE = 2.0;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    /** UUID Sable-субуровня, на который ведём (цель захвата). */
    @Nullable
    private UUID targetSubLevelId = null;
    /** Захваченная точка в ЛОКАЛЬНЫХ координатах корабля — ведём её, пока летим. */
    @Nullable
    private Vec3 targetLocalPos = null;
    /** Оценка скорости цели (мировых блоков/тик) для упреждения. */
    private Vec3 targetVelocity = Vec3.ZERO;
    @Nullable
    private Vec3 lastTargetWorldPos = null;
    @Nullable
    private ChunkPos lastLoadedChunk = null;
    @Nullable
    private ChunkPos lastAheadChunk = null;

    public VerbaRocketEntity(EntityType<? extends VerbaRocketEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setTarget(@Nullable UUID subLevelId, @Nullable Vec3 localPos) {
        this.targetSubLevelId = subLevelId;
        this.targetLocalPos = localPos;
    }

    /** Ракета видна на любом расстоянии (клиентский трекинг 512 чанков). */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("TargetSubLevel")) {
            this.targetSubLevelId = tag.getUUID("TargetSubLevel");
        }
        if (tag.contains("TargetLocalX")) {
            this.targetLocalPos = new Vec3(tag.getDouble("TargetLocalX"), tag.getDouble("TargetLocalY"), tag.getDouble("TargetLocalZ"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.targetSubLevelId != null) {
            tag.putUUID("TargetSubLevel", this.targetSubLevelId);
        }
        if (this.targetLocalPos != null) {
            tag.putDouble("TargetLocalX", this.targetLocalPos.x);
            tag.putDouble("TargetLocalY", this.targetLocalPos.y);
            tag.putDouble("TargetLocalZ", this.targetLocalPos.z);
        }
    }

    @Override
    public void tick() {
        // Ракета живёт в мировых координатах — отвязываемся от трекинга Sable.
        SableHelper.detachEntityFromSubLevel(this);
        super.tick();
        Vec3 pos = this.position();
        Vec3 vel = this.getDeltaMovement();

        if (!this.level().isClientSide) {
            if (this.level() instanceof ServerLevel serverLevel) {
                Vec3 aheadPos = pos.add(vel.scale(4.0));
                ChunkPos currentChunk = new ChunkPos(this.blockPosition());
                ChunkPos aheadChunk = new ChunkPos(net.minecraft.core.BlockPos.containing(aheadPos));
                if (this.lastLoadedChunk == null || !currentChunk.equals(this.lastLoadedChunk)
                        || !aheadChunk.equals(this.lastAheadChunk) || this.tickCount % 20 == 0) {
                    serverLevel.getChunkSource().addRegionTicket(TicketType.PORTAL, currentChunk, 2, this.blockPosition());
                    if (!aheadChunk.equals(currentChunk)) {
                        serverLevel.getChunkSource().addRegionTicket(TicketType.PORTAL, aheadChunk, 2, net.minecraft.core.BlockPos.containing(aheadPos));
                    }
                    this.lastLoadedChunk = currentChunk;
                    this.lastAheadChunk = aheadChunk;
                }
            }

            if (this.tickCount > LIFETIME_TICKS) {
                this.detonate(pos);
                return;
            }
            this.guideMissile();
            vel = this.getDeltaMovement();
            Vec3 nextPos = pos.add(vel);

            // Радиовзрыватель: детонация при подлёте к захваченной точке ближе 2 блоков.
            // Проверяем дистанцию от точки цели до ВСЕГО шага полёта (отрезок pos->nextPos),
            // иначе на 5 бл/тик сферу радиуса 2 можно перескочить за тик.
            Vec3 targetPos = this.currentTargetWorldPos();
            if (targetPos != null) {
                Vec3 closest = closestPointOnSegment(pos, nextPos, targetPos);
                if (closest.distanceToSqr(targetPos) <= PROX_FUSE * PROX_FUSE) {
                    this.detonate(closest);
                    return;
                }
            }

            BlockHitResult hitResult = this.clipNextStep(pos, nextPos);
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.detonate(hitResult.getLocation());
                return;
            }
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this.level(), this, pos, nextPos,
                    this.getBoundingBox().expandTowards(vel).inflate(1.0), this::canHitEntity);
            if (entityHit != null) {
                this.detonate(entityHit.getLocation());
                return;
            }
            if (this.isInWater()) {
                this.detonate(pos);
                return;
            }
        } else {
            double speed = vel.length();
            if (speed < 0.001) {
                vel = this.getLookAngle().scale(INITIAL_SPEED);
            } else if (speed < MAX_SPEED) {
                speed = Math.min(MAX_SPEED, speed + ACCELERATION);
                vel = vel.normalize().scale(speed);
            }
            this.setDeltaMovement(vel);
            // Непрерывный дымовой след: campfire-дым спавнится КАЖДЫЙ тик по всему
            // отрезку пути, чтобы след шёл сплошной полосой.
            // Отрезок считаем от скорости (xo уже обновлён baseTick'ом на текущую позицию).
            double stepLen = vel.length();
            if (stepLen > 0.01) {
                Vec3 back = vel.normalize();
                int count = (int) Math.min(8, Math.max(2, Math.ceil(stepLen / 0.4)));
                for (int i = 0; i < count; i++) {
                    // 12% отрезка у сопла не заполняем — там факел, дым начинается чуть позади.
                    double t = 0.12 + (i + this.random.nextDouble()) * 0.88 / count;
                    Vec3 p = pos.subtract(back.scale(t * stepLen)).add(
                            (this.random.nextDouble() - 0.5) * 0.1,
                            (this.random.nextDouble() - 0.5) * 0.1,
                            (this.random.nextDouble() - 0.5) * 0.1);
                    this.level().addParticle(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            p.x, p.y, p.z,
                            back.x * 0.05 + (this.random.nextDouble() - 0.5) * 0.02,
                            0.01,
                            back.z * 0.05 + (this.random.nextDouble() - 0.5) * 0.02);
                }
            }
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setPos(this.getX(), this.getY(), this.getZ());
    }

    /** Самонаведение с упреждением: ведём захваченную точку корабля через позу субуровня,
     * целится не в текущее положение цели, а в точку встречи с учётом её скорости. */
    private void guideMissile() {
        Vec3 vel = this.getDeltaMovement();
        double speed = vel.length();
        if (speed < MAX_SPEED) {
            speed = Math.min(MAX_SPEED, speed + ACCELERATION);
        }
        Vec3 targetPos = this.currentTargetWorldPos();
        Vec3 newDir;
        if (targetPos != null) {
            // Оценка скорости цели (блоков/тик): по перемещению захваченной точки за тик,
            // со сглаживанием от дрожания позы субуровня.
            if (this.lastTargetWorldPos != null) {
                Vec3 instant = targetPos.subtract(this.lastTargetWorldPos);
                this.targetVelocity = this.targetVelocity.scale(0.6).add(instant.scale(0.4));
            }
            this.lastTargetWorldPos = targetPos;

            // Упреждение: летим в точку встречи — цель за время подлёта сместится.
            double dist = this.position().distanceTo(targetPos);
            double leadTicks = Math.min(40.0, dist / Math.max(speed, 0.5));
            Vec3 aimPos = targetPos.add(this.targetVelocity.scale(leadTicks));

            Vec3 desiredDir = aimPos.subtract(this.position()).normalize();
            Vec3 currentDir = vel.lengthSqr() > 0.001 ? vel.normalize() : this.getLookAngle();
            double steerFactor = 0.2;
            newDir = currentDir.scale(1.0 - steerFactor).add(desiredDir.scale(steerFactor)).normalize();
        } else {
            newDir = vel.lengthSqr() > 0.001 ? vel.normalize() : this.getLookAngle();
        }
        this.setDeltaMovement(newDir.scale(speed));
        this.updateRotationFromDir(newDir);
    }

    /** Ближайшая к point точка на отрезке a-b. */
    private static Vec3 closestPointOnSegment(Vec3 a, Vec3 b, Vec3 point) {
        Vec3 ab = b.subtract(a);
        double lenSqr = ab.lengthSqr();
        if (lenSqr < 1.0E-7) {
            return a;
        }
        double t = Mth.clamp(point.subtract(a).dot(ab) / lenSqr, 0.0, 1.0);
        return a.add(ab.scale(t));
    }

    /** Мировая позиция захваченной точки (текущая — корабль может лететь/крутиться). */
    @Nullable
    private Vec3 currentTargetWorldPos() {
        if (this.targetSubLevelId == null || this.targetLocalPos == null) {
            return null;
        }
        if (!SableHelper.isAvailable()) {
            return null;
        }
        SubLevel subLevel = SableHelper.getSubLevelById(this.level(), this.targetSubLevelId);
        if (subLevel == null) {
            return null;
        }
        return SableHelper.sublevelToWorld(subLevel, this.targetLocalPos);
    }

    private BlockHitResult clipNextStep(Vec3 pos, Vec3 nextPos) {
        if (SableHelper.isAvailable()) {
            return SableClipHelper.multiFrameClip(this.level(), pos, nextPos, false);
        }
        return this.level().clip(new ClipContext(pos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    }

    private boolean canHitEntity(Entity entity) {
        if (entity.isSpectator() || !entity.isAlive() || !entity.isPickable() || entity == this) {
            return false;
        }
        // Первые 5 тиков не задеваем стрелка и его снаряжение.
        return this.tickCount >= 5;
    }

    private void updateRotationFromDir(Vec3 dir) {
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) Math.toDegrees(Math.atan2(-dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)));
        this.setYRot(Mth.wrapDegrees(yaw));
        this.setXRot(Mth.wrapDegrees(pitch));
    }

    private void detonate(Vec3 hitPos) {
        if (this.level().isClientSide) {
            return;
        }
        FlakExplosion explosion = new FlakExplosion(this.level(), this, null,
                hitPos.x, hitPos.y, hitPos.z, 2.5f, 2.5f, Explosion.BlockInteraction.DESTROY);
        CreateBigCannons.handleCustomExplosion(this.level(), explosion);
        Vec3 oldDelta = this.getDeltaMovement().normalize().scale(MAX_SPEED);
        CBCProjectileBurst.spawnConeBurst(this.level(), (EntityType) ((EntityType) ModEntities.PTUR_JET.get()), hitPos, oldDelta, 70, 0.01);
        this.discard();
    }

    // ---------- GeckoLib ----------

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Статичная модель — анимаций нет.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
