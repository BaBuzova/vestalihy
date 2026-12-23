package com.vestalihy.compat.synaxis;

import com.vestalihy.block.OpticsModuleBlockEntity;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentRegistry;
import com.verr1.synaxis.foundation.cimulink.game.circuit.ComponentConfigCodecs;
import com.verr1.synaxis.foundation.cimulink.game.endpoint.EndpointId;
import com.verr1.synaxis.foundation.cimulink.game.runtime.CimulinkLevelRuntime;
import com.verr1.synaxis.foundation.cimulink.game.runtime.CimulinkWorldRuntimes;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Точка входа Synaxis-совместимости. Загружается только если мод есть. */
public final class SynaxisCompatSetup {
    private static boolean registered = false;

    private SynaxisCompatSetup() {
    }

    public static void register() {
        if (registered) return;
        registered = true;
        ComponentRegistry registry = CimulinkWorldRuntimes.componentRegistry();
        if (registry.get(OpticsModuleComponent.ID).isEmpty()) {
            registry.register(OpticsModuleComponent.INSTANCE);
        }
        if (!ComponentConfigCodecs.canPersist(OpticsModuleComponent.ID)) {
            ComponentConfigCodecs.register(OpticsModuleComponent.ID,
                    OpticsModuleComponent.Config.CODEC, OpticsModuleComponent.Config::empty);
        }
        NeoForge.EVENT_BUS.addListener(SynaxisCompatSetup::onServerTick);
    }

    /** Каждый тик обновляем PlantPort'ы всех активных модулей, иначе Synaxis их вычистит. */
    private static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            CimulinkLevelRuntime runtime = CimulinkWorldRuntimes.forLevel(level);
            for (OpticsModuleBlockEntity module : OpticsModuleBusState.modules()) {
                if (module.isRemoved() || module.getLevel() != level) continue;
                EndpointId id = EndpointId.of(module.getSynaxisEndpointId());
                runtime.registerPlantPort(new OpticsModulePlantPort(module, id));
            }
        }
    }
}
