/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.projectile.ProjectileUtil
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Explosion
 *  net.minecraft.world.level.Explosion$BlockInteraction
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.slf4j.Logger
 *  rbasamoyai.createbigcannons.CreateBigCannons
 *  rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion
 *  rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst
 */
package com.vestalihy.entity;

import com.mojang.logging.LogUtils;
import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.SableHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.vestalihy.entity.TubusEntity;
import com.vestalihy.registry.ModEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import com.vestalihy.network.WaterFailurePacket;
import java.util.UUID;
import net.minecraft.tags.FluidTags;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import com.vestalihy.registry.ModParticleTypes;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.effects.particles.impacts.SparkParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.FlakSmokeParticleData;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;

public class PturEntity
extends Entity {
    @Nullable
    private BlockPos commanderScopePos = null;
    @Nullable
    private ChunkPos lastLoadedChunk = null;
    @Nullable
    private ChunkPos lastAheadChunk = null;

    /** Публичный флаг спина для системы света факела (ExplosionLighting). */
    public boolean visualRoll() {
        return this.shouldRoll();
    }

    protected boolean shouldRoll() {
        return true;
    }

    protected boolean isNineMOneTwoZero() {
        return true;
    }

    public PturEntity(EntityType<? extends PturEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    protected double getMaxSpeed() {
        return 5.0;
    }

    @Nullable
    public BlockPos getCommanderScopePos() {
        return this.commanderScopePos;
    }

    public void setCommanderScopePos(@Nullable BlockPos pos) {
        this.commanderScopePos = pos;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        // Свечение/ракета видны на любом расстоянии (трекинг 512 чанков покрывает всё).
        return true;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("scope_rel_x")) {
            BlockPos entityPos = this.blockPosition();
            this.commanderScopePos = new BlockPos(entityPos.getX() + tag.getInt("scope_rel_x"), entityPos.getY() + tag.getInt("scope_rel_y"), entityPos.getZ() + tag.getInt("scope_rel_z"));
        } else {
            this.commanderScopePos = tag.contains("scope_x") ? new BlockPos(tag.getInt("scope_x"), tag.getInt("scope_y"), tag.getInt("scope_z")) : null;
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.commanderScopePos != null) {
            BlockPos entityPos = this.blockPosition();
            tag.putInt("scope_rel_x", this.commanderScopePos.getX() - entityPos.getX());
            tag.putInt("scope_rel_y", this.commanderScopePos.getY() - entityPos.getY());
            tag.putInt("scope_rel_z", this.commanderScopePos.getZ() - entityPos.getZ());
        }
    }


    private boolean isTouchingWater(Vec3 from, Vec3 to) {
        if (this.level().getFluidState(BlockPos.containing(from)).is(FluidTags.WATER)
                || this.level().getFluidState(BlockPos.containing(to)).is(FluidTags.WATER)) return true;
        BlockHitResult fluidHit = this.level().clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, (Entity)this));
        return fluidHit.getType() != HitResult.Type.MISS
                && this.level().getFluidState(fluidHit.getBlockPos()).is(FluidTags.WATER);
    }

    private void failInWater() {
        ServerPlayer operator = null;
        if (this.commanderScopePos != null) {
            BlockState scopeState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(this.level(), this.commanderScopePos) : this.level().getBlockState(this.commanderScopePos);
            BlockEntity scopeBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(this.level(), this.commanderScopePos) : this.level().getBlockEntity(this.commanderScopePos);
            if (scopeState.getBlock() instanceof CommanderScopeBlock && scopeBe instanceof CommanderScopeBlockEntity cse) {
                operator = cse.getOperator(this.level());
                cse.removeActiveMissile(this.getUUID());
            } else if (scopeState.getBlock() instanceof AimingBlock && scopeBe instanceof AimingBlockEntity abe) {
                operator = abe.getOperator(this.level());
                abe.removeActiveMissile(this.getUUID());
            }
        }
        if (operator != null) {
            PacketDistributor.sendToPlayer(operator, new WaterFailurePacket(true));
        }
        this.discard();
    }

    public void tick() {
        // Наши ракеты всегда живут в МИРОВЫХ координатах (кик Sable для них отключён
        // миксином). Но если ракета заспавнилась внутри Sable-конструкции, Sable берёт
        // её в трекинг и рендерит в локальном фрейме корабля — визуально разворачивает
        // на север и «теряет». Отвязываемся от трекинга на обеих сторонах.
        com.vestalihy.compat.SableHelper.detachEntityFromSubLevel(this);
        super.tick();
        Vec3 pos = this.position();
        Vec3 vel = this.getDeltaMovement();
        if (!this.level().isClientSide) {
            if (this.level() instanceof ServerLevel serverLevel) {
                BlockPos bPos = this.blockPosition();
                ChunkPos currentChunk = new ChunkPos(bPos);
                Vec3 aheadPos = pos.add(vel.scale(4.0));
                BlockPos aheadBPos = BlockPos.containing(aheadPos);
                ChunkPos aheadChunk = new ChunkPos(aheadBPos);

                if (this.lastLoadedChunk == null || !currentChunk.equals(this.lastLoadedChunk) 
                    || !aheadChunk.equals(this.lastAheadChunk) || this.tickCount % 20 == 0) {
                    
                    serverLevel.getChunkSource().addRegionTicket(TicketType.PORTAL, currentChunk, 2, bPos);
                    if (!aheadChunk.equals(currentChunk)) {
                        serverLevel.getChunkSource().addRegionTicket(TicketType.PORTAL, aheadChunk, 2, aheadBPos);
                    }
                    this.lastLoadedChunk = currentChunk;
                    this.lastAheadChunk = aheadChunk;
                }
            }

            if (this.isInWater() || this.isTouchingWater(pos, pos.add(vel))) {
                this.failInWater();
                return;
            }
            this.guideMissile();
            vel = this.getDeltaMovement();
            if (this.tickCount > 320) {
                this.detonate(pos);
                return;
            }
            Vec3 nextPos = pos.add(vel);
            // Штатный level().clip у Sable возвращает попадания по саблевелам в ЛОКАЛЬНЫХ
            // координатах плота -> ракета детонировала "в чужом фрейме" (координаты ~2E7).
            // Многорамочный клип возвращает попадание в МИРОВОМ фрейме ракеты.
            BlockHitResult hitResult;
            if (com.vestalihy.compat.SableHelper.isAvailable()) {
                com.vestalihy.compat.SableClipHelper.ClipResult clipResult = com.vestalihy.compat.SableClipHelper.multiFrameClipDetailed(this.level(), pos, nextPos, false);
                this.lastClipRef = clipResult.ref();
                this.lastHitFace = clipResult.hit().getType() != HitResult.Type.MISS ? clipResult.hit().getDirection() : null;
                hitResult = clipResult.hit();
            } else {
                hitResult = this.level().clip(new ClipContext(pos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
                this.lastClipRef = null;
                this.lastHitFace = null;
            }
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.detonate(hitResult.getLocation());
                return;
            }
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult((Level)this.level(), (Entity)this, (Vec3)pos, (Vec3)nextPos, (AABB)this.getBoundingBox().expandTowards(vel).inflate(1.0), this::canHitEntity);
            if (entityHit != null) {
                this.detonate(entityHit.getLocation());
                return;
            }
        } else {
            double speed = vel.length();
            if (speed < 0.001) {
                vel = this.getLookAngle().scale(this.getMaxSpeed());
                speed = vel.length();
            } else if (speed < this.getMaxSpeed()) {
                speed = Math.min(this.getMaxSpeed(), speed + 0.24);
                vel = vel.normalize().scale(speed);
            }
            this.setDeltaMovement(vel);

            // Реактивные струи по бокам рендерятся биллбордами через PturGlowRenderer
            // (ThermalShaders/пост-свет) — старые flame-частицы убраны.
        }
        this.move(MoverType.SELF, vel);
        this.setPos(this.getX(), this.getY(), this.getZ());
    }

    protected void guideMissile() {
        double maxSpeed;
        Vec3 pturPos = this.position();
        Vec3 pturVel = this.getDeltaMovement();
        double speed = pturVel.length();
        if (speed < (maxSpeed = this.getMaxSpeed())) {
            speed = Math.min(maxSpeed, speed + 0.24);
        }
        boolean guided = false;
        if (this.commanderScopePos != null) {
            BlockState scopeState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(this.level(), this.commanderScopePos) : this.level().getBlockState(this.commanderScopePos);
            BlockEntity scopeBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(this.level(), this.commanderScopePos) : this.level().getBlockEntity(this.commanderScopePos);
            ServerPlayer operator = null;
            BlockPos opticsPos = null;
            boolean isCommanderScope = false;
            BlockPos cannonMountPos = null;
            java.util.List<UUID> activeMissiles = java.util.List.of();
            if (scopeState.getBlock() instanceof CommanderScopeBlock && scopeBe instanceof CommanderScopeBlockEntity commanderScope) {
                operator = commanderScope.getOperator(this.level());
                opticsPos = commanderScope.getOpticsModulePos();
                isCommanderScope = true;
                activeMissiles = commanderScope.getActiveMissileUUIDs();
            } else if (scopeState.getBlock() instanceof AimingBlock && scopeBe instanceof AimingBlockEntity aimingScope) {
                operator = aimingScope.getOperator(this.level());
                opticsPos = aimingScope.getOpticsModulePos();
                cannonMountPos = aimingScope.getCannonMountPos();
                activeMissiles = aimingScope.getActiveMissileUUIDs();
            }
            boolean guidedByScope = activeMissiles.isEmpty() || activeMissiles.contains(this.getUUID());
            if (operator != null && guidedByScope) {
                BlockPos eyeBlockPos = opticsPos != null ? opticsPos : this.commanderScopePos;
                BlockEntity eyeBe = SableHelper.isAvailable() 
                    ? SableHelper.getBlockEntitySafely(this.level(), eyeBlockPos) 
                    : this.level().getBlockEntity(eyeBlockPos);

                Vec3 camPos = Vec3.atCenterOf((Vec3i)eyeBlockPos);
                Vec3 localLook = Vec3.ZERO;
                float totalYaw = 0.0f;
                float totalPitch = 0.0f;
                boolean hasAngles = false;

                if (eyeBe instanceof OpticsModuleBlockEntity optics) {
                    BlockState opticsState = SableHelper.isAvailable() 
                        ? SableHelper.getBlockStateSafely(this.level(), eyeBlockPos) 
                        : this.level().getBlockState(eyeBlockPos);
                    Direction optFacing = opticsState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) 
                        ? opticsState.getValue(BlockStateProperties.HORIZONTAL_FACING) 
                        : Direction.NORTH;
                    camPos = camPos.add(optics.getOffsetX(), optics.getOffsetY(), optics.getOffsetZ());
                    camPos = camPos.add(Vec3.atLowerCornerOf(optFacing.getNormal()).scale(0.5));
                    totalYaw = optics.getYaw();
                    totalPitch = optics.getPitch();
                    hasAngles = true;

                } else if (eyeBe instanceof AimingBlockEntity aiming) {
                    BlockState aimingScopeState = SableHelper.isAvailable() 
                        ? SableHelper.getBlockStateSafely(this.level(), eyeBlockPos) 
                        : this.level().getBlockState(eyeBlockPos);
                    Direction scopeFacing = aimingScopeState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) 
                        ? aimingScopeState.getValue(BlockStateProperties.HORIZONTAL_FACING) 
                        : Direction.NORTH;
                    camPos = camPos.add(Vec3.atLowerCornerOf(scopeFacing.getNormal()).scale(0.5));
                    totalYaw = aiming.getYaw();
                    totalPitch = aiming.getPitch();
                    hasAngles = true;

                } else if (eyeBe instanceof CommanderScopeBlockEntity scope) {
                    BlockState commScopeState = SableHelper.isAvailable() 
                        ? SableHelper.getBlockStateSafely(this.level(), eyeBlockPos) 
                        : this.level().getBlockState(eyeBlockPos);
                    Direction scopeFacing = commScopeState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) 
                        ? commScopeState.getValue(BlockStateProperties.HORIZONTAL_FACING) 
                        : Direction.NORTH;
                    totalYaw = scope.getYaw();
                    totalPitch = scope.getPitch();
                    hasAngles = true;
                    localLook = calculateLookVector(totalYaw, totalPitch);
                    camPos = camPos.add(localLook.scale(0.65));
                } else {
                    localLook = operator.getLookAngle();
                }

                if (hasAngles) {
                    // Углы прицела пишутся клиентом через OpticsRotationPacket.
                    // Для работающей пушки камера использует
                    // rotationYXZ(-resolveCannonYaw, -pitch) БЕЗ +PI: её forward =
                    // calculateLookVector(resolveCannonYaw + 180, pitch), а в BE записан
                    // сам resolveCannonYaw. Добавляем 180 для обоих типов BE (оптика
                    // и сам прицел), иначе ракета летит противоположно камере.
                    boolean hasRunningCannon = false;
                    if (cannonMountPos != null) {
                        BlockEntity mountBe = SableHelper.isAvailable()
                            ? SableHelper.getBlockEntitySafely(this.level(), cannonMountPos)
                            : this.level().getBlockEntity(cannonMountPos);
                        hasRunningCannon = mountBe != null && CBCHelper.isCannonMount(mountBe) && CBCHelper.isRunning(mountBe);
                    }
                    localLook = calculateLookVector(hasRunningCannon ? Mth.wrapDegrees(totalYaw + 180.0f) : totalYaw, totalPitch);
                }

                Vec3 camDir = localLook;
                if (SableHelper.isAvailable()) {
                    Object scopeSubLevel = SableHelper.getSubLevelManagingPos(this.level(), eyeBlockPos);
                    if (scopeSubLevel != null) {
                        camPos = SableHelper.sublevelToWorld(scopeSubLevel, camPos);
                        // Командирский прицел пишет в оптику МИРОВЫЕ углы игрока
                        // (AimingHandler.onClientTick), повторно применять позу нельзя.
                        if (hasAngles && !isCommanderScope) {
                            camDir = SableHelper.transformDirection(scopeSubLevel, localLook);
                        }
                    }
                }
                double distanceAlongLine = pturPos.subtract(camPos).dot(camDir);
                if (distanceAlongLine > 0.0) {
                    Vec3 targetAhead = camPos.add(camDir.scale(distanceAlongLine + 15.0));
                    Vec3 desiredDir = targetAhead.subtract(pturPos).normalize();
                    double steerFactor = 0.12;
                    Vec3 currentDir = pturVel.lengthSqr() > 0.001 ? pturVel.normalize() : desiredDir;
                    Vec3 newDir = currentDir.scale(1.0 - steerFactor).add(desiredDir.scale(steerFactor)).normalize();
                    this.setDeltaMovement(newDir.scale(speed));
                    this.updateRotationFromDir(newDir);
                    guided = true;
                }
            }
        }
        if (!guided && pturVel.lengthSqr() > 0.001) {
            Vec3 newVel = pturVel.normalize().scale(speed);
            this.setDeltaMovement(newVel);
            this.updateRotationFromDir(newVel.normalize());
        }
    }

    private static Vec3 calculateLookVector(float yaw, float pitch) {
        float f = pitch * ((float)Math.PI / 180.0f);
        float f1 = -yaw * ((float)Math.PI / 180.0f);
        float f2 = Mth.cos(f1);
        float f3 = Mth.sin(f1);
        float f4 = Mth.cos(f);
        float f5 = Mth.sin(f);
        return new Vec3((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
    }

    private void updateRotationFromDir(Vec3 dir) {
        float yaw = (float)Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float)Math.toDegrees(Math.atan2(-dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)));
        yaw = Mth.wrapDegrees((float)yaw);
        pitch = Mth.wrapDegrees((float)pitch);
        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    private boolean canHitEntity(Entity entity) {
        if (entity.isSpectator() || !entity.isAlive() || !entity.isPickable()) {
            return false;
        }
        return this.tickCount >= 5 || !(entity instanceof TubusEntity);
    }

    /** Референс блока последнего клипа ракеты (для фронт-проверки ДЗ при детонации). */
    private com.vestalihy.compat.SableClipHelper.BlockRef lastClipRef = null;
    private Direction lastHitFace = null;

    protected void detonate(Vec3 hitPos) {
        if (!this.level().isClientSide) {
            if (this.commanderScopePos != null) {
                BlockEntity scopeBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(this.level(), this.commanderScopePos) : this.level().getBlockEntity(this.commanderScopePos);
                if (scopeBe instanceof AimingBlockEntity abe) {
                    abe.removeActiveMissile(this.getUUID());
                } else if (scopeBe instanceof CommanderScopeBlockEntity cse) {
                    cse.removeActiveMissile(this.getUUID());
                }
            }
            Vec3 oldDelta = this.getDeltaMovement().normalize().scale(this.getMaxSpeed());
            // Если перед точкой детонации стоит ДЗ (Kontakt-1 / ERA) — взрыв без разрушения
            // блоков (KEEP, как у CBCMW в их ERA-обработчике): платформа с оставшимися
            // слотами и броня за ней не сносятся взрывом детонации.
            boolean frontIsReactive = false;
            try {
                if (this.lastClipRef != null && this.lastHitFace != null) {
                    // Проверяем и сам целевой блок (ракета могла попасть прямо в ДЗ),
                    // и блок перед ним (тонкую пластину ДЗ клип мог проскочить).
                    net.minecraft.world.level.block.state.BlockState targetState = this.lastClipRef.level().getBlockState(this.lastClipRef.localPos());
                    net.minecraft.world.level.block.state.BlockState frontState = this.lastClipRef.level().getBlockState(this.lastClipRef.localPos().relative(this.lastHitFace, 1));
                    frontIsReactive = com.vestalihy.compat.SableClipHelper.isEraBlock(targetState)
                            || com.vestalihy.compat.SableClipHelper.isKontaktBlock(targetState)
                            || com.vestalihy.compat.SableClipHelper.isEraBlock(frontState)
                            || com.vestalihy.compat.SableClipHelper.isKontaktBlock(frontState);
                } else {
                    Vec3 detonationDir = oldDelta.normalize();
                    BlockPos targetBlock = BlockPos.containing(hitPos.add(detonationDir.scale(0.05)));
                    net.minecraft.world.level.block.state.BlockState targetState = this.level().getBlockState(targetBlock);
                    BlockPos frontPos = targetBlock.relative(net.minecraft.core.Direction.getNearest(detonationDir.x, detonationDir.y, detonationDir.z).getOpposite(), 1);
                    net.minecraft.world.level.block.state.BlockState frontState = this.level().getBlockState(frontPos);
                    frontIsReactive = com.vestalihy.compat.SableClipHelper.isEraBlock(targetState)
                            || com.vestalihy.compat.SableClipHelper.isKontaktBlock(targetState)
                            || com.vestalihy.compat.SableClipHelper.isEraBlock(frontState)
                            || com.vestalihy.compat.SableClipHelper.isKontaktBlock(frontState);
                }
            } catch (Throwable ignored) {}
            Explosion.BlockInteraction detonationInteraction = frontIsReactive ? Explosion.BlockInteraction.KEEP : Explosion.BlockInteraction.DESTROY;
            FlakExplosion explosion = null;
            try {
                explosion = (FlakExplosion)FlakExplosion.class.getConstructor(Level.class, Entity.class, DamageSource.class, Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE, Explosion.BlockInteraction.class).newInstance(new Object[]{this.level(), this, null, hitPos.x, hitPos.y, hitPos.z, Float.valueOf(2.5f), Float.valueOf(2.5f), detonationInteraction});
            }
            catch (Exception e) {
                explosion = new FlakExplosion(this.level(), (Entity)this, null, hitPos.x, hitPos.y, hitPos.z, 2.5f, 2.5f, detonationInteraction);
            }
            CreateBigCannons.handleCustomExplosion(this.level(), explosion);
            CBCProjectileBurst.spawnConeBurst((Level)this.level(), (EntityType)((EntityType)ModEntities.PTUR_JET.get()), (Vec3)hitPos, (Vec3)oldDelta, (int)70, (double)0.01);
            this.discard();
        }
    }
}

