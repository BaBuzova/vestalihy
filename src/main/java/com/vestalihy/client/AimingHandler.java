/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.shaders.Uniform
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.logging.LogUtils
 *  com.vestalihy.block.AimingBlock
 *  com.vestalihy.block.AimingBlockEntity
 *  com.vestalihy.block.CommanderScopeBlock
 *  com.vestalihy.block.CommanderScopeBlockEntity
 *  com.vestalihy.block.OpticsModuleBlock
 *  com.vestalihy.block.OpticsModuleBlockEntity
 *  com.vestalihy.block.ScopeType
 *  com.vestalihy.client.FireControlSystem
 *  com.vestalihy.client.Keybinds
 *  com.vestalihy.client.ScopeHudRenderer
 *  com.vestalihy.client.ScopeHudRenderer$CannonsState
 *  com.vestalihy.client.ScopeHudRenderer$TargetMeasurement
 *  com.vestalihy.client.gui.OpticsModuleScreen
 *  com.vestalihy.client.render.VeilCompat
 *  com.vestalihy.compat.CBCHelper
 *  com.vestalihy.compat.SableHelper
 *  com.vestalihy.entity.PeriscopeEntity
 *  com.vestalihy.network.AimingPacket
 *  com.vestalihy.network.BallisticElevationPacket
 *  com.vestalihy.network.CycleOpticsPacket
 *  com.vestalihy.network.LaunchPturPacket
 *  com.vestalihy.network.MalyutkaSteerPacket
 *  com.vestalihy.network.OpticsRotationPacket
 *  com.vestalihy.registry.ModSounds
 *  dev.ryanhcode.sable.companion.math.Pose3dc
 *  dev.ryanhcode.sable.sublevel.SubLevel
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.player.Input
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.PostChain
 *  net.minecraft.client.renderer.PostPass
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.bus.api.EventPriority
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Post
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Pre
 *  net.neoforged.neoforge.client.event.InputEvent$Key
 *  net.neoforged.neoforge.client.event.InputEvent$MouseButton$Pre
 *  net.neoforged.neoforge.client.event.MovementInputUpdateEvent
 *  net.neoforged.neoforge.client.event.RenderFrameEvent$Pre
 *  net.neoforged.neoforge.client.event.RenderGuiLayerEvent$Pre
 *  net.neoforged.neoforge.client.event.RenderHandEvent
 *  net.neoforged.neoforge.client.event.ViewportEvent$ComputeFogColor
 *  net.neoforged.neoforge.client.event.ViewportEvent$ComputeFov
 *  net.neoforged.neoforge.client.gui.VanillaGuiLayers
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$LeftClickBlock
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.neoforged.neoforge.network.PacketDistributor
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.slf4j.Logger
 */
