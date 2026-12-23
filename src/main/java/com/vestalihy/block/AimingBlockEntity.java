/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.block;

import com.vestalihy.compat.SableHelper;
import com.vestalihy.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AimingBlockEntity
extends BlockEntity {
    /** Подключённые модули оптики (в порядке подключения). Активный выбирается индексом. */
    private final List<BlockPos> opticsModules = new ArrayList<>();
    private int activeOpticsIndex = 0;
    @Nullable
    private UUID activeOperatorUUID = null;
    @Nullable
    private BlockPos cannonMountPos = null;
    @Nullable
    private BlockPos ammoRackPos = null;
    @Nullable
    private UUID ammoRackSubLevelId = null;
    private float yaw = 0.0f;
    private float pitch = 0.0f;

    public float getYaw() {
        if (this.yaw == 0.0f && this.getBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)) {
            return this.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot();
        }
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    @Nullable
    public BlockPos getAmmoRackPos() {
        return this.ammoRackPos;
    }

    @Nullable
    public UUID getAmmoRackSubLevelId() {
        return this.ammoRackSubLevelId;
    }

    public void setAmmoRackPos(@Nullable BlockPos pos, @Nullable UUID subLevelId) {
        this.ammoRackPos = pos;
        this.ammoRackSubLevelId = pos == null ? null : subLevelId;
        this.setChanged();
    }

    /** Все ракеты, которые ещё ведёт этот прицел (сохраняются в NBT). */
    private final java.util.List<UUID> activeMissiles = new java.util.ArrayList<>();

    public void setActiveMissileUUID(@Nullable UUID uuid) {
        if (uuid == null) {
            if (!this.activeMissiles.isEmpty()) {
                this.activeMissiles.clear();
                this.setChanged();
            }
            return;
        }
        if (!this.activeMissiles.contains(uuid)) {
            this.activeMissiles.add(uuid);
            this.setChanged();
        }
    }

    public void removeActiveMissile(UUID uuid) {
        if (this.activeMissiles.remove(uuid)) {
            this.setChanged();
        }
    }

    @Nullable
    public UUID getActiveMissileUUID() {
        return this.activeMissiles.isEmpty() ? null : this.activeMissiles.get(this.activeMissiles.size() - 1);
    }

    public java.util.List<UUID> getActiveMissileUUIDs() {
        return java.util.Collections.unmodifiableList(this.activeMissiles);
    }

    public void setRotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.setChanged();
    }

    @Nullable
    public BlockPos getCannonMountPos() {
        return this.cannonMountPos;
    }

    public void setCannonMountPos(@Nullable BlockPos pos) {
        this.cannonMountPos = pos;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public AimingBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.AIMING_BLOCK_ENTITY.get(), pos, state);
    }

    @Nullable
    public BlockPos getOpticsModulePos() {
        if (this.opticsModules.isEmpty()) {
            return null;
        }
        return this.opticsModules.get(Math.floorMod(this.activeOpticsIndex, this.opticsModules.size()));
    }

    public List<BlockPos> getOpticsModuleList() {
        return this.opticsModules;
    }

    public int getActiveOpticsIndex() {
        return this.opticsModules.isEmpty() ? 0 : Math.floorMod(this.activeOpticsIndex, this.opticsModules.size());
    }

    public void setActiveOpticsIndex(int index) {
        this.activeOpticsIndex = index;
        this.syncOptics();
    }

    /**
     * Циклическое переключение активного модуля оптики (пропускает сломанные).
     * Вызывается сервером по пакету от игрока.
     */
    public boolean cycleOpticsModule() {
        if (this.opticsModules.size() < 2) {
            return false;
        }
        int current = this.getActiveOpticsIndex();
        for (int step = 1; step <= this.opticsModules.size(); ++step) {
            int candidate = Math.floorMod(current + step, this.opticsModules.size());
            BlockPos candidatePos = this.opticsModules.get(candidate);
            BlockState state = this.level == null ? null : (SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(this.level, candidatePos) : this.level.getBlockState(candidatePos));
            if (state != null && state.getBlock() instanceof com.vestalihy.block.OpticsModuleBlock) {
                this.activeOpticsIndex = candidate;
                this.syncOptics();
                return true;
            }
        }
        return false;
    }

    public void setOperator(@Nullable ServerPlayer player) {
        this.activeOperatorUUID = player == null ? null : player.getUUID();
        this.setChanged();
    }

    @Nullable
    public ServerPlayer getOperator(Level level) {
        if (this.activeOperatorUUID == null) {
            return null;
        }
        Player player = level.getPlayerByUUID(this.activeOperatorUUID);
        if (player instanceof ServerPlayer) {
            double distSqr;
            Object subLevel;
            ServerPlayer sp = (ServerPlayer)player;
            Vec3 blockWorldPos = Vec3.atCenterOf((Vec3i)this.worldPosition);
            if (SableHelper.isAvailable() && (subLevel = SableHelper.getSubLevelManagingPos(level, this.worldPosition)) != null) {
                blockWorldPos = SableHelper.sublevelToWorld(subLevel, blockWorldPos);
            }
            if ((distSqr = sp.position().distanceToSqr(blockWorldPos)) < 16384.0) {
                return sp;
            }
        }
        return null;
    }

    /**
     * null — удалить активный модуль (например, сломанный при проверке);
     * не-null — добавить модуль (без дубликатов) и сделать его активным.
     */
    public void setOpticsModulePos(@Nullable BlockPos pos) {
        if (pos == null) {
            if (!this.opticsModules.isEmpty()) {
                this.opticsModules.remove(this.getActiveOpticsIndex());
                this.activeOpticsIndex = 0;
                this.syncOptics();
            }
            return;
        }
        if (!this.opticsModules.contains(pos)) {
            this.opticsModules.add(pos);
        }
        this.activeOpticsIndex = this.opticsModules.indexOf(pos);
        this.syncOptics();
    }

    private void syncOptics() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.opticsModules.isEmpty()) {
            // Смещения ОТНОСИТЕЛЬНО прицела: копии конструкции (Sable Photomancy)
            // при загрузке автоматически перепривязываются к своим модулям —
            // абсолютные координаты донора оставались бы в старом субуровне.
            long[] arr = new long[this.opticsModules.size()];
            for (int i = 0; i < arr.length; ++i) {
                BlockPos modulePos = this.opticsModules.get(i);
                arr[i] = new BlockPos(modulePos.getX() - this.worldPosition.getX(),
                        modulePos.getY() - this.worldPosition.getY(),
                        modulePos.getZ() - this.worldPosition.getZ()).asLong();
            }
            tag.put("optics_offsets", new LongArrayTag(arr));
            tag.putInt("optics_active", this.getActiveOpticsIndex());
        }
        if (this.cannonMountPos != null) {
            tag.putInt("mount_rel_x", this.cannonMountPos.getX() - this.worldPosition.getX());
            tag.putInt("mount_rel_y", this.cannonMountPos.getY() - this.worldPosition.getY());
            tag.putInt("mount_rel_z", this.cannonMountPos.getZ() - this.worldPosition.getZ());
        }
        if (this.ammoRackPos != null) {
            tag.putInt("rack_rel_x", this.ammoRackPos.getX() - this.worldPosition.getX());
            tag.putInt("rack_rel_y", this.ammoRackPos.getY() - this.worldPosition.getY());
            tag.putInt("rack_rel_z", this.ammoRackPos.getZ() - this.worldPosition.getZ());
            if (this.ammoRackSubLevelId != null) {
                tag.putUUID("rack_sublevel", this.ammoRackSubLevelId);
            }
        }
        if (this.activeOperatorUUID != null) {
            tag.putUUID("operator_uuid", this.activeOperatorUUID);
        }
        if (!this.activeMissiles.isEmpty()) {
            net.minecraft.nbt.ListTag missiles = new net.minecraft.nbt.ListTag();
            for (UUID id : this.activeMissiles) {
                net.minecraft.nbt.CompoundTag idTag = new net.minecraft.nbt.CompoundTag();
                idTag.putUUID("id", id);
                missiles.add(idTag);
            }
            tag.put("active_missiles", missiles);
        }
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.opticsModules.clear();
        this.activeOpticsIndex = 0;
        if (tag.contains("optics_offsets")) {
            // Новое хранение: относительные смещения (копии Photomancy привязываются к своим модулям).
            for (long v : tag.getLongArray("optics_offsets")) {
                BlockPos rel = BlockPos.of(v);
                this.opticsModules.add(new BlockPos(this.worldPosition.getX() + rel.getX(),
                        this.worldPosition.getY() + rel.getY(),
                        this.worldPosition.getZ() + rel.getZ()));
            }
            this.activeOpticsIndex = tag.getInt("optics_active");
        } else if (tag.contains("optics_rel_list")) {
            // Старое хранение: абсолютные координаты (мир до копирования).
            for (long v : tag.getLongArray("optics_rel_list")) {
                this.opticsModules.add(BlockPos.of(v));
            }
            this.activeOpticsIndex = tag.getInt("optics_active");
        } else if (tag.contains("optics_rel_x") || tag.contains("optics_x")) {
            BlockPos legacy = tag.contains("optics_rel_x") ? new BlockPos(this.worldPosition.getX() + tag.getInt("optics_rel_x"), this.worldPosition.getY() + tag.getInt("optics_rel_y"), this.worldPosition.getZ() + tag.getInt("optics_rel_z")) : new BlockPos(tag.getInt("optics_x"), tag.getInt("optics_y"), tag.getInt("optics_z"));
            this.opticsModules.add(legacy);
        }
        this.cannonMountPos = tag.contains("mount_rel_x") ? new BlockPos(this.worldPosition.getX() + tag.getInt("mount_rel_x"), this.worldPosition.getY() + tag.getInt("mount_rel_y"), this.worldPosition.getZ() + tag.getInt("mount_rel_z")) : (tag.contains("mount_x") ? new BlockPos(tag.getInt("mount_x"), tag.getInt("mount_y"), tag.getInt("mount_z")) : null);
        this.ammoRackPos = tag.contains("rack_rel_x")
                ? new BlockPos(this.worldPosition.getX() + tag.getInt("rack_rel_x"),
                    this.worldPosition.getY() + tag.getInt("rack_rel_y"),
                    this.worldPosition.getZ() + tag.getInt("rack_rel_z"))
                : null;
        this.ammoRackSubLevelId = tag.hasUUID("rack_sublevel") ? tag.getUUID("rack_sublevel") : null;
        this.activeOperatorUUID = tag.hasUUID("operator_uuid") ? tag.getUUID("operator_uuid") : null;
        this.activeMissiles.clear();
        if (tag.contains("active_missiles", 9)) {
            for (net.minecraft.nbt.Tag t : tag.getList("active_missiles", 10)) {
                if (t instanceof net.minecraft.nbt.CompoundTag idTag && idTag.hasUUID("id")) {
                    this.activeMissiles.add(idTag.getUUID("id"));
                }
            }
        } else if (tag.hasUUID("active_missile")) {
            this.activeMissiles.add(tag.getUUID("active_missile"));
        }
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        this.saveAdditional(tag, registries);
        return tag;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }
}

