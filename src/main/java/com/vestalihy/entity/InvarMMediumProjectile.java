package com.vestalihy.entity;

import com.vestalihy.item.PhotoreceiverItem;
import com.vestalihy.item.InvarMRoundItem;
import com.vestalihy.mixin.AccessorMediumcannonFuzedProjectile;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonFuzedProjectile;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.config.MediumcannonProjectilePropertiesComponent;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.heap.HEAPMediumcannonProjectileProperties;
import riftyboi.cbcmodernwarfare.index.CBCModernWarfareMunitionPropertiesHandlers;

/**
 * 9М119М1 «Инвар-М» для Medium Cannon (CBC MW).
 * Физика полёта та же, что у ствольного варианта: спин, наведение по линии
 * визирования привязанного прицела, боковые сопла. Детонация — при контакте
 * (Фотоприёмник из FUZE-компонента патрона).
 */
public class InvarMMediumProjectile extends MediumcannonFuzedProjectile {
    /** Скорость управляемого полёта — 70 блоков/сек (3.5 бл/тик). Маршевый двигатель — через 0.5 секунды после вылета. */
    public static final double FLIGHT_SPEED = 3.5;
    /** Скорость кумулятивной струи при детонации — НЕ зависит от скорости снаряда. */
    public static final double JET_SPEED = 5.0;
    public static final double STEER_FACTOR = 0.12;
    public static final int SUSTAINER_START_TICK = 10;
    /** Тиков на плавный выход на маршевую скорость (раскрутка двигателя). */
    private static final int SPOOL_UP_TICKS = 5;
    public static final float SPIN_DEG_PER_TICK = 24.0f;

    private float spinAngle = 0.0f;
    @Nullable
    private BlockPos scopePos = null;
    /** Направление выстрела — фиксируется на 1-м тике, не зависит от падения. */
    @Nullable
    private Vec3 launchDir = null;
    /** Текущее управляемое направление (результат прошлого руления) — база для следующего. */
    @Nullable
    private Vec3 guidedDir = null;

    public InvarMMediumProjectile(EntityType<? extends InvarMMediumProjectile> type, Level level) {
        super(type, level);
    }

    public float getSpinAngle() {
        return this.spinAngle;
    }

    @Override
    public void tick() {
        // Наведение — ТОЛЬКО на сервере (см. комментарий в InvarMProjectile.tick):
        // клиентский launchDir расходится с серверным, RPL precise_motion дёргает
        // позицию — визуальная «орбита». Серверная скорость приходит клиенту каждый тик.
        // flying=false — снаряд застрял (squib/inGround): не рулим и не рисуем сопла.
        boolean client = this.level().isClientSide;
        boolean flying = this.getDeltaMovement().lengthSqr() > 0.01;
        if (!client) {
            if (this.tickCount == 1) {
                Vec3 d = this.getDeltaMovement();
                this.launchDir = d.lengthSqr() > 1.0E-6 ? d.normalize() : this.getLookAngle().normalize();
                // Как у тубусных ПТУР: ведётся только последний выпущенный снаряд.
                if (this.scopePos == null) {
                    ItemStack fuze = ((AccessorMediumcannonFuzedProjectile) (Object) this).vestalihy$getFuze();
                    if (fuze.getItem() instanceof PhotoreceiverItem) {
                        this.scopePos = PhotoreceiverItem.getScopePos(fuze);
                    }
                    if (this.scopePos != null) {
                        InvarMGuidance.claimActiveMissile(this.level(), this.scopePos, this.getUUID());
                    }
                }
            }
            if (this.tickCount > SUSTAINER_START_TICK && flying) {
                this.applyGuidance();
            }
        }
        // Реактивные струи по бокам рендерятся биллбордами через PturGlowRenderer
        // (ThermalShaders/пост-свет) — старые flame-частицы убраны.
        // Дымный след: частица у сопла, направление — выхлоп, вдоль пути за тик.
        if (client && flying && this.tickCount > SUSTAINER_START_TICK) {
            Vec3 vel = this.getDeltaMovement();
            Vec3 exhaust = vel.normalize().scale(-1);
            Vec3 nozzle = this.position().add(exhaust.scale(0.45));
            this.level().addParticle(com.vestalihy.registry.ModParticleTypes.VIHR_THRUSTER_SMOKE.get(),
                    nozzle.x, nozzle.y, nozzle.z, exhaust.x * 0.1, exhaust.y * 0.1 + 0.01, exhaust.z * 0.1);
        }
        super.tick();
        this.spinAngle = (this.spinAngle + SPIN_DEG_PER_TICK) % 360.0f;
        this.updateRotationFromVelocity();
    }

