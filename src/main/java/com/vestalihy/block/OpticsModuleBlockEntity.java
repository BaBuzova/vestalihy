/*
 * Copycat-скин: BlockState материала + предмет хранятся в BE, синкаются
 * клиенту через getUpdatePacket (BER перерисовывается сам каждый кадр).
 */
package com.vestalihy.block;

import com.vestalihy.registry.ModBlockEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OpticsModuleBlockEntity
extends BlockEntity {
    private float offsetX = 0.0f;
    private float offsetY = 0.0f;
    private float offsetZ = 0.0f;
    private float yaw = 0.0f;
    private float pitch = 0.0f;
    private BlockState skin;
    private ItemStack skinItem = ItemStack.EMPTY;

    // Состояние для ноды Synaxis (Bus): работает только в рантайме.
    private int busRange = 9999;
    @Nullable
    private BlockPos trackedBlockPos = null;
    /** Стабильный ID точки в графе Synaxis (сохраняется, иначе теряются связи). */
    private UUID synaxisEndpointId = UUID.randomUUID();

    public UUID getSynaxisEndpointId() {
        if (this.synaxisEndpointId == null) {
            this.synaxisEndpointId = UUID.randomUUID();
            this.setChanged();
        }
        return this.synaxisEndpointId;
    }

    public void setBusMeasurement(int rangeMeters, @Nullable BlockPos targetPos) {
        this.busRange = rangeMeters;
        if (targetPos != null) {
            this.trackedBlockPos = targetPos.immutable();
        }
    }

    public int getBusRange() {
        return this.busRange;
    }

    public void setTrackedBlockPos(@Nullable BlockPos pos) {
        this.trackedBlockPos = pos;
    }

    @Nullable
    public BlockPos getTrackedBlockPos() {
        return this.trackedBlockPos;
    }

    public OpticsModuleBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.OPTICS_MODULE_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        this.onBusLevelChanged(level);
    }

    /** Хук для gated-миксина Synaxis: отслеживаем активные модули. */
    protected void onBusLevelChanged(@Nullable Level level) {
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.onBusRemoved();
    }

    /** Хук для gated-миксина Synaxis. */
    protected void onBusRemoved() {
    }

    public float getOffsetX() {
        return this.offsetX;
    }

    public float getOffsetY() {
        return this.offsetY;
    }

    public float getOffsetZ() {
        return this.offsetZ;
    }

    public float getYaw() {
        if (this.yaw == 0.0f && this.getBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)) {
            return this.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot();
        }
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setOffsets(float x, float y, float z) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void setRotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Nullable
    public BlockState getSkin() {
        return this.skin;
    }

    public ItemStack getSkinItem() {
        return this.skinItem;
    }

    /** Устанавливает скин (null = сброс). Возвращает прежний предмет скина. */
    public ItemStack setSkin(@Nullable BlockState state, ItemStack item) {
        ItemStack previous = this.skinItem;
        this.skin = state;
        this.skinItem = state == null ? ItemStack.EMPTY : (item == null ? ItemStack.EMPTY : item);
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
        return previous;
    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("OffsetX", this.offsetX);
        tag.putFloat("OffsetY", this.offsetY);
        tag.putFloat("OffsetZ", this.offsetZ);
        tag.putFloat("Yaw", this.yaw);
        tag.putFloat("Pitch", this.pitch);
        tag.putUUID("SynaxisEndpointId", this.getSynaxisEndpointId());
        if (this.skin != null) {
            tag.put("SkinState", NbtUtils.writeBlockState(this.skin));
            tag.put("SkinItem", this.skinItem.saveOptional(registries));
        }
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.offsetX = tag.getFloat("OffsetX");
        this.offsetY = tag.getFloat("OffsetY");
        this.offsetZ = tag.getFloat("OffsetZ");
        this.yaw = tag.getFloat("Yaw");
        this.pitch = tag.getFloat("Pitch");
        this.synaxisEndpointId = tag.hasUUID("SynaxisEndpointId") ? tag.getUUID("SynaxisEndpointId") : UUID.randomUUID();
        this.skin = tag.contains("SkinState", (int)Tag.TAG_COMPOUND)
            ? NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("SkinState"))
            : null;
        if (this.skin != null && this.skin.isAir()) {
            this.skin = null;
        }
        this.skinItem = tag.contains("SkinItem", (int)Tag.TAG_COMPOUND)
            ? (ItemStack)ItemStack.parseOptional(registries, tag.getCompound("SkinItem"))
            : ItemStack.EMPTY;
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
