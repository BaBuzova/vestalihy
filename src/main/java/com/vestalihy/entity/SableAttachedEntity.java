package com.vestalihy.entity;

import com.vestalihy.compat.SableAttachmentManager;
import com.vestalihy.compat.SableHelper;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Base for stationary entities that are owned by a Sable sub-level. */
public abstract class SableAttachedEntity extends Entity {
    private static final String SABLE_SUB_LEVEL_TAG = "VestalihySableSubLevel";

    @Nullable
    private UUID sableSubLevelId;

    protected SableAttachedEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        // The current containing plot is authoritative. This also remaps a
        // UUID copied from the source when Sable Schematic places a blueprint.
        UUID currentSubLevelId = SableHelper.getContainingSubLevelId(this);
        if (currentSubLevelId != null) {
            this.sableSubLevelId = currentSubLevelId;
        } else if (this.sableSubLevelId != null && SableHelper.isAvailable()) {
            this.discard();
            return;
        }
        SableAttachmentManager.track(this);
    }

    @Nullable
    public final UUID getSableSubLevelId() {
        return this.sableSubLevelId;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.sableSubLevelId = tag.hasUUID(SABLE_SUB_LEVEL_TAG)
                ? tag.getUUID(SABLE_SUB_LEVEL_TAG)
                : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.sableSubLevelId != null) {
            tag.putUUID(SABLE_SUB_LEVEL_TAG, this.sableSubLevelId);
        }
    }
}