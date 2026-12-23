/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.network.registration.PayloadRegistrar
 */
package com.vestalihy.network;

import com.vestalihy.network.AimingPacket;
import com.vestalihy.network.LaunchPturPacket;
import com.vestalihy.network.MalyutkaSteerPacket;
import com.vestalihy.network.OpticsOffsetPacket;
import com.vestalihy.network.OpticsRotationPacket;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid="vestalihy", bus=EventBusSubscriber.Bus.MOD)
public class ModNetwork {
    public static final ResourceLocation AIMING_ID = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"aiming");
    public static final ResourceLocation OPTICS_OFFSET_ID = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"optics_offset");
    public static final ResourceLocation OPTICS_ROTATION_ID = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"optics_rotation");

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("vestalihy").versioned("1");
        registrar.playToServer(AimingPacket.TYPE, AimingPacket.STREAM_CODEC, AimingPacket::handle);
        registrar.playToServer(CycleOpticsPacket.TYPE, CycleOpticsPacket.STREAM_CODEC, CycleOpticsPacket::handle);
        registrar.playToServer(OpticsOffsetPacket.TYPE, OpticsOffsetPacket.STREAM_CODEC, OpticsOffsetPacket::handle);
        registrar.playToServer(OpticsRotationPacket.TYPE, OpticsRotationPacket.STREAM_CODEC, OpticsRotationPacket::handle);
        registrar.playToServer(LaunchPturPacket.TYPE, LaunchPturPacket.STREAM_CODEC, LaunchPturPacket::handle);
        registrar.playToServer(MalyutkaSteerPacket.TYPE, MalyutkaSteerPacket.STREAM_CODEC, MalyutkaSteerPacket::handle);
        registrar.playToServer(BallisticElevationPacket.TYPE, BallisticElevationPacket.STREAM_CODEC, BallisticElevationPacket::handle);
        registrar.playToServer(com.vestalihy.network.VerbaFirePacket.TYPE, com.vestalihy.network.VerbaFirePacket.STREAM_CODEC, com.vestalihy.network.VerbaFirePacket::handle);
        registrar.playToServer(com.vestalihy.network.VerbaReloadPacket.TYPE, com.vestalihy.network.VerbaReloadPacket.STREAM_CODEC, com.vestalihy.network.VerbaReloadPacket::handle);
        registrar.playToClient(WaterFailurePacket.TYPE, WaterFailurePacket.STREAM_CODEC, WaterFailurePacket::handle);
        registrar.playToClient(RangeMeasureRequestPacket.TYPE, RangeMeasureRequestPacket.STREAM_CODEC, RangeMeasureRequestPacket::handle);
        registrar.playToClient(ThermalVisionBusPacket.TYPE, ThermalVisionBusPacket.STREAM_CODEC, ThermalVisionBusPacket::handle);
        registrar.playToServer(RangeMeasureResultPacket.TYPE, RangeMeasureResultPacket.STREAM_CODEC, RangeMeasureResultPacket::handle);
        registrar.playToServer(EntityCalibrationPacket.TYPE, EntityCalibrationPacket.STREAM_CODEC, EntityCalibrationPacket::handle);
    }
}

