package com.vestalihy.entity;

import com.mojang.logging.LogUtils;
import com.vestalihy.compat.SableClipHelper;
import com.vestalihy.compat.SableHelper;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.base.PartialBlockDamageManager;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorPropertiesHandler;
import rbasamoyai.createbigcannons.index.CBCDamageTypes;
import rbasamoyai.createbigcannons.munitions.CannonDamageSource;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.fragment_burst.ProjectileBurstProperties;
import rbasamoyai.ritchiesprojectilelib.projectile_burst.ProjectileBurst;
import riftyboi.cbcmodernwarfare.munitions.big_cannon.heap_shell.HEAPBurst;

/**
 * Кумулятивная струя ПТУР. Наследуется от HEAPBurst (система кумулятива CBC Modern
 * Warfare), чтобы работать со всей их экосистемой: ДЗ (ERA) гасит струю через
 * state.onProjectileHit -> projectile instanceof HEAPBurst, как у штатного HEAP-снаряда.
 */
public class PturJetEntity
extends HEAPBurst {
    /** Бюджет пробития: суммарное число блоков, которое струя может выжечь за жизнь (как раньше: 4). */
    private static final int JET_PENETRATION_BLOCKS = 4;
    /** Насколько продвинуть под-снаряд за выжженный блок, чтобы он не пере-хитнул его же. */
    private static final double CONTINUE_STEP = 0.2;
    private int penetrationLeft = JET_PENETRATION_BLOCKS;
    /** Выжженные за текущий тик блоки: 70 под-снарядов бьют в одну стену — блок считается один раз. */
    private final Set<BlockPos> voidedThisTick = new HashSet<>();
    /** Продолжения под-снарядов: добавляются после итерации Ritchie (иначе CME на модификацию списка). */
    private final List<double[]> pendingContinuations = new ArrayList<>();
    /** Временная диагностика: лимит подробных логов клипа/попаданий на одну струю. */
    private int clipTraceBudget = 40;
    private int hitTraceBudget = 60;
    /** Реальное место последнего попадания (уровень плота + локальный pos), из clipAndDamage. */
    private SableClipHelper.BlockRef pendingBlockRef = null;

    public PturJetEntity(EntityType<? extends PturJetEntity> entityType, Level level) {
        super(entityType, level);
    }

    protected DamageSource getDamageSource() {
        return new CannonDamageSource((Holder)CannonDamageSource.getDamageRegistry((Level)this.level()).getHolderOrThrow(CBCDamageTypes.MOLTEN_METAL), true);
    }

    @Nullable
    public ParticleOptions getTrailParticle() {
        return ParticleTypes.SMALL_FLAME;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            this.voidedThisTick.clear();
        }
        super.tick();
        // Продолжения добавляем строго после итерации Ritchie по под-снарядам,
        // иначе модификация списка во время итерации даёт ConcurrentModificationException.
        if (!this.level().isClientSide && this.isAlive() && !this.pendingContinuations.isEmpty()) {
            for (double[] c : this.pendingContinuations) {
                this.addSubProjectile(c[0], c[1], c[2], c[3], c[4], c[5]);
            }
            this.pendingContinuations.clear();
            this.syncAllDataToServer();
        }
    }

    /**
     * Собственный клип струи: штатный Ritchie-клип идёт через Sable-оврайт, который
     * возвращает попадания по саблевелам в локальных координатах и строит гибридные
     * лучи на границах. Здесь — многорамочный клип (мир + саблевелы, результат всегда
     * в мировых координатах) + штатный поиск энтити по мировому сегменту.
     */
    @Override
    protected HitResult clipAndDamage(SubProjectile info) {
        Vec3 vel = new Vec3(info.velocity()[0], info.velocity()[1], info.velocity()[2]);
        Vec3 start = new Vec3(info.displacement()[0] + this.getX(), info.displacement()[1] + this.getY(), info.displacement()[2] + this.getZ());
        Vec3 end = start.add(vel);
        double halfHeight = this.getSubProjectileHeight() / 2.0;
        double halfWidth = this.getSubProjectileWidth() / 2.0;
        BlockHitResult blockHit;
        if (SableHelper.isAvailable()) {
            SableClipHelper.ClipResult clipResult = SableClipHelper.multiFrameClipDetailed(this.level(), start, end, this.clipTraceBudget-- > 0);
            blockHit = clipResult.hit();
            this.pendingBlockRef = clipResult.ref();
        } else {
            blockHit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            this.pendingBlockRef = null;
        }
        if (this.clipTraceBudget >= 0) {
        }
        Vec3 endLimited = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : end;
        AABB aabb = new AABB(start.x - halfWidth, start.y - halfHeight, start.z - halfWidth, start.x + halfWidth, start.y + halfHeight, start.z + halfWidth);
        EntityHitResult hitResult2 = ProjectileUtil.getEntityHitResult((Level)this.level(), (Entity)this, start, endLimited, (AABB)aabb.expandTowards(vel).inflate(1.0), this::canHitEntity, (float)((float)halfWidth));
        return hitResult2 != null ? hitResult2 : blockHit;
    }

    protected void onSubProjectileHitBlock(BlockHitResult result, ProjectileBurst.SubProjectile subProjectile) {
        if (this.isRemoved()) {
            return;
        }
        BlockPos pos = result.getBlockPos();
        // Блоки саблевела физически лежат в уровне плота (локальный pos); в мире на
        // мировом pos — воздух. Все операции с блоком идут через targetLevel/targetPos,
        // а визуальные эффекты (частицы/звук) — по мировым координатам.
        Level targetLevel = this.level();
        BlockPos targetPos = pos;
        SableClipHelper.BlockRef ref = this.pendingBlockRef;
        if (ref != null && ref.worldPos().equals(pos)) {
            targetLevel = ref.level();
            targetPos = ref.localPos();
        }
        BlockState state = targetLevel.getBlockState(targetPos);
        state.onProjectileHit(targetLevel, state, result, (Projectile)this);
        if (this.isRemoved()) {
            // Если ДЗ (CBCMW ERA) погасила струю через onProjectileHit — снимаем блок ДЗ
            // в плоте (штатный destroyBlock у ERA работает по мировым координатам и на
            // Sable попадает в воздух).
            SableClipHelper.BlockRef r = this.pendingBlockRef;
            if (r != null && r.worldPos().equals(pos)) {
                r.level().removeBlock(r.localPos(), false);
            }
            return;
        }
        if (!this.level().isClientSide) {
            // Тонкие пластины ДЗ (Kontakt-1 — 3.1px, ERA-плиты) клип может проскочить,
            // особенно когда под-снаряд стартует уже от самой стены. Проверяем блок
            // со стороны подлёта: если там ДЗ — попадание засчитывается в неё.
            BlockPos frontPos = targetPos.relative(result.getDirection(), 1);
            BlockState frontState = targetLevel.getBlockState(frontPos);
            if (isKontaktBlock(frontState) && hasActiveKontaktSlot(frontState)) {
                consumeKontaktSlot(targetLevel, frontPos, frontState);
                this.discard();
                return;
            }
            if (isEraBlock(frontState)) {
                detonateEra(targetLevel, frontPos, frontState, result.getLocation());
                this.discard();
                return;
            }
            if (isKontaktBlock(state) && hasActiveKontaktSlot(state)) {
                consumeKontaktSlot(targetLevel, targetPos, state);
                this.discard();
                return;
            }
            if (isEraBlock(state)) {
                detonateEra(targetLevel, targetPos, state, result.getLocation());
                this.discard();
                return;
            }
        }
        if (!this.level().isClientSide) {
            boolean trace = this.hitTraceBudget-- > 0;
            if (trace) {
            }
            double destroySpeed = state.getDestroySpeed((BlockGetter)targetLevel, targetPos);
            if (destroySpeed != -1.0 && this.canDestroyBlock(state)) {
                // Кумулятивная струя выжигает блок и ПРОДОЛЖАЕТ лететь тем же под-снарядом,
                // пока не кончится бюджет пробития — так она прошивает несколько Sable подряд.
                if (this.penetrationLeft <= 0) {
                    if (trace) {
                    }
                    this.discard();
                    return;
                }
                if (this.voidedThisTick.add(targetPos.immutable())) {
                    --this.penetrationLeft;
                    PartialBlockDamageManager.voidBlock(targetLevel, targetPos);
                    targetLevel.destroyBlock(targetPos, false);
                }
                // Продолжаем под-снаряд из точки попадания чуть дальше по направлению струи.
                Vec3 hitPos = result.getLocation();
                Vec3 curVel = new Vec3(subProjectile.velocity()[0], subProjectile.velocity()[1], subProjectile.velocity()[2]);
                Vec3 jetDir = curVel.lengthSqr() > 0.001 ? curVel.normalize() : new Vec3(0, 0, 1);
                Vec3 local = hitPos.subtract(this.position()).add(jetDir.scale(CONTINUE_STEP));
                this.pendingContinuations.add(new double[]{local.x, local.y, local.z, curVel.x, curVel.y, curVel.z});
                if (trace) {
                }
                this.playHitEffects(pos, state);
                return;
            }
            if (trace) {
            }
            // Неразрушимый блок: под-снаряд гасится (Ritchie уберёт его сам), струя упирается.
            this.playHitEffects(pos, state);
        }
    }

    // ---------- ДЗ: Kontakt-1 (Armored Constructs) и ERA (CBCMW и совместимые) ----------

    private static boolean isKontaktBlock(BlockState state) {
        return SableClipHelper.isKontaktBlock(state);
    }

    private static boolean isEraBlock(BlockState state) {
        return SableClipHelper.isEraBlock(state);
    }

    private static boolean hasActiveKontaktSlot(BlockState state) {
        try {
            Field slotsField = state.getBlock().getClass().getField("SLOTS");
            BooleanProperty[] slots = (BooleanProperty[])slotsField.get(null);
            for (BooleanProperty slot : slots) {
                if (state.getValue(slot)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private void consumeKontaktSlot(Level level, BlockPos pos, BlockState state) {
        try {
            Class<?> handlerClass = Class.forName("com.dokto.create_armored_constructs.KontaktExplosionHandler");
            Method consumeMethod = handlerClass.getDeclaredMethod("consumeOneSlot", Level.class, BlockPos.class, BlockState.class);
            consumeMethod.setAccessible(true);
            consumeMethod.invoke(null, level, pos, state);
        } catch (Exception e) {
        }
    }

    private void detonateEra(Level level, BlockPos plotPos, BlockState state, Vec3 fxPos) {
        try {
            level.removeBlock(plotPos, false);
            // KEEP — как у CBCMW в их ERA-обработчике: взрыв ДЗ не сносит соседние блоки
            // (иначе один подрыв сносил бы соседние платформы ДЗ со всеми слотами).
            FlakExplosion explosion = new FlakExplosion(this.level(), null, null, fxPos.x, fxPos.y, fxPos.z, 2.0f, 2.0f, Explosion.BlockInteraction.KEEP);
            CreateBigCannons.handleCustomExplosion(this.level(), explosion);
            SoundType soundType = state.getSoundType();
            this.level().playSound(null, fxPos.x, fxPos.y, fxPos.z, soundType.getBreakSound(), SoundSource.NEUTRAL, soundType.getVolume() * 0.25f, soundType.getPitch());
        } catch (Exception e) {
        }
    }

    private void playHitEffects(BlockPos pos, BlockState state) {
        if (this.level().isClientSide) {
            return;
        }
        if (this.level() instanceof ServerLevel slevel) {
            BlockParticleOption options = new BlockParticleOption(ParticleTypes.BLOCK, state);
            for (ServerPlayer player : slevel.players()) {
                if (!(player.distanceToSqr((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()) < 1024.0)) continue;
                slevel.sendParticles(player, (ParticleOptions)options, true, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), 20, 0.4, 2.0, 0.4, 1.0);
            }
        }
        SoundType type = state.getSoundType();
        this.level().playLocalSound((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), type.getBreakSound(), SoundSource.NEUTRAL, type.getVolume() * 2.0f, type.getPitch(), false);
    }

    protected void onSubProjectileHitEntity(EntityHitResult result, ProjectileBurst.SubProjectile subProjectile) {
        if (this.isRemoved()) {
            return;
        }
        if (!this.level().isClientSide) {
        }
        super.onSubProjectileHitEntity(result, subProjectile);
    }

    protected ProjectileBurstProperties getProperties() {
        return new ProjectileBurstProperties(new BallisticPropertiesComponent(-0.01, 0.02, false, 100.0f, 0.0f, 0.0f, 0.0f), new EntityDamagePropertiesComponent(40.0f, false, true, true, 0.0f), 7);
    }
}
