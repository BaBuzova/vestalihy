package com.vestalihy.compat.synaxis;

import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.compat.SableClipHelper;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.InvarMGuidance;
import com.vestalihy.network.RangeMeasureRequestPacket;
import com.vestalihy.network.ThermalVisionBusPacket;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentSchema;
import com.verr1.synaxis.foundation.cimulink.core.component.ComponentTypeId;
import com.verr1.synaxis.foundation.cimulink.core.component.ExecutionDomain;
import com.verr1.synaxis.foundation.cimulink.core.signal.PortDef;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalType;
import com.verr1.synaxis.foundation.cimulink.core.signal.SignalValue;
import com.verr1.synaxis.foundation.cimulink.game.body.GameThreadPlantPort;
import com.verr1.synaxis.foundation.cimulink.game.endpoint.EndpointAddress;
import com.verr1.synaxis.foundation.cimulink.game.endpoint.EndpointId;
import com.verr1.synaxis.foundation.physics.SynaxisPhysics;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * PlantPort оптического модуля Vestalihy для шины Bus/Circuit Synaxis.
 * Регистрируется через PlantPortProvider (Plant Proxy сам находит модуль и
 * обновляет порт каждый серверный тик).
 */
public final class OpticsModulePlantPort implements GameThreadPlantPort {
    public static final ComponentTypeId TYPE = OpticsModuleComponent.ID;
    public static final ComponentSchema SCHEMA = ComponentSchema.of(
            List.of(
                    PortDef.input("thermal_vision", SignalType.BOOLEAN),
                    PortDef.input("rangefinder", SignalType.BOOLEAN),
                    PortDef.input("track_block", SignalType.BOOLEAN)),
            List.of(
                    PortDef.output("range", SignalType.REAL),
                    PortDef.output("target_position", SignalType.VEC3)));

    private final OpticsModuleBlockEntity module;
    private final EndpointId endpointId;
    private final AtomicBoolean thermalHigh = new AtomicBoolean();
    private final AtomicBoolean rangeHigh = new AtomicBoolean();
    private final AtomicBoolean trackHigh = new AtomicBoolean();

    public OpticsModulePlantPort(OpticsModuleBlockEntity module, EndpointId endpointId) {
        this.module = module;
        this.endpointId = endpointId;
    }

    @Override
    public EndpointId endpointId() {
        return this.endpointId;
    }

    @Override
    public EndpointAddress address() {
        Level level = this.module.getLevel();
        if (level == null) {
            return EndpointAddress.of((ResourceKey<Level>)Level.OVERWORLD, this.module.getBlockPos());
        }
        return EndpointAddress.of(level, this.module.getBlockPos()).withBody(SynaxisPhysics.bodyAt(level, this.module.getBlockPos()));
    }

    @Override
    public String deviceName() {
        return "OpticsModule";
    }

    @Override
    public ComponentTypeId componentType() {
        return TYPE;
    }

    @Override
    public ComponentSchema schema() {
        return SCHEMA;
    }

    @Override
    public boolean supportsDomain(ExecutionDomain domain) {
        return domain == ExecutionDomain.GAME_TICK;
    }

    @Override
    public void applyInput(String port, SignalValue value) {
        if (!(value instanceof SignalValue.Bool bool)) return;
        switch (port) {
            case "thermal_vision" -> {
                if (risingEdge(this.thermalHigh, bool.value())) {
                    broadcast(new ThermalVisionBusPacket(this.module.getBlockPos(), bool.value()));
                }
            }
            case "rangefinder" -> {
                if (risingEdge(this.rangeHigh, bool.value())) {
                    broadcast(new RangeMeasureRequestPacket(this.module.getBlockPos()));
                }
            }
            case "track_block" -> {
                if (risingEdge(this.trackHigh, bool.value())) {
                    trackBlock();
                }
            }
            default -> {
            }
        }
    }

    @Override
    public SignalValue readOutput(String port) {
        if ("range".equals(port)) {
            return new SignalValue.Real((double)this.module.getBusRange());
        }
        if ("target_position".equals(port)) {
            BlockPos pos = this.module.getTrackedBlockPos();
            if (pos == null) {
                return new SignalValue.Vec3(0.0, 0.0, 0.0);
            }
            Vec3 center = Vec3.atCenterOf((net.minecraft.core.Vec3i)pos);
            return new SignalValue.Vec3(center.x, center.y, center.z);
        }
        return null;
    }

    private void broadcast(net.minecraft.network.protocol.common.custom.CustomPacketPayload packet) {
        Level level = this.module.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return;
        for (ServerPlayer player : serverLevel.players()) {
            PacketDistributor.sendToPlayer(player, packet);
        }
    }

    /** Серверный захват блока по лучу модуля (аналог track_block у Camera). */
    private void trackBlock() {
        Level level = this.module.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return;
        BlockPos pos = this.module.getBlockPos();
        BlockState state = this.module.getBlockState();
        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING)
                : Direction.NORTH;
        Vec3 localEye = Vec3.atCenterOf((net.minecraft.core.Vec3i)pos)
                .add(this.module.getOffsetX(), this.module.getOffsetY(), this.module.getOffsetZ())
                .add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.5));
        Vec3 localLook = InvarMGuidance.calculateLookVector(this.module.getYaw(), this.module.getPitch());
        Vec3 start = localEye;
        Vec3 end = localEye.add(localLook.scale(1000.0));
        Object subLevel = SableHelper.getSubLevelManagingPos(level, pos);
        if (subLevel != null) {
            start = SableHelper.sublevelToWorld(subLevel, localEye);
            end = SableHelper.sublevelToWorld(subLevel, end);
        }
        SableClipHelper.ClipResult result = SableClipHelper.multiFrameClipDetailed(serverLevel, start, end, false);
        if (result.hit().getType() != HitResult.Type.MISS) {
            this.module.setTrackedBlockPos(result.hit().getBlockPos().immutable());
        }
    }

    private static boolean risingEdge(AtomicBoolean previousHigh, boolean currentHigh) {
        if (!currentHigh) {
            previousHigh.set(false);
            return false;
        }
        return previousHigh.compareAndSet(false, true);
    }
}