package com.vestalihy.client;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.block.ScopeType;
import com.vestalihy.client.FireControlSystem;
import com.vestalihy.client.Keybinds;
import com.vestalihy.client.ScopeHudRenderer;
import com.vestalihy.client.gui.OpticsModuleScreen;
import com.vestalihy.client.gui.EntityCalibrationScreen;
import com.vestalihy.client.render.VeilCompat;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.CalibratableEntity;
import com.vestalihy.entity.PeriscopeEntity;
import com.vestalihy.network.AimingPacket;
import com.vestalihy.network.BallisticElevationPacket;
import com.vestalihy.network.CycleOpticsPacket;
import com.vestalihy.network.LaunchPturPacket;
import com.vestalihy.network.MalyutkaSteerPacket;
import com.vestalihy.network.OpticsRotationPacket;
import com.vestalihy.registry.ModSounds;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class AimingHandler {
    private static final float MIN_ZOOM = 1.0f;
    private static final float MAX_ZOOM = 4.0f;
    private static final float ZOOM_SCROLL_MULTIPLIER = 2.0f;
    private static final long SCROLL_COOLDOWN_MS = 100L;
    private static final float COMMANDER_CAMERA_FORWARD_OFFSET = 0.65f;
    private static final double CAMERA_BLOCK_OFFSET_NEAR = 1.5;
    private static final double CAMERA_BLOCK_OFFSET_FAR = 2.5;
    private static final float COMMANDER_MAX_PITCH = 30.0f;
    private static final float ROTATION_SEND_EPSILON = 0.02f;
    private static final long KEY_T_RESET_HOLD_MS = 500L;
    private static final long PTUR_LAUNCH_COOLDOWN_MS = 1000L;
    private static final double PERISCOPE_MAX_DISTANCE_SQR = 256.0;
    private static final long HOT_PATH_DEBUG_LOG_INTERVAL_MS = 5000L;
    private static final int MAX_MOUNT_OFFSET_ENTRIES = 1024;
    private static final float DEG_TO_RAD = (float)Math.PI / 180;
    private static boolean isAiming = false;
    private static boolean thermalVisionActive = false;
    private static BlockPos cannonMountPos = null;
    private static BlockPos aimingBlockPos = null;
    private static BlockPos lastAimingBlockPos = null;
    private static Direction aimingFacing = Direction.NORTH;
    private static float zoomLevel = 1.0f;
    private static ResourceLocation currentScopeTexture = null;
    private static ScopeType currentScopeType = null;
    private static boolean wasThermalActive = false;
    private static BlockPos opticsModulePos = null;
    private static Direction opticsModuleFacing = Direction.NORTH;
    private static List<BlockPos> opticsModuleList = List.of();
    private static int opticsIndex = 0;
    private static long lastScrollTime = 0L;
    private static int savedHotbarSlot = -1;
    private static float savedPlayerYaw = 0.0f;
    private static float savedPlayerPitch = 0.0f;
    private static boolean hasSavedPlayerRotation = false;
    private static boolean isCommanderScope = false;
    private static float lastSentYaw = 0.0f;
    private static float lastSentPitch = 0.0f;
    private static PeriscopeEntity activePeriscope = null;
    private static PeriscopeEntity lastPeriscope = null;
    private static SimpleSoundInstance thermalBackground = null;
    private static ScheduledExecutorService thermalScheduler = null;
    private static boolean sosnauNight = false;
    private static boolean rangeFired = false;
    private static int lastRangeMeters = 0;
    private static long lastRangeFireTime = 0L;
    private static boolean lastSteerActive = false;
    private static float currentBallisticPitchOffset = 0.0f;
    private static float targetBallisticPitchOffset = 0.0f;
    private static float appliedBallisticPitch = 0.0f;
    private static float currentReticleOffsetX = 0.0f;
    private static float targetReticleOffsetX = 0.0f;
    private static long keyTHeldStartTime = 0L;
    private static boolean keyTResetTriggered = false;
    private static final Map<BlockPos, Float> mountBallisticOffsets = new HashMap<BlockPos, Float>();
    private static Field postChainPassesField = null;
    private static boolean postChainPassesResolved = false;
    private static Field postPassEffectField = null;
    private static boolean postPassEffectResolved = false;
    private static boolean minimapApisResolved = false;
    private static boolean xaeroAvailable = false;
    private static Object xaeroSettings = null;
    private static Field xaeroMinimapField = null;
    private static boolean journeymapAvailable = false;
    private static Object journeymapClient = null;
    private static Method journeymapSetUiVisibleMethod = null;
    private static long lastHotPathDebugLog = 0L;
    public static long lastLaunchTime = 0L;

    public static PeriscopeEntity getActivePeriscope() {
        return activePeriscope;
    }

    public static void startAimingPeriscope(PeriscopeEntity periscope) {
        Minecraft mc = Minecraft.getInstance();
        isAiming = true;
        if (mc.player != null) {
            savedHotbarSlot = mc.player.getInventory().selected;
            savedPlayerYaw = mc.player.getYRot();
            savedPlayerPitch = mc.player.getXRot();
            hasSavedPlayerRotation = true;
        }

        activePeriscope = periscope;
        lastPeriscope = periscope;
        zoomLevel = 1.0f;
        currentScopeType = ScopeType.PERISCOPE;
        currentScopeTexture = currentScopeType.getVignetteTexture(false, 1);
        isCommanderScope = false;
        thermalVisionActive = false;
        if (mc.level != null && mc.player != null) {
            AimingHandler.setMinimapVisible(false);
            AimingHandler.updateShaderEffect();
            float targetYaw = periscope.getRenderYaw();
            Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)periscope.blockPosition());
            if (subLevel != null) {
                float[] worldRots = SableHelper.getWorldRotations((Object)subLevel, (float)targetYaw, (float)0.0f);
                targetYaw = worldRots[0];
            }
            mc.player.setYRot(targetYaw);
            mc.player.yRotO = targetYaw;
            mc.player.setXRot(0.0f);
            mc.player.xRotO = 0.0f;
            mc.player.yHeadRot = targetYaw;
            mc.player.yHeadRotO = targetYaw;
            lastSentYaw = targetYaw;
            lastSentPitch = 0.0f;
        }
    }

    public static boolean isAiming() {
        return isAiming;
    }

    public static boolean isThermalVisionActive() {
        return thermalVisionActive && isAiming;
    }

    public static boolean isCommanderScope() {
        return isCommanderScope;
    }

    public static BlockPos getAimingBlockPos() {
        return aimingBlockPos;
    }

    public static BlockPos getOpticsModulePos() {
        return opticsModulePos;
    }

    public static BlockPos getCannonMountPos() {
        return cannonMountPos;
    }

    public static float getCurrentReticleOffsetX() {
        return currentReticleOffsetX;
    }

    public static float getTargetReticleOffsetX() {
        return targetReticleOffsetX;
    }

    public static void setTargetReticleOffsetX(float value) {
        targetReticleOffsetX = value;
    }

    private static Direction getCameraForward(Direction blockFacing) {
        return blockFacing.getOpposite();
    }

    private static float getCannonMountYaw(Level level, BlockEntity be, BlockPos mountPos, float partialTicks) {
        if (be == null || level == null || mountPos == null) {
            return 0.0f;
        }
        if (CBCHelper.isCompactCannonMount((BlockEntity)be)) {
            float yaw = CBCHelper.getYawOffset((BlockEntity)be, (float)partialTicks);
            Object targetSubLevel = SableHelper.getSubLevelManagingPos((Level)level, (BlockPos)mountPos);
            if (targetSubLevel != null) {
                float[] shipRots = SableHelper.getWorldRotations((Object)targetSubLevel, (float)0.0f, (float)0.0f, (float)partialTicks);
                yaw -= shipRots[0];
            }
            return yaw;
        }
        try {
            BlockState state = SableHelper.getBlockStateSafely((Level)level, (BlockPos)mountPos);
            if (state.hasProperty((Property)BlockStateProperties.HORIZONTAL_FACING)) {
                return ((Direction)state.getValue((Property)BlockStateProperties.HORIZONTAL_FACING)).toYRot();
            }
        }
        catch (Throwable t) {
        }
        return CBCHelper.getYawOffset((BlockEntity)be, (float)partialTicks);
    }

    private static float resolveCannonYaw(BlockEntity be, BlockState mountState, float partialTicks) {
        float yaw = CBCHelper.getYawOffset((BlockEntity)be, (float)partialTicks);
        if (mountState != null && mountState.hasProperty((Property)BlockStateProperties.HORIZONTAL_FACING)) {
            Direction mountFacing = (Direction)mountState.getValue((Property)BlockStateProperties.HORIZONTAL_FACING);
            if (CBCHelper.isCompactCannonMount((BlockEntity)be)) {
                if (mountFacing == Direction.SOUTH || mountFacing == Direction.NORTH) {
                    yaw += 180.0f;
                }
            } else {
                yaw += 180.0f;
            }
        }
        return yaw;
    }

    private static boolean shouldFollowCannonYaw(BlockState mountState) {
        return true;
    }

    private static boolean validateOpticsModule(Minecraft mc) {
        opticsModulePos = null;
        opticsModuleFacing = Direction.NORTH;
        if (mc.level == null || opticsModuleList.isEmpty()) {
            return false;
        }
        BlockPos modulePos = opticsModuleList.get(opticsIndex = Math.floorMod(opticsIndex, opticsModuleList.size()));
        BlockState moduleState = SableHelper.getBlockStateSafely((Level)mc.level, (BlockPos)modulePos);
        if (moduleState.getBlock() instanceof OpticsModuleBlock) {
            opticsModulePos = modulePos;
            opticsModuleFacing = (Direction)moduleState.getValue((Property)OpticsModuleBlock.FACING);
            return true;
        }
        return false;
    }

    private static void cycleOpticsModule() {
        if (opticsModuleList.size() < 2) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        for (int step = 0; step < opticsModuleList.size(); ++step) {
            opticsIndex = Math.floorMod(opticsIndex + 1, opticsModuleList.size());
            if (!AimingHandler.validateOpticsModule(mc)) continue;
            float targetYaw = opticsModuleFacing.toYRot();
            if (mc.player != null) {
                mc.player.setYRot(targetYaw);
                mc.player.yRotO = targetYaw;
                mc.player.setXRot(0.0f);
                mc.player.xRotO = 0.0f;
                mc.player.yHeadRot = targetYaw;
                mc.player.yHeadRotO = targetYaw;
            }
            lastSentYaw = targetYaw;
            lastSentPitch = 0.0f;
            PacketDistributor.sendToServer((CustomPacketPayload)new OpticsRotationPacket(opticsModulePos, 0.0f, 0.0f), (CustomPacketPayload[])new CustomPacketPayload[0]);
            if (aimingBlockPos != null) {
                PacketDistributor.sendToServer((CustomPacketPayload)new CycleOpticsPacket(aimingBlockPos), (CustomPacketPayload[])new CustomPacketPayload[0]);
            }
            return;
        }
    }

    public static void startAiming(BlockPos blockPos, BlockPos mountPos, Direction facing, Vec3 hitPos, ScopeType scopeType, List<BlockPos> moduleList) {
        Minecraft mc = Minecraft.getInstance();
        isAiming = true;
        if (mc.player != null) {
            savedHotbarSlot = mc.player.getInventory().selected;
            savedPlayerYaw = mc.player.getYRot();
            savedPlayerPitch = mc.player.getXRot();
            hasSavedPlayerRotation = true;
        }

        cannonMountPos = mountPos;
        if (mountPos != null) {
            targetBallisticPitchOffset = appliedBallisticPitch = mountBallisticOffsets.getOrDefault(mountPos, Float.valueOf(0.0f)).floatValue();
            currentBallisticPitchOffset = appliedBallisticPitch;
        } else {
            appliedBallisticPitch = 0.0f;
            targetBallisticPitchOffset = 0.0f;
            currentBallisticPitchOffset = 0.0f;
        }
        aimingBlockPos = blockPos;
        aimingFacing = facing;
        zoomLevel = 1.0f;
        rangeFired = false;
        currentScopeType = scopeType;
        currentScopeTexture = scopeType.getVignetteTexture(false, 1);
        opticsModuleList = moduleList == null ? List.of() : List.copyOf(moduleList);
        opticsIndex = 0;
        if (mc.level != null) {
            int serverActive;
            BlockEntity scopeBe = SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)blockPos);
            if (scopeBe instanceof AimingBlockEntity) {
                AimingBlockEntity a = (AimingBlockEntity)scopeBe;
                serverActive = a.getActiveOpticsIndex();
            } else if (scopeBe instanceof CommanderScopeBlockEntity) {
                CommanderScopeBlockEntity s = (CommanderScopeBlockEntity)scopeBe;
                serverActive = s.getActiveOpticsIndex();
            } else {
                serverActive = 0;
            }
            if (!opticsModuleList.isEmpty()) {
                opticsIndex = Math.floorMod(serverActive, opticsModuleList.size());
            }
        }
        AimingHandler.validateOpticsModule(mc);
        if (currentScopeType == ScopeType.BTR) {
            thermalVisionActive = false;
        }
        boolean bl = isCommanderScope = scopeType == ScopeType.COMMANDER;
        if (isCommanderScope) {
            cannonMountPos = null;
        }
        if (opticsModulePos == null && currentScopeType != ScopeType.COMMANDER) {
            thermalVisionActive = false;
        }
        if (mc.level != null && mc.player != null) {
            AimingHandler.setMinimapVisible(false);
            AimingHandler.updateShaderEffect();
            float targetYaw = opticsModulePos != null ? opticsModuleFacing.toYRot() : aimingFacing.toYRot();
            float targetPitch = 0.0f;
            try {
                BlockEntity be;
                BlockEntity blockEntity = be = cannonMountPos != null ? SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)cannonMountPos) : null;
                if (be != null && CBCHelper.isCannonMount((BlockEntity)be) && CBCHelper.isRunning((BlockEntity)be)) {
                    targetPitch = CBCHelper.getPitchOffset((BlockEntity)be, (float)1.0f);
                    targetYaw = AimingHandler.getCannonMountYaw((Level)mc.level, be, cannonMountPos, 1.0f);
                }
            }
            catch (Throwable t) {
            }
            mc.player.setYRot(targetYaw);
            mc.player.yRotO = targetYaw;
            mc.player.setXRot(targetPitch);
            mc.player.xRotO = targetPitch;
            mc.player.yHeadRot = targetYaw;
            mc.player.yHeadRotO = targetYaw;
            lastSentYaw = targetYaw;
            lastSentPitch = targetPitch;
        }
        PacketDistributor.sendToServer((CustomPacketPayload)new AimingPacket(mountPos, blockPos, true), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    public static void stopAiming() {
        if (!isAiming) {
            return;
        }
        isAiming = false;
        if (activePeriscope != null) {
            lastPeriscope = activePeriscope;
        }
        activePeriscope = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            AimingHandler.setMinimapVisible(true);
        }
        if (VeilCompat.shouldBypassVanillaShader()) {
            VeilCompat.disableThermalPipeline();
        } else if (mc.gameRenderer.currentEffect() != null) {
            mc.gameRenderer.shutdownEffect();
        }
        if (mc.getConnection() != null) {
            if (opticsModulePos != null) {
                PacketDistributor.sendToServer((CustomPacketPayload)new OpticsRotationPacket(opticsModulePos, 0.0f, 0.0f), (CustomPacketPayload[])new CustomPacketPayload[0]);
            }
            PacketDistributor.sendToServer((CustomPacketPayload)new AimingPacket(cannonMountPos, aimingBlockPos, false), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        wasThermalActive = false;
        if (thermalBackground != null && mc.getSoundManager() != null) {
            mc.getSoundManager().stop((SoundInstance)thermalBackground);
        }
        thermalBackground = null;
        if (cannonMountPos != null) {
            if (mountBallisticOffsets.size() >= 1024) {
                mountBallisticOffsets.clear();
            }
            mountBallisticOffsets.put(cannonMountPos, Float.valueOf(appliedBallisticPitch));
        }
        cannonMountPos = null;
        lastAimingBlockPos = aimingBlockPos;
        aimingBlockPos = null;
        // Возвращаем игроку его поворот до входа в прицел, чтобы при принудительном
        // выходе (в т.ч. на спавне, пока клиент не подгрузил данные) не оставаться
        // развёрнутым в произвольный facing блока/оптики.
        if (hasSavedPlayerRotation && mc.player != null) {
            mc.player.setYRot(savedPlayerYaw);
            mc.player.yRotO = savedPlayerYaw;
            mc.player.setXRot(savedPlayerPitch);
            mc.player.xRotO = savedPlayerPitch;
            mc.player.yHeadRot = savedPlayerYaw;
            mc.player.yHeadRotO = savedPlayerYaw;
            hasSavedPlayerRotation = false;
        }
        savedHotbarSlot = -1;
        currentScopeType = null;
        currentScopeTexture = null;
        opticsModulePos = null;
        opticsModuleFacing = Direction.NORTH;
        aimingFacing = Direction.NORTH;
        opticsModuleList = List.of();
        opticsIndex = 0;
        isCommanderScope = false;
        currentBallisticPitchOffset = 0.0f;
        targetBallisticPitchOffset = 0.0f;
        appliedBallisticPitch = 0.0f;
        currentReticleOffsetX = 0.0f;
        targetReticleOffsetX = 0.0f;
        rangeFired = false;
        lastRangeMeters = 0;
    }

    public static void tryReenterLastPeriscope() {
        Minecraft mc = Minecraft.getInstance();
        if (isAiming || mc.player == null || mc.level == null || lastPeriscope == null) {
            return;
        }
        PeriscopeEntity periscope = lastPeriscope;
        if (!periscope.isAlive()) {
            return;
        }
        // Перископ может стоять на корабле Sable: его позиция — локальная для саблевеля,
        // поэтому переводим её в мировые координаты так же, как для прицелов.
        Vec3 eye = periscope.getEyePosition(0.0f);
        Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, periscope.blockPosition());
        if (subLevel != null) {
            eye = SableHelper.sublevelToWorld(subLevel, eye, 0.0f);
        }
        if (mc.player.position().distanceTo(eye) > 4.0) {
            return;
        }
        AimingHandler.startAimingPeriscope(periscope);
    }

    public static void tryReenterLastScope() {
        ScopeType scopeType;
        Minecraft mc = Minecraft.getInstance();
        if (isAiming || mc.player == null || mc.level == null || lastAimingBlockPos == null) {
            return;
        }
        ClientLevel level = mc.level;
        BlockPos pos = lastAimingBlockPos;
        BlockState state = SableHelper.getBlockStateSafely((Level)level, mc.player, (BlockPos)pos);
        Block block = state.getBlock();
        if (block instanceof AimingBlock) {
            AimingBlock aimingBlock = (AimingBlock)block;
            scopeType = aimingBlock.getScopeType();
        } else if (block instanceof CommanderScopeBlock) {
            scopeType = ScopeType.COMMANDER;
        } else {
            lastAimingBlockPos = null;
            return;
        }
        Vec3 center = Vec3.atCenterOf((Vec3i)pos);
        Object subLevel = SableHelper.getSubLevelManagingPos((Level)level, (BlockPos)pos);
        if (subLevel != null) {
            center = SableHelper.sublevelToWorld((Object)subLevel, (Vec3)center);
        }
        if (mc.player.position().distanceTo(center) > 4.0) {
            return;
        }
        BlockEntity be = SableHelper.getBlockEntitySafely((Level)level, (BlockPos)pos);
        BlockPos mountPos = null;
        List<BlockPos> modules = List.of();
        if (be instanceof AimingBlockEntity) {
            AimingBlockEntity aimingBE = (AimingBlockEntity)be;
            mountPos = aimingBE.getCannonMountPos();
            // Клиент читает список, но не удаляет из него модули (иначе рассинхрон с сервером).
            modules = new ArrayList(aimingBE.getOpticsModuleList());
        } else if (be instanceof CommanderScopeBlockEntity) {
            CommanderScopeBlockEntity scopeBE = (CommanderScopeBlockEntity)be;
            modules = new ArrayList(scopeBE.getOpticsModuleList());
        }
        if (mountPos == null && CBCHelper.isAvailable()) {
            mountPos = CBCHelper.findNearbyCannonMount((Level)level, (BlockPos)pos);
        }
        Direction facing = state.hasProperty((Property)BlockStateProperties.HORIZONTAL_FACING) ? (Direction)state.getValue((Property)BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
        AimingHandler.startAiming(pos, mountPos, facing, center, scopeType, modules);
    }

    private static void updateShaderEffect() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) {
            return;
        }
        if (thermalVisionActive) {
            if (VeilCompat.shouldBypassVanillaShader()) {
                VeilCompat.enableThermalPipeline();
            } else {
                mc.gameRenderer.loadEffect(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"shaders/post/thermal.json"));
            }
            if (!wasThermalActive) {
                mc.player.playSound((SoundEvent)ModSounds.THERMAL_ON.get(), 1.0f, 1.0f);
                wasThermalActive = true;
                thermalBackground = new SimpleSoundInstance(((SoundEvent)ModSounds.FONTS.get()).getLocation(), SoundSource.MASTER, 1.0f, 1.0f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
                if (thermalScheduler == null || thermalScheduler.isShutdown()) {
                    thermalScheduler = Executors.newSingleThreadScheduledExecutor();
                    thermalScheduler.scheduleAtFixedRate(() -> {
                        if (thermalVisionActive && mc.getSoundManager() != null && thermalBackground != null) {
                            mc.getSoundManager().play((SoundInstance)thermalBackground);
                        } else {
                            thermalScheduler.shutdown();
                        }
                    }, 0L, 3L, TimeUnit.SECONDS);
                }
            }
        } else {
            if (VeilCompat.shouldBypassVanillaShader()) {
                VeilCompat.disableThermalPipeline();
            } else {
                mc.gameRenderer.shutdownEffect();
            }
            if (wasThermalActive) {
                mc.player.playSound((SoundEvent)ModSounds.THERMAL_OFF.get(), 1.0f, 1.0f);
                wasThermalActive = false;
                if (thermalBackground != null) {
                    mc.getSoundManager().stop((SoundInstance)thermalBackground);
                    thermalBackground = null;
                }
                if (thermalScheduler != null && !thermalScheduler.isShutdown()) {
                    thermalScheduler.shutdown();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        if (!isAiming) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyShift.isDown()) {
            AimingHandler.stopAiming();
            mc.options.keyShift.setDown(false);
            while (mc.options.keyShift.consumeClick()) {
            }
        }
    }

    public static void clampRotation(LocalPlayer player) {
        if (activePeriscope == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        player.setXRot(0.0f);
        player.xRotO = 0.0f;
        float baseYaw = activePeriscope.getRenderYaw();
        Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)activePeriscope.blockPosition());
        if (subLevel != null) {
            float[] worldRots = SableHelper.getWorldRotations((Object)subLevel, (float)baseYaw, (float)0.0f);
            baseYaw = worldRots[0];
        }
        if (activePeriscope.isArc()) {
            float wrappedDiff = Mth.wrapDegrees((float)(player.getYRot() - baseYaw));
            if (Math.abs(wrappedDiff) > 67.0f) {
                float clampedDiff = Mth.clamp((float)wrappedDiff, (float)-67.0f, (float)67.0f);
                float targetYaw = baseYaw + clampedDiff;
                player.setYRot(targetYaw);
                player.yHeadRot = targetYaw;
            }
        } else {
            player.setYRot(baseYaw);
            player.yHeadRot = baseYaw;
        }
    }

    public static void clampCommanderPitch(LocalPlayer player) {
        if (player == null || !isCommanderScope) {
            return;
        }
        float pitch = player.getXRot();
        if (pitch < -30.0f) {
            player.setXRot(-30.0f);
            player.xRotO = -30.0f;
        } else if (pitch > 30.0f) {
            player.setXRot(30.0f);
            player.xRotO = 30.0f;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc;
        LocalPlayer player;
        block34: {
            if (!isAiming) {
                return;
            }
            mc = Minecraft.getInstance();
            player = mc.player;
            if (player == null || mc.level == null) {
                AimingHandler.stopAiming();
                return;
            }
            // Конфиг: тепловизор выключен сервером — принудительно сбрасываем активный.
            if (thermalVisionActive && !com.vestalihy.config.VestalihyConfig.isThermalVisionAllowed()) {
                thermalVisionActive = false;
                rangeFired = false;
                AimingHandler.updateShaderEffect();
            }
            currentBallisticPitchOffset = Mth.lerp((float)0.35f, (float)currentBallisticPitchOffset, (float)targetBallisticPitchOffset);
            if (Keybinds.RANGE_FINDER_KEY.isDown()) {
                if (!keyTResetTriggered) {
                    if (keyTHeldStartTime == 0L) {
                        keyTHeldStartTime = System.currentTimeMillis();
                    } else {
                        long heldDuration = System.currentTimeMillis() - keyTHeldStartTime;
                        if (heldDuration >= 500L) {
                            keyTResetTriggered = true;
                            lastRangeMeters = 0;
                            rangeFired = false;
                            targetBallisticPitchOffset = 0.0f;
                            if (cannonMountPos != null && appliedBallisticPitch != 0.0f) {
                                PacketDistributor.sendToServer((CustomPacketPayload)new BallisticElevationPacket(cannonMountPos, -appliedBallisticPitch), (CustomPacketPayload[])new CustomPacketPayload[0]);
                                CBCHelper.adjustMountPitch((Level)mc.level, (BlockPos)cannonMountPos, (float)(-appliedBallisticPitch));
                            }
                            appliedBallisticPitch = 0.0f;
                        }
                    }
                }
            } else {
                keyTHeldStartTime = 0L;
                keyTResetTriggered = false;
            }
            if (activePeriscope != null) {
                if (!activePeriscope.isAlive() || player.distanceToSqr((Entity)activePeriscope) > 256.0) {
                    AimingHandler.stopAiming();
                    return;
                }
                AimingHandler.clampRotation(player);
                if (savedHotbarSlot != -1) {
                    player.getInventory().selected = savedHotbarSlot;
                }
                return;
            }
            boolean left = Keybinds.CONTROL_LEFT.isDown();
            boolean right = Keybinds.CONTROL_RIGHT.isDown();
            boolean up = Keybinds.CONTROL_UP.isDown();
            boolean down = Keybinds.CONTROL_DOWN.isDown();
            if (left || right || up || down || lastSteerActive) {
                PacketDistributor.sendToServer((CustomPacketPayload)new MalyutkaSteerPacket(left, right, up, down), (CustomPacketPayload[])new CustomPacketPayload[0]);
                boolean bl = lastSteerActive = left || right || up || down;
            }
            if (isCommanderScope) {
                BlockPos targetSendPos;
                AimingHandler.clampCommanderPitch(player);
                BlockPos blockPos = targetSendPos = opticsModulePos != null ? opticsModulePos : aimingBlockPos;
                if (targetSendPos != null) {
                    float currentYaw = player.getYRot();
                    float currentPitch = player.getXRot();
                    if (Math.abs(currentYaw - lastSentYaw) > 0.02f || Math.abs(currentPitch - lastSentPitch) > 0.02f) {
                        PacketDistributor.sendToServer((CustomPacketPayload)new OpticsRotationPacket(targetSendPos, currentYaw, currentPitch), (CustomPacketPayload[])new CustomPacketPayload[0]);
                        lastSentYaw = currentYaw;
                        lastSentPitch = currentPitch;
                    }
                }
            } else {
                try {
                    Object subLevel;
                    BlockPos targetSendPos;
                    boolean hasCannon;
                    BlockEntity be = cannonMountPos != null ? SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)cannonMountPos) : null;
                    boolean bl = hasCannon = be != null && CBCHelper.isCannonMount((BlockEntity)be) && CBCHelper.isRunning((BlockEntity)be);
                    if (hasCannon) {
                        Object subLevel2;
                        BlockPos targetSendPos2;
                        float targetPitch = -CBCHelper.getPitchOffset((BlockEntity)be, (float)1.0f) + appliedBallisticPitch;
                        float targetYaw = CBCHelper.getYawOffset((BlockEntity)be, (float)1.0f);
                        try {
                            BlockState mountState = SableHelper.getBlockStateSafely((Level)mc.level, (BlockPos)cannonMountPos);
                            targetYaw = AimingHandler.resolveCannonYaw(be, mountState, 1.0f);
                        }
                        catch (Throwable t) {
                        }
                        BlockPos blockPos = targetSendPos2 = opticsModulePos != null ? opticsModulePos : aimingBlockPos;
                        if (targetSendPos2 != null && (Math.abs(targetYaw - lastSentYaw) > 0.02f || Math.abs(targetPitch - lastSentPitch) > 0.02f)) {
                            PacketDistributor.sendToServer((CustomPacketPayload)new OpticsRotationPacket(targetSendPos2, targetYaw, targetPitch), (CustomPacketPayload[])new CustomPacketPayload[0]);
                            lastSentYaw = targetYaw;
                            lastSentPitch = targetPitch;
                        }
                        if ((subLevel2 = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)cannonMountPos)) != null) {
                            float[] worldRots = SableHelper.getWorldRotations((Object)subLevel2, (float)targetYaw, (float)targetPitch);
                            player.setYRot(worldRots[0]);
                            player.yRotO = worldRots[0];
                            player.setXRot(worldRots[1]);
                            player.xRotO = worldRots[1];
                            player.yHeadRot = worldRots[0];
                            player.yHeadRotO = worldRots[0];
                        }
                        break block34;
                    }
                    float targetYaw = opticsModulePos != null ? opticsModuleFacing.toYRot() : aimingFacing.toYRot();
                    float targetPitch = 0.0f;
                    if (be != null) {
                        targetPitch = -CBCHelper.getPitchOffset((BlockEntity)be, (float)1.0f);
                    }
                    BlockPos blockPos = targetSendPos = opticsModulePos != null ? opticsModulePos : aimingBlockPos;
                    if (targetSendPos != null && (Math.abs(targetYaw - lastSentYaw) > 0.02f || Math.abs(targetPitch - lastSentPitch) > 0.02f)) {
                        PacketDistributor.sendToServer((CustomPacketPayload)new OpticsRotationPacket(targetSendPos, targetYaw, targetPitch), (CustomPacketPayload[])new CustomPacketPayload[0]);
                        lastSentYaw = targetYaw;
                        lastSentPitch = targetPitch;
                    }
                    if ((subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)(opticsModulePos != null ? opticsModulePos : aimingBlockPos))) != null) {
                        float[] worldRots = SableHelper.getWorldRotations((Object)subLevel, (float)targetYaw, (float)targetPitch);
                        player.setYRot(worldRots[0]);
                        player.yRotO = worldRots[0];
                        player.setXRot(worldRots[1]);
                        player.xRotO = worldRots[1];
                        player.yHeadRot = worldRots[0];
                        player.yHeadRotO = worldRots[0];
                    } else {
                        player.setYRot(targetYaw);
                        player.yRotO = targetYaw;
                        player.setXRot(targetPitch);
                        player.xRotO = targetPitch;
                        player.yHeadRot = targetYaw;
                        player.yHeadRotO = targetYaw;
                    }
                }
                catch (Throwable t) {
                }
            }
        }
        if (savedHotbarSlot != -1) {
            player.getInventory().selected = savedHotbarSlot;
        }
        if (opticsModulePos != null && !(SableHelper.getBlockStateSafely((Level)mc.level, (BlockPos)opticsModulePos).getBlock() instanceof OpticsModuleBlock)) {
            opticsModulePos = null;
            if (thermalVisionActive && currentScopeType != ScopeType.COMMANDER) {
                thermalVisionActive = false;
                AimingHandler.updateShaderEffect();
            }
        }
        if (cannonMountPos != null) {
            BlockEntity mountBe = SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)cannonMountPos);
            if (mountBe == null || !CBCHelper.isCannonMount((BlockEntity)mountBe)) {
                mountBallisticOffsets.remove(cannonMountPos);
                // Не выкидываем из прицела: клиент не всегда резолвит BE пушки на
                // Sable-сублевеле, прицел при этом продолжает работать по facing.
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        if (isAiming) {
            AimingHandler.updateShaderTime();
        }
    }

    private static void updateShaderTime() {
        if (!thermalVisionActive) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float time = (float)(System.currentTimeMillis() % 100000L) / 1000.0f;
        if (VeilCompat.shouldBypassVanillaShader()) {
            float width = mc.getWindow().getWidth();
            float height = mc.getWindow().getHeight();
            VeilCompat.updateThermalUniforms((float)time, (float)width, (float)height);
            return;
        }
        if (mc.gameRenderer == null) {
            return;
        }
        PostChain effectChain = mc.gameRenderer.currentEffect();
        if (effectChain == null) {
            return;
        }
        if (!postChainPassesResolved) {
            postChainPassesResolved = true;
            try {
                try {
                    postChainPassesField = PostChain.class.getDeclaredField("passes");
                }
                catch (NoSuchFieldException e) {
                    postChainPassesField = PostChain.class.getDeclaredField("f_110009_");
                }
                postChainPassesField.setAccessible(true);
            }
            catch (Exception e) {
                postChainPassesField = null;
            }
        }
        if (!postPassEffectResolved) {
            postPassEffectResolved = true;
            try {
                try {
                    postPassEffectField = PostPass.class.getDeclaredField("effect");
                }
                catch (NoSuchFieldException e) {
                    postPassEffectField = PostPass.class.getDeclaredField("f_110196_");
                }
                postPassEffectField.setAccessible(true);
            }
            catch (Exception e) {
                postPassEffectField = null;
            }
        }
        if (postChainPassesField == null || postPassEffectField == null) {
            return;
        }
        try {
            List passes = (List)postChainPassesField.get(effectChain);
            for (Object passObj : passes) {
                Uniform timeUniform;
                PostPass pass = (PostPass)passObj;
                ShaderInstance shader = (ShaderInstance)postPassEffectField.get(pass);
                if (shader == null || (timeUniform = shader.getUniform("Time")) == null) continue;
                timeUniform.set(time);
            }
        }
        catch (Exception e) {
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!isAiming) {
            return;
        }
        event.setFOV(event.getFOV() / (double)zoomLevel);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (AimingHandler.isThermalVisionActive()) {
            event.setRed(0.0f);
            event.setGreen(0.0f);
            event.setBlue(0.0f);
        }
    }

    public static Vec3 getAbsoluteWorldCameraPosition(float partialTicks) {
        Pose3dc pose;
        Direction facing;
        if (!isAiming) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        if (activePeriscope != null) {
            Vec3 localPos = activePeriscope.getEyePosition(partialTicks);
            Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)activePeriscope.blockPosition());
            Vec3 pos = localPos;
            if (subLevel != null) {
                pos = SableHelper.sublevelToWorld((Object)subLevel, (Vec3)localPos, (float)partialTicks);
            }
            return pos;
        }
        BlockPos pos = opticsModulePos != null ? opticsModulePos : aimingBlockPos;
        Direction direction = facing = opticsModulePos != null ? opticsModuleFacing : aimingFacing;
        if (pos == null) {
            return null;
        }
        if (isCommanderScope) {
            Pose3dc pose2;
            Object subLevel;
            BlockEntity blockEntity;
            Vec3 center = Vec3.atCenterOf((Vec3i)pos);
            if (opticsModulePos != null && (blockEntity = SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)opticsModulePos)) instanceof OpticsModuleBlockEntity) {
                OpticsModuleBlockEntity optics = (OpticsModuleBlockEntity)blockEntity;
                center = center.add((double)optics.getOffsetX(), (double)optics.getOffsetY(), (double)optics.getOffsetZ());
            }
            if ((subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)pos)) != null && (pose2 = SableHelper.getPose((SubLevel)((SubLevel)subLevel), (float)partialTicks)) != null) {
                center = pose2.transformPosition(center);
            }
            Quaternionf globalRot = AimingHandler.getAbsoluteWorldCameraRotation(partialTicks);
            Vector3f forwardVec = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)globalRot);
            Vec3 lookVec = new Vec3((double)forwardVec.x(), (double)forwardVec.y(), (double)forwardVec.z());
            return center.add(lookVec.scale((double)0.65f));
        }
        Vec3 localPos = AimingHandler.getCameraLocalPosition((Level)mc.level, pos, facing);
        Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)pos);
        if (subLevel != null && (pose = SableHelper.getPose((SubLevel)((SubLevel)subLevel), (float)partialTicks)) != null) {
            return pose.transformPosition(localPos);
        }
        return localPos;
    }

    private static Vec3 getCameraLocalPosition(Level level, BlockPos blockPos, Direction facing) {
        BlockEntity blockEntity;
        Vec3 start = Vec3.atCenterOf((Vec3i)blockPos);
        if (opticsModulePos != null && (blockEntity = SableHelper.getBlockEntitySafely((Level)level, (BlockPos)opticsModulePos)) instanceof OpticsModuleBlockEntity) {
            OpticsModuleBlockEntity optics = (OpticsModuleBlockEntity)blockEntity;
            start = start.add((double)optics.getOffsetX(), (double)optics.getOffsetY(), (double)optics.getOffsetZ());
        }
        Vec3 dir = Vec3.atLowerCornerOf((Vec3i)facing.getNormal());
        BlockPos pos1 = blockPos.relative(facing);
        BlockPos pos2 = blockPos.relative(facing, 2);
        boolean hasBlock1 = !level.getBlockState(pos1).isAir();
        boolean hasBlock2 = !level.getBlockState(pos2).isAir();
        double offset = 0.5;
        if (hasBlock1) {
            offset = hasBlock2 ? 2.5 : 1.5;
        }
        return start.add(dir.scale(offset));
    }

    /** Замер для ноды Synaxis: работает только когда игрок смотрит через этот модуль. */
    public static void measureForBus(@javax.annotation.Nullable BlockPos modulePos) {
        if (!isAiming || modulePos == null || !modulePos.equals(opticsModulePos)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        ScopeHudRenderer.TargetMeasurement target = ScopeHudRenderer.measureTarget((Level)mc.level, (float)1.0f);
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.vestalihy.network.RangeMeasureResultPacket(modulePos, target.rangeMeters(), target.targetPos()));
    }

    /** Вход шины thermal_vision: включить/выключить тепловизор в этом прицеле. */
    public static void applyBusThermal(@javax.annotation.Nullable BlockPos modulePos, boolean enabled) {
        if (!isAiming || modulePos == null || !modulePos.equals(opticsModulePos)) return;
        if (enabled && !com.vestalihy.config.VestalihyConfig.isThermalVisionAllowed()) return;
        thermalVisionActive = enabled;
        rangeFired = false;
        AimingHandler.updateShaderEffect();
    }

    public static float getCurrentBallisticPitchOffset() {
        return currentBallisticPitchOffset;
    }

    public static Quaternionf getAbsoluteWorldCameraRotation(float partialTicks) {
        Pose3dc pose;
        boolean hasCannon;
        Direction facing;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return null;
        }
        if (activePeriscope != null) {
            float yaw = mc.player.getViewYRot(partialTicks);
            float pitch = mc.player.getViewXRot(partialTicks);
            Quaternionf rot = new Quaternionf();
            rot.rotationYXZ(-yaw * ((float)Math.PI / 180) + (float)Math.PI, -pitch * ((float)Math.PI / 180), 0.0f);
            return rot;
        }
        BlockPos pos = opticsModulePos != null ? opticsModulePos : aimingBlockPos;
        Direction direction = facing = opticsModulePos != null ? opticsModuleFacing : aimingFacing;
        if (pos == null) {
            return null;
        }
        Quaternionf localRot = new Quaternionf();
        if (isCommanderScope) {
            Pose3dc pose2;
            float yaw = mc.player.getViewYRot(partialTicks);
            float pitch = Mth.clamp((float)mc.player.getViewXRot(partialTicks), (float)-30.0f, (float)30.0f);
            Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)pos);
            float shipYaw = 0.0f;
            if (subLevel != null) {
                // Sable уже крутит игрока вместе с кораблём: убираем мировой yaw корабля,
                // иначе поза применяется дважды и прицел уезжает на 90°/180°.
                shipYaw = SableHelper.getWorldRotations((Object)subLevel, (float)0.0f, (float)0.0f, (float)partialTicks)[0];
            }
            float localYaw = Mth.wrapDegrees(yaw - shipYaw);
            localRot.rotationYXZ(-localYaw * ((float)Math.PI / 180) + (float)Math.PI, -pitch * ((float)Math.PI / 180), 0.0f);
            if (subLevel != null && (pose2 = SableHelper.getPose((SubLevel)((SubLevel)subLevel), (float)partialTicks)) != null) {
                return new Quaternionf(pose2.orientation()).mul((Quaternionfc)localRot);
            }
            return localRot;
        }
        float pitch = 0.0f;
        float yaw = facing.toYRot();
        BlockEntity be = cannonMountPos != null ? SableHelper.getBlockEntitySafely((Level)mc.level, (BlockPos)cannonMountPos) : null;
        boolean bl = hasCannon = be != null && CBCHelper.isCannonMount((BlockEntity)be) && CBCHelper.isRunning((BlockEntity)be);
        if (hasCannon) {
            pitch = -CBCHelper.getPitchOffset((BlockEntity)be, (float)partialTicks) + currentBallisticPitchOffset;
            try {
                BlockState mountState = SableHelper.getBlockStateSafely((Level)mc.level, (BlockPos)cannonMountPos);
                yaw = AimingHandler.resolveCannonYaw(be, mountState, partialTicks);
            }
            catch (Throwable t) {
            }
            localRot.rotationYXZ(-yaw * ((float)Math.PI / 180), -pitch * ((float)Math.PI / 180), 0.0f);
        } else {
            localRot.rotationYXZ(-yaw * ((float)Math.PI / 180) + (float)Math.PI, -pitch * ((float)Math.PI / 180), 0.0f);
        }
        Object subLevel = SableHelper.getSubLevelManagingPos((Level)mc.level, (BlockPos)pos);
        if (subLevel != null && (pose = SableHelper.getPose((SubLevel)((SubLevel)subLevel), (float)partialTicks)) != null) {
            return new Quaternionf(pose.orientation()).mul((Quaternionfc)localRot);
        }
        return localRot;
    }

    public static void handleMouseScrollDirect(double delta) {
        long now;
        if (!isAiming) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && savedHotbarSlot != -1) {
            mc.player.getInventory().selected = savedHotbarSlot;
        }
        if ((now = System.currentTimeMillis()) - lastScrollTime < 100L) {
            return;
        }
        lastScrollTime = now;
        if (delta > 0.0) {
            zoomLevel = Math.min(4.0f, zoomLevel * 2.0f);
        } else if (delta < 0.0) {
            zoomLevel = Math.max(1.0f, zoomLevel / 2.0f);
        }
    }

    private static int getZoomIndex() {
        if (zoomLevel < 1.5f) {
            return 1;
        }
        if (zoomLevel < 3.0f) {
            return 2;
        }
        return 3;
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onKeyInput(InputEvent.Key event) {
        long now;
        if (Keybinds.PERISCOPE_REENTRY_KEY.matches(event.getKey(), event.getScanCode())) {
            if (event.getAction() == 1) {
                AimingHandler.tryReenterLastPeriscope();
            }
            return;
        }
        if (Keybinds.SCOPE_REENTRY_KEY.matches(event.getKey(), event.getScanCode())) {
            if (event.getAction() == 1) {
                AimingHandler.tryReenterLastScope();
            }
            return;
        }
        if (!isAiming) {
            return;
        }
        if (event.getAction() != 1) {
            return;
        }
        if (Keybinds.THERMAL_VISION_KEY.matches(event.getKey(), event.getScanCode()) && currentScopeType != ScopeType.BTR && (opticsModulePos != null || currentScopeType == ScopeType.COMMANDER)) {
            if (!com.vestalihy.config.VestalihyConfig.isThermalVisionAllowed()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player != null) {
                    minecraft.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.vestalihy.thermal_disabled"), true);
                }
            } else {
                thermalVisionActive = !thermalVisionActive;
                rangeFired = false;
                AimingHandler.updateShaderEffect();
            }
        }
        if (Keybinds.LAUNCH_PTUR_KEY.matches(event.getKey(), event.getScanCode()) && aimingBlockPos != null && (now = System.currentTimeMillis()) - lastLaunchTime >= 1000L) {
            lastLaunchTime = now;
            PacketDistributor.sendToServer((CustomPacketPayload)new LaunchPturPacket(aimingBlockPos), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        if (Keybinds.CYCLE_OPTICS_KEY.matches(event.getKey(), event.getScanCode())) {
            AimingHandler.cycleOpticsModule();
        }
        if (Keybinds.RETICLE_COLOR_KEY.matches(event.getKey(), event.getScanCode()) && currentScopeType == ScopeType.USSR) {
            boolean bl = sosnauNight = !sosnauNight;
        }
        if (Keybinds.RANGE_FINDER_KEY.matches(event.getKey(), event.getScanCode())) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.player != null) {
                rangeFired = true;
                lastRangeFireTime = System.currentTimeMillis();
                keyTHeldStartTime = System.currentTimeMillis();
                keyTResetTriggered = false;
                ScopeHudRenderer.TargetMeasurement target = ScopeHudRenderer.measureTarget((Level)mc.level, (float)1.0f);
                lastRangeMeters = target.rangeMeters();
                // Тот же замер уходит в Synaxis-ноду (Bus), чтобы output range совпадал с HUD.
                if (opticsModulePos != null) {
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                            new com.vestalihy.network.RangeMeasureResultPacket(opticsModulePos, target.rangeMeters(), target.targetPos()));
                }
                targetBallisticPitchOffset = appliedBallisticPitch = FireControlSystem.fireRangefinder((Level)mc.level, (BlockPos)cannonMountPos, (ScopeHudRenderer.TargetMeasurement)target, (float)appliedBallisticPitch);
                targetReticleOffsetX = 0.0f;
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        if (isAiming && event.getButton() == 0 && Minecraft.getInstance().screen == null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (isAiming && event.getLevel().isClientSide() && Minecraft.getInstance().screen == null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel().isClientSide() && event.getEntity().isShiftKeyDown() && event.getItemStack().isEmpty())) {
            return;
        }
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!(state.getBlock() instanceof OpticsModuleBlock)) {
            return;
        }
        BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
        if (!(blockEntity instanceof OpticsModuleBlockEntity)) {
            return;
        }
        OpticsModuleBlockEntity optics = (OpticsModuleBlockEntity)blockEntity;
        Minecraft.getInstance().setScreen((Screen)new OpticsModuleScreen(event.getPos(), optics.getOffsetX(), optics.getOffsetY(), optics.getOffsetZ()));
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Шифт+ПКМ пустой рукой по калибруемому энтити (ПТУР/перископ) — открыть калибровку. */
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        if (event.getHand() != InteractionHand.MAIN_HAND || !event.getEntity().isShiftKeyDown() || !event.getItemStack().isEmpty()) {
            return;
        }
        if (!(event.getTarget() instanceof CalibratableEntity)) {
            return;
        }
        String title = event.getTarget() instanceof com.vestalihy.entity.TubusEntity
                ? "Калибровка ПТУР"
                : "Калибровка перископа";
        Minecraft.getInstance().setScreen((Screen)new EntityCalibrationScreen((CalibratableEntity)event.getTarget(), net.minecraft.network.chat.Component.literal(title)));
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!isAiming) {
            return;
        }
        Input input = event.getInput();
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.forwardImpulse = 0.0f;
        input.leftImpulse = 0.0f;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (isAiming) {
            event.setCanceled(true);
        }
    }

    public static void showWaterFailure() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.playSound((SoundEvent)ModSounds.NONONO.get(), 1.0f, 1.0f);
        }
    }

    @SubscribeEvent
    public static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        if (!isAiming) {
            return;
        }
        if (event.getName().equals((Object)VanillaGuiLayers.CROSSHAIR)) {
            event.setCanceled(true);
        } else if (event.getName().equals((Object)VanillaGuiLayers.HOTBAR)) {
            ResourceLocation vignette;
            event.setCanceled(true);
            if (currentScopeType == null) {
                return;
            }
            int width = event.getGuiGraphics().guiWidth();
            int height = event.getGuiGraphics().guiHeight();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            Minecraft mc = Minecraft.getInstance();
            GuiGraphics graphics = event.getGuiGraphics();
            boolean thermal = AimingHandler.isThermalVisionActive();
            int zoomIndex = AimingHandler.getZoomIndex();
            boolean night = sosnauNight && currentScopeType == ScopeType.USSR && !thermal;
            boolean isTvGui = thermal || currentScopeType == ScopeType.COMMANDER;
            currentReticleOffsetX = Mth.lerp((float)0.2f, (float)currentReticleOffsetX, (float)targetReticleOffsetX);
            int offsetX = Math.round(currentReticleOffsetX);
            ResourceLocation reticle = currentScopeType.getReticleTexture(thermal, zoomIndex, night);
            if (reticle != null) {
                if (isTvGui) {
                    graphics.blit(reticle, offsetX, 0, 0.0f, 0.0f, width, height, width, height);
                } else {
                    float scale = currentScopeType.getOpticsReticleScale(zoomIndex);
                    int rw = Math.round((float)width * scale);
                    int rh = Math.round((float)height * scale);
                    int rx = (width - rw) / 2 + offsetX;
                    int ry = (height - rh) / 2;
                    graphics.blit(reticle, rx, ry, 0.0f, 0.0f, rw, rh, rw, rh);
                }
            }
            if ((vignette = currentScopeType.getVignetteTexture(thermal, zoomIndex)) != null) {
                graphics.blit(vignette, 0, 0, 0.0f, 0.0f, width, height, width, height);
            }
            if (currentScopeType != ScopeType.BTR && currentScopeType != ScopeType.PERISCOPE) {
                ScopeHudRenderer.CannonsState cannonsState = ScopeHudRenderer.CannonsState.read((Level)mc.level, (BlockPos)cannonMountPos, (BlockPos)aimingBlockPos);
                int range = rangeFired ? lastRangeMeters : 0;
                ScopeHudRenderer.render((GuiGraphics)graphics, (ScopeType)currentScopeType, (boolean)thermal, (int)zoomIndex, (ScopeHudRenderer.CannonsState)cannonsState, (int)range);
            }
            graphics.flush();
        }
    }

    private static void setMinimapVisible(boolean visible) {
        if (!minimapApisResolved) {
            minimapApisResolved = true;
            try {
                Class<?> xaeroClass = Class.forName("xaero.minimap.XaeroMinimap");
                xaeroSettings = xaeroClass.getMethod("getSettings", new Class[0]).invoke(null, new Object[0]);
                xaeroMinimapField = xaeroSettings.getClass().getField("minimap");
                xaeroAvailable = true;
            }
            catch (Exception e) {
                xaeroAvailable = false;
            }
            try {
                Class<?> jmClass = Class.forName("journeymap.client.core.JourneyMapClient");
                journeymapClient = jmClass.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                journeymapSetUiVisibleMethod = journeymapClient.getClass().getMethod("setUiVisible", Boolean.TYPE);
                journeymapAvailable = true;
            }
            catch (Exception e) {
                journeymapAvailable = false;
            }
        }
        if (xaeroAvailable) {
            try {
                xaeroMinimapField.set(xaeroSettings, visible);
            }
            catch (Exception e) {
            }
        }
        if (journeymapAvailable) {
            try {
                journeymapSetUiVisibleMethod.invoke(journeymapClient, visible);
            }
            catch (Exception e) {
            }
        }
    }
}
