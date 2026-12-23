package com.vestalihy.entity;

import com.vestalihy.item.PhotoreceiverItem;
import com.vestalihy.compat.SableClipHelper;
import com.vestalihy.mixin.AccessorFuzedBigCannonProjectile;
import com.vestalihy.registry.ModBlocks;
import com.vestalihy.registry.ModEntities;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCCfgMunitions;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.ProjectileContext;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonCommonShellProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonFuzePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonProjectilePropertiesComponent;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;

/**
 * Ствольный ПТУР 9М119М1 «Инвар-М» (блоковый снаряд CBC).
 *
 * Полёт имитирует реальный 9М119М1: вылет с вращением (спин вокруг продольной оси),
 * постоянная коррекция траектории по линии визирования привязанного прицела
 * (через Фотоприёмник), боковые управляющие сопла (частицы по бокам, меньше,
 * чем у 9М120 «Атака»).
 */
public class InvarMProjectile extends FuzedBigCannonProjectile {
    /** Постоянная скорость управляемого полёта — 70 блоков/сек (3.5 бл/тик). */
    public static final double FLIGHT_SPEED = 3.5;
    /** Скорость кумулятивной струи при детонации — НЕ зависит от скорости снаряда. */
    public static final double JET_SPEED = 5.0;
    /** Сила корректировки направления к линии визирования — как у «Атаки» (steerFactor 0.12). */
    public static final double STEER_FACTOR = 0.12;
    /** Маршевый двигатель включается через 0.5 секунды (10 тиков) после вылета. */
    public static final int SUSTAINER_START_TICK = 10;
    /** Тиков на плавный выход на маршевую скорость (раскрутка двигателя). */
    private static final int SPOOL_UP_TICKS = 5;
    /** Скорость вращения вокруг продольной оси (градусов/тик). */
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

    public InvarMProjectile(EntityType<? extends InvarMProjectile> type, Level level) {
        super(type, level);
    }

    /** Позиция привязанного прицела из Фотоприёмника-фьюза. */
    @Nullable
    public BlockPos getScopePos() {
        return this.scopePos;
    }

    public float getSpinAngle() {
        return this.spinAngle;
    }

    @Override
    public void tick() {
        // Наведение — ТОЛЬКО на сервере. Клиенту рулить нельзя: его launchDir на 1-м тике
        // отличается от серверного (скорость ещё не пришла), и клиент вечно летит по чуть
        // другому направлению — пакеты RPL precise_motion дёргают позицию туда-сюда
        // (визуальная «орбита»). RPL присылает серверную скорость каждый тик, поэтому
        // клиентская физика и так повторяет серверную 1-в-1.
        // flying=false — снаряд застрял (squib/inGround, скорость сброшена CBC): не рулим
        // и не рисуем сопла, иначе получается «кольцо огня» на одной точке.
        boolean client = this.level().isClientSide;
        boolean flying = this.getDeltaMovement().lengthSqr() > 0.01;
        if (!client) {
            if (this.tickCount == 1) {
                Vec3 d = this.getDeltaMovement();
                this.launchDir = d.lengthSqr() > 1.0E-6 ? d.normalize() : this.getLookAngle().normalize();
                // Как у тубусных ПТУР: снаряд при пуске перехватывает наведение прицела —
                // ведётся только последний выпущенный, прошлые летят по последней траектории.
                if (this.scopePos == null) {
                    ItemStack fuze = this.getFuzeStack();
                    if (fuze.getItem() instanceof PhotoreceiverItem) {
                        this.scopePos = PhotoreceiverItem.getScopePos(fuze);
                    }
                    if (this.scopePos != null) {
                        InvarMGuidance.claimActiveMissile(this.level(), this.scopePos, this.getUUID());
                    }
                }
            }
            // До 10-го тика — стартовая (баллистическая) фаза: снаряд летит как выстрелен.
            // С 11-го тика — маршевый двигатель: постоянная скорость, полёт по линии прицела.
            if (this.tickCount > SUSTAINER_START_TICK && flying) {
                this.applyGuidance();
            }
        }
        // Реактивные струи по бокам рендерятся биллбордами через PturGlowRenderer
        // (ThermalShaders/пост-свет) — старые flame-частицы убраны.
        // Дымный след: клиент, частица у сопла с направлением выхлопа.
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
            ItemStack fuze = this.getFuzeStack();
            if (fuze.getItem() instanceof PhotoreceiverItem) {
                this.scopePos = PhotoreceiverItem.getScopePos(fuze);
            }
        }
        // Первый управляемый тик: рулим от ФАКТИЧЕСКОГО направления полёта (баллистика
        // за 10 тиков чуть уронила снаряд), а не от замороженного launchDir — иначе
        // в момент включения маршевых направление телепортом прыгает обратно к стволу
        // и это выглядит как «корректировка до маршевых».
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
        // Маршевый двигатель выходит на тягу плавно (SPOOL_UP_TICKS): скорость плавно
        // идёт от баллистической к маршевой, без рывка в первый управляемый тик.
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

