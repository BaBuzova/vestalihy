package com.vestalihy.compat;

import com.vestalihy.entity.SableAttachedEntity;
import dev.ryanhcode.sable.api.sublevel.SubLevelObserver;
import dev.ryanhcode.sable.neoforge.event.ForgeSableSubLevelContainerReadyEvent;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;

/** Removes attached Vestalihy entities before Sable can transfer them to the world. */
public final class SableAttachmentManager {
    private static final Set<SableAttachedEntity> TRACKED =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private SableAttachmentManager() {
    }

    public static void track(SableAttachedEntity entity) {
        TRACKED.add(entity);
    }

    @SubscribeEvent
    public static void onContainerReady(ForgeSableSubLevelContainerReadyEvent event) {
        if (!event.getLevel().isClientSide) {
            event.getContainer().addObserver(new RemovalObserver());
        }
    }

    private static final class RemovalObserver implements SubLevelObserver {
        @Override
        public void onSubLevelRemoved(SubLevel subLevel, SubLevelRemovalReason reason) {
            if (reason != SubLevelRemovalReason.REMOVED) {
                return;
            }

            UUID removedId = subLevel.getUniqueId();

            // The callback runs immediately before Sable's kickAllEntities().
            // Scan the plot itself so an entity is covered even when removal
            // happens before that entity's first server tick.
            ChunkPos minChunk = subLevel.getPlot().getChunkMin();
            ChunkPos maxChunk = subLevel.getPlot().getChunkMax();
            AABB plotBounds = new AABB(
                    minChunk.getMinBlockX(), subLevel.getLevel().getMinBuildHeight(), minChunk.getMinBlockZ(),
                    maxChunk.getMaxBlockX() + 1.0, subLevel.getLevel().getMaxBuildHeight(), maxChunk.getMaxBlockZ() + 1.0);
            List<net.minecraft.world.entity.Entity> entitiesInPlot = subLevel.getLevel().getEntitiesOfClass(
                    net.minecraft.world.entity.Entity.class, plotBounds);
            for (net.minecraft.world.entity.Entity entity : entitiesInPlot) {
                if (entity instanceof SableAttachedEntity || entity.getClass().getName().startsWith("com.vestalihy.entity")) {
                    entity.discard();
                    if (entity instanceof SableAttachedEntity sae) {
                        TRACKED.remove(sae);
                    }
                }
            }

            // Persisted UUID lookup is the independent fallback for attached
            // entities already known to Vestalihy but not returned by the plot
            // query (for example during an unusual lifecycle transition).
            Iterator<SableAttachedEntity> iterator = TRACKED.iterator();
            while (iterator.hasNext()) {
                SableAttachedEntity entity = iterator.next();
                if (entity.isRemoved()) {
                    iterator.remove();
                    continue;
                }

                UUID attachedId = entity.getSableSubLevelId();
                UUID currentId = SableHelper.getContainingSubLevelId(entity);
                if (removedId.equals(attachedId) || removedId.equals(currentId)) {
                    entity.discard();
                    iterator.remove();
                }
            }
        }
    }
}