package com.vestalihy.compat.synaxis;

import com.vestalihy.block.OpticsModuleBlockEntity;
import com.mojang.serialization.Codec;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentConfig;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentMemory;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentSchema;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentSemantics;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentType;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentTypeId;
import com.verr1.synaxis.foundation.cimulink.core.component.EmptyComponentMemory;
import com.verr1.synaxis.foundation.cimulink.core.component.EvalContext;
import com.verr1.synaxis.foundation.cimulink.core.component.ExecutionDomain;
import com.verr1.synaxis.foundation.cimulink.core.signal.InputPort;
import com.verr1.synaxis.foundation.cimulink.core.signal.OutputPort;
import com.verr1.synaxis.foundation.cimulink.core.signal.PortDef;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalReader;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalType;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalValue;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalWriter;
import com.verr1.synaxis.foundation.cimulink.game.endpoint.EndpointId;
import com.verr1.synaxis.foundation.state.SynaxisCodecs;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * Нативный компонент Circuit для оптического модуля Vestalihy.
 * Узел хранит EndpointId модуля, читает его выходы и посылает входы в PlantPort.
 */
public final class OpticsModuleComponent implements ComponentType {
    public static final ComponentTypeId ID = ComponentTypeId.of("vestalihy:optics_module");
    public static final OpticsModuleComponent INSTANCE = new OpticsModuleComponent();

    public static final InputPort THERMAL_VISION = new InputPort("thermal_vision");
    public static final InputPort RANGEFINDER = new InputPort("rangefinder");
    public static final InputPort TRACK_BLOCK = new InputPort("track_block");
    public static final OutputPort RANGE = new OutputPort("range");
    public static final OutputPort TARGET_POSITION = new OutputPort("target_position");

    private static final ComponentSchema SCHEMA = ComponentSchema.of(
            List.of(
                    PortDef.input(THERMAL_VISION.name(), SignalType.BOOLEAN),
                    PortDef.input(RANGEFINDER.name(), SignalType.BOOLEAN),
                    PortDef.input(TRACK_BLOCK.name(), SignalType.BOOLEAN)),
            List.of(
                    PortDef.output(RANGE.name(), SignalType.REAL),
                    PortDef.output(TARGET_POSITION.name(), SignalType.VEC3)));

    private OpticsModuleComponent() {
    }

    @Override
    public ComponentTypeId id() {
        return ID;
    }

    @Override
    public ComponentSchema schema(ComponentConfig config) {
        return SCHEMA;
    }

    @Override
    public ComponentConfig defaultConfig() {
        return Config.empty();
    }

    @Override
    public ComponentMemory createMemory(ComponentConfig config) {
        return EmptyComponentMemory.INSTANCE;
    }

    @Override
    public ComponentSemantics semantics(ComponentConfig config) {
        Map<String, Set<String>> dependencies = new LinkedHashMap<>();
        for (PortDef out : SCHEMA.outputs()) {
            dependencies.put(out.name(), Set.of());
        }
        return new ComponentSemantics(true, true, true, Set.of(ExecutionDomain.GAME_TICK), dependencies);
    }

    @Override
    public void evaluate(EvalContext ctx, ComponentConfig config, ComponentMemory memory,
                         SignalReader in, SignalWriter out) {
        Config cfg = config instanceof Config c ? c : Config.empty();
        EndpointId endpointId = EndpointId.of(resolveEndpoint(cfg));
        SignalValue range = ctx.services().readPlantOutput(ctx.domain(), endpointId, RANGE.name());
        SignalValue target = ctx.services().readPlantOutput(ctx.domain(), endpointId, TARGET_POSITION.name());
        out.write(RANGE, range != null ? range : SCHEMA.output(RANGE.name()).defaultValue());
        out.write(TARGET_POSITION, target != null ? target : SCHEMA.output(TARGET_POSITION.name()).defaultValue());
    }

    @Override
    public void step(EvalContext ctx, ComponentConfig config, ComponentMemory memory,
                     SignalReader in, SignalWriter out) {
        Config cfg = config instanceof Config c ? c : Config.empty();
        UUID endpoint = resolveEndpoint(cfg);
        if (Config.NIL.equals(endpoint)) return;
        EndpointId endpointId = EndpointId.of(endpoint);
        for (PortDef port : SCHEMA.inputs()) {
            SignalValue value = in.read(new InputPort(port.name()));
            if (value == null) continue;
            ctx.services().writePlantInput(ctx.domain(), endpointId, port.name(), value, ctx.tick());
        }
    }

    /** Если узел не привязан — берём первый активный оптический модуль. */
    private static UUID resolveEndpoint(Config cfg) {
        if (cfg.endpointId() != null && !Config.NIL.equals(cfg.endpointId())) {
            return cfg.endpointId();
        }
        return OpticsModuleBusState.modules().stream()
                .findFirst()
                .map(OpticsModuleBlockEntity::getSynaxisEndpointId)
                .orElse(Config.NIL);
    }

    /** Конфиг узла: стабильный EndpointId оптического модуля + его позиция. */
    public record Config(UUID endpointId, BlockPos pos) implements ComponentConfig {
        public static final UUID NIL = new UUID(0L, 0L);
        public static final Config EMPTY = new Config(NIL, BlockPos.ZERO);

        public static final Codec<Config> CODEC =
                SynaxisCodecs.COMPOUND_TAG_CODEC.xmap(Config::fromTag, Config::toTag);

        public static Config empty() {
            return EMPTY;
        }

        public static CompoundTag toTag(Config config) {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("endpoint_id", config.endpointId() == null ? NIL : config.endpointId());
            BlockPos pos = config.pos() == null ? BlockPos.ZERO : config.pos();
            tag.putInt("x", pos.getX());
            tag.putInt("y", pos.getY());
            tag.putInt("z", pos.getZ());
            return tag;
        }

        public static Config fromTag(CompoundTag tag) {
            UUID id = tag.hasUUID("endpoint_id") ? tag.getUUID("endpoint_id") : NIL;
            BlockPos pos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
            return new Config(id, pos);
        }
    }
}