    private ItemStack getFuzeStack() {
        // fuze приватный у CBC — читаем через accessor-миксин.
        return ((AccessorFuzedBigCannonProjectile) (Object) this).vestalihy$getFuze();
    }

    @Override
    protected void detonate(Position position) {
        // Взрыв и кумулятивная струя — идентичны ПТУР 9М120 «Атака» (PturEntity.detonate):
        // FlakExplosion 2.5/2.5 + сноп 70 струй (spread 0.01) из PTUR_JET.
        Vec3 jetDir = this.getDeltaMovement().normalize().scale(JET_SPEED);
        FlakExplosion explosion = new FlakExplosion(this.level(), this, null, position.x(), position.y(), position.z(),
                2.5f, 2.5f, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY);
        CreateBigCannons.handleCustomExplosion(this.level(), explosion);
        CBCProjectileBurst.spawnConeBurst(this.level(), ModEntities.PTUR_JET.get(), this.position(), jetDir, 70, 0.01);
    }
    /** Кумулятив гаснет об ДЗ (как у ПТУР «Атака»/TOW): Kontakt-1 потребляет слот,
     *  ERA подрывается (KEEP) — снаряд удаляется БЕЗ взрыва и без кумулятивной струи.
     *  ДЗ не пробивается кинетикой, в отличие от обычной брони. */
    @Override
    protected AbstractCannonProjectile.ImpactResult calculateBlockPenetration(ProjectileContext ctx, BlockState state, net.minecraft.world.phys.BlockHitResult blockHitResult) {
        if (!this.level().isClientSide && absorbOnEra(state, blockHitResult)) {
            return new AbstractCannonProjectile.ImpactResult(AbstractCannonProjectile.ImpactResult.KinematicOutcome.STOP, true);
        }
        return super.calculateBlockPenetration(ctx, state, blockHitResult);
    }

    private boolean absorbOnEra(BlockState state, net.minecraft.world.phys.BlockHitResult blockHitResult) {
        if (state == null) {
            return false;
        }
        Level level = this.level();
        BlockPos pos = blockHitResult.getBlockPos();
        if (SableClipHelper.isKontaktBlock(state)) {
            if (SableClipHelper.hasActiveKontaktSlot(state)) {
                SableClipHelper.consumeKontaktSlot(level, pos, state);
                return true;
            }
            return false;
        }
        if (SableClipHelper.isEraBlock(state)) {
            SableClipHelper.detonateEraBlock(level, pos, state, blockHitResult.getLocation());
            return true;
        }
        return false;
    }

    @Override
    public BlockState getRenderedBlockState() {
        return ModBlocks.INVAR_M_SHELL.get().defaultBlockState();
    }

    @Nonnull
    @Override
    protected BigCannonFuzePropertiesComponent getFuzeProperties() {
        return this.getAllProperties().fuze();
    }

    @Nonnull
    @Override
    protected BigCannonProjectilePropertiesComponent getBigCannonProjectileProperties() {
        return this.getAllProperties().bigCannonProperties();
    }

    @Nonnull
    @Override
    public EntityDamagePropertiesComponent getDamageProperties() {
        return this.getAllProperties().damage();
    }

    @Nonnull
    @Override
    protected BallisticPropertiesComponent getBallisticProperties() {
        return this.getAllProperties().ballistics();
    }

    protected BigCannonCommonShellProperties getAllProperties() {
        return CBCMunitionPropertiesHandlers.COMMON_SHELL_BIG_CANNON_PROJECTILE.getPropertiesOf(this);
    }

    /** Видимость на любом расстоянии — свечение-маячок должно быть видно всегда. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.spinAngle = 0.0f;
        tag.putFloat("InvarSpin", this.spinAngle);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.spinAngle = tag.getFloat("InvarSpin");
    }
}