    /** Постоянная скорость + корректировка к линии визирования прицела. Только сервер. */
    private void applyGuidance() {
        if (this.scopePos == null) {
            ItemStack fuze = ((AccessorMediumcannonFuzedProjectile) (Object) this).vestalihy$getFuze();
            if (fuze.getItem() instanceof PhotoreceiverItem) {
                this.scopePos = PhotoreceiverItem.getScopePos(fuze);
            }
        }
        // Первый управляемый тик: рулим от ФАКТИЧЕСКОГО направления полёта (баллистика
        // за 10 тиков чуть уронила снаряд), а не от замороженного launchDir — без
        // телепорта направления в момент включения маршевых.
        Vec3 currentDir;
        if (this.guidedDir != null) {
            currentDir = this.guidedDir;
        } else {
            Vec3 vel = this.getDeltaMovement();
            currentDir = vel.lengthSqr() > 1.0E-6 ? vel.normalize()
                    : (this.launchDir != null ? this.launchDir : this.getLookAngle().normalize());
        }
        // Ведётся только последний выпущенный снаряд (как у тубусных ПТУР).
        boolean active = this.scopePos != null && InvarMGuidance.isActiveMissile(this.level(), this.scopePos, this.getUUID());
        Vec3 steered = active
                ? InvarMGuidance.steerToScopeLine(this.level(), this.scopePos, this.position(), currentDir, STEER_FACTOR)
                : null;
        Vec3 dir = steered != null ? steered : currentDir;
        this.guidedDir = dir;
        // Маршевый двигатель выходит на тягу плавно (SPOOL_UP_TICKS): без рывка скорости
        // в первый управляемый тик.
        int guidedTicks = this.tickCount - SUSTAINER_START_TICK;
        double blend = Math.min(1.0, guidedTicks / (double) SPOOL_UP_TICKS);
        double currentSpeed = this.getDeltaMovement().length();
        double speed = currentSpeed + (FLIGHT_SPEED - currentSpeed) * blend;
        this.setDeltaMovement(dir.scale(speed));
    }

    private void updateRotationFromVelocity() {
        Vec3 dir = this.getDeltaMovement();
        if (dir.lengthSqr() > 1.0E-6) {
            Vec3 n = dir.normalize();
            float yaw = (float) Math.toDegrees(Math.atan2(-n.x, n.z));
            float pitch = (float) Math.toDegrees(Math.atan2(-n.y, Math.sqrt(n.x * n.x + n.z * n.z)));
            this.setYRot(yaw);
            this.setXRot(pitch);
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        // Скорость вылета = маршевой (FLIGHT_SPEED): пушка не разгоняет снаряд выше
        // маршевой скорости. Направление и разброс — от ствола.
        super.shoot(x, y, z, (float) FLIGHT_SPEED, inaccuracy);
    }

    @Override
    protected void detonate(Position position) {
        // Взрыв и кумулятивная струя — идентичны ПТУР 9М120 «Атака» (PturEntity.detonate).
        Vec3 jetDir = this.getDeltaMovement().normalize().scale(JET_SPEED);
        FlakExplosion explosion = new FlakExplosion(this.level(), this, null, position.x(), position.y(), position.z(),
                2.5f, 2.5f, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY);
        CreateBigCannons.handleCustomExplosion(this.level(), explosion);
        CBCProjectileBurst.spawnConeBurst(this.level(), com.vestalihy.registry.ModEntities.PTUR_JET.get(), this.position(), jetDir, 70, 0.01);
    }

    /** Видимость на любом расстоянии — свечение-маячок должно быть видно всегда. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(com.vestalihy.registry.ModItems.INVAR_M_MEDIUM_ROUND.get());
    }

    /** Кумулятив гаснет об ДЗ (как у ПТУР «Атака»/TOW): Kontakt-1 потребляет слот,
     *  ERA подрывается (KEEP) — снаряд удаляется БЕЗ взрыва и без кумулятивной струи. */
    @Override
    protected AbstractCannonProjectile.ImpactResult calculateBlockPenetration(rbasamoyai.createbigcannons.munitions.ProjectileContext ctx, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.phys.BlockHitResult blockHitResult) {
        if (!this.level().isClientSide && absorbOnEra(state, blockHitResult)) {
            return new AbstractCannonProjectile.ImpactResult(AbstractCannonProjectile.ImpactResult.KinematicOutcome.STOP, true);
        }
        return super.calculateBlockPenetration(ctx, state, blockHitResult);
    }

    private boolean absorbOnEra(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.phys.BlockHitResult blockHitResult) {
        if (state == null) {
            return false;
        }
        Level level = this.level();
        BlockPos pos = blockHitResult.getBlockPos();
        if (com.vestalihy.compat.SableClipHelper.isKontaktBlock(state)) {
            if (com.vestalihy.compat.SableClipHelper.hasActiveKontaktSlot(state)) {
                com.vestalihy.compat.SableClipHelper.consumeKontaktSlot(level, pos, state);
                return true;
            }
            return false;
        }
        if (com.vestalihy.compat.SableClipHelper.isEraBlock(state)) {
            com.vestalihy.compat.SableClipHelper.detonateEraBlock(level, pos, state, blockHitResult.getLocation());
            return true;
        }
        return false;
    }

    @Nonnull
    public EntityDamagePropertiesComponent getDamageProperties() {
        return this.getAllProperties().damage();
    }

    @Nonnull
    protected BallisticPropertiesComponent getBallisticProperties() {
        return this.getAllProperties().ballistics();
    }

    protected HEAPMediumcannonProjectileProperties getAllProperties() {
        return CBCModernWarfareMunitionPropertiesHandlers.HEAP_MEDIUMCANNON.getPropertiesOf(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }
}
