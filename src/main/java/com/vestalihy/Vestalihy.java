/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.CreativeModeTabs
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.ModContainer
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.fml.common.Mod
 *  net.neoforged.fml.config.IConfigSpec
 *  net.neoforged.fml.config.ModConfig$Type
 *  net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
 *  net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
 *  net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.registries.DeferredRegister
 *  org.slf4j.Logger
 *  rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers
 *  rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurstRenderer
 *  rbasamoyai.createbigcannons.munitions.config.MunitionPropertiesHandler
 *  rbasamoyai.createbigcannons.munitions.config.PropertiesTypeHandler
 */
package com.vestalihy;

import com.mojang.logging.LogUtils;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.Keybinds;
import com.vestalihy.client.render.MalytkaLauncherRenderer;
import com.vestalihy.client.render.MalytkaRenderer;
import com.vestalihy.client.render.OpticsModuleRenderer;
import com.vestalihy.client.render.PeriscopeRenderer;
import com.vestalihy.client.render.PturRenderer;
import com.vestalihy.client.render.TowRenderer;
import com.vestalihy.client.render.TubusRenderer;
import com.vestalihy.client.render.TubusTowRenderer;
import com.vestalihy.client.render.VeilCompat;
import com.vestalihy.config.VestalihyConfig;
import com.vestalihy.registry.ModBlockEntities;
import com.vestalihy.registry.ModBlocks;
import com.vestalihy.registry.ModEntities;
import com.vestalihy.registry.ModItems;
import com.vestalihy.registry.ModSounds;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurstRenderer;
import rbasamoyai.createbigcannons.munitions.config.MunitionPropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.PropertiesTypeHandler;
import riftyboi.cbcmodernwarfare.index.CBCModernWarfareMunitionPropertiesHandlers;

@Mod(value="vestalihy")
public class Vestalihy {
    public static final String MODID = "vestalihy";
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"vestalihy");
    public static final Supplier<CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("vestalihy_tab", () -> CreativeModeTab.builder().withTabsBefore(new ResourceKey[]{CreativeModeTabs.COMBAT}).icon(() -> ((Item)ModItems.AIMING_BLOCK_ITEM.get()).getDefaultInstance()).title((Component)Component.translatable((String)"itemGroup.vestalihy")).displayItems((parameters, output) -> {
        output.accept((ItemLike)ModItems.OPTICS_MODULE_ITEM.get());
        output.accept((ItemLike)ModItems.OPTICS_CONNECTOR_ITEM.get());
        // ПЗРК «Верба» — нейтральный ряд, рядом с оптикой.
        output.accept((ItemLike)ModItems.VERBA.get());
        output.accept((ItemLike)ModItems.VERBA_LOADED.get());
        output.accept((ItemLike)ModItems.VERBA_ROCKET_ITEM.get());
        output.accept((ItemLike)ModItems.COMMANDER_SCOPE_ITEM.get());
        output.accept((ItemLike)ModItems.PERISCOPE_ARC.get());
        output.accept((ItemLike)ModItems.PERISCOPE_SOLO.get());
        output.accept((ItemLike)ModItems.MALYTKA_ITEM.get());
        output.accept((ItemLike)ModItems.LAUNCH_MALYTKA_ITEM.get());
        output.accept((ItemLike)ModItems.MALYTKA_RELOD_ITEM.get());
        output.accept((ItemLike)ModItems.TUBUS_ITEM.get());
        output.accept((ItemLike)ModItems.TUBUS_KD_ITEM.get());
        // ПЗРК «Верба»: пусковая и ракета 9М340.
        output.accept((ItemLike)ModItems.VERBA.get());
        output.accept((ItemLike)ModItems.VERBA_LOADED.get());
        output.accept((ItemLike)ModItems.VERBA_ROCKET_ITEM.get());
        // 9М119М1 «Инвар-М» — под баннером СССР, рядом с «Атакой».
        // Round не выдаётся: игрокам доступны блочный снаряд, картридж Medium Cannon и Фотоприёмник.
        output.accept((ItemLike)ModItems.PHOTORECEIVER_ITEM.get());
        output.accept((ItemLike)ModItems.INVAR_M_SHELL_ITEM.get());
        // Картридж в креативке выдаётся СО снарядом внутри (иначе MW-пушка его не стреляет).
        {
            ItemStack cartridge = new ItemStack(ModItems.INVAR_M_MEDIUM_CARTRIDGE.get());
            riftyboi.cbcmodernwarfare.munitions.ItemStackDataUtil.setProjectile(cartridge, new ItemStack(ModItems.INVAR_M_MEDIUM_ROUND.get()));
            output.accept(cartridge);
        }
        output.accept((ItemLike)ModItems.AIMING_BLOCK_USSR_ITEM.get());
        output.accept((ItemLike)ModItems.AIMING_BLOCK_BTR_ITEM.get());
        output.accept((ItemLike)ModItems.TUBUS_TOW_ITEM.get());
        output.accept((ItemLike)ModItems.TUBUS_TOW_KD_ITEM.get());
        output.accept((ItemLike)ModItems.AIMING_BLOCK_NATO_ITEM.get());
        output.accept((ItemLike)ModItems.AIMING_BLOCK_GERMANY_ITEM.get());
        output.accept((ItemLike)ModItems.AIMING_BLOCK_CHINA_ITEM.get());
    }).build());

    public Vestalihy(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, (IConfigSpec)VestalihyConfig.SPEC);
        modEventBus.addListener(this::commonSetup);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        com.vestalihy.registry.ModParticleTypes.PARTICLE_TYPES.register(modEventBus);
        com.vestalihy.registry.ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(VestalihyReloadEvents::onAddReloadListeners);
        modEventBus.addListener(VestalihyClientReloadEvents::onClientReload);
        // GeckoLib (geckolib-neoforge) подгружается как jar-in-jar — сам инициализируется
        // своим @Mod-конструктором, отдельные вызовы не нужны.
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            MunitionPropertiesHandler.registerProjectileHandler((EntityType)((EntityType)ModEntities.PTUR_JET.get()), (PropertiesTypeHandler)CBCMunitionPropertiesHandlers.PROJECTILE_BURST);
            // 9М119М1: big — формат common shell CBC, medium — формат HEAP mediumcannon CBC MW.
            // JSON-файлы должны называться точно как entity id (invar_m_projectile / invar_m_medium_projectile),
            // иначе релоадер CBC не свяжет свойства с типом и синхронизация упадёт с NPE.
            MunitionPropertiesHandler.registerProjectileHandler((EntityType)((EntityType)ModEntities.INVAR_M_PROJECTILE.get()), (PropertiesTypeHandler)CBCMunitionPropertiesHandlers.COMMON_SHELL_BIG_CANNON_PROJECTILE);
            MunitionPropertiesHandler.registerProjectileHandler((EntityType)((EntityType)ModEntities.INVAR_M_MEDIUM_PROJECTILE.get()), (PropertiesTypeHandler)CBCModernWarfareMunitionPropertiesHandlers.HEAP_MEDIUMCANNON);
            com.vestalihy.compat.SableBlueprintHelper.register();
            // Synaxis: нода Circuit и прямой PlantPort для Bus (только если мод установлен).
            if (net.neoforged.fml.loading.FMLLoader.getLoadingModList().getMods().stream()
                    .anyMatch(m -> "synaxis".equals(m.getModId()))) {
                try {
                    Class.forName("com.vestalihy.compat.synaxis.SynaxisCompatSetup")
                            .getMethod("register").invoke(null);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    @EventBusSubscriber(modid="vestalihy", bus=EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onRegisterParticleProviders(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) {
            event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.core.particles.SimpleParticleType>)com.vestalihy.registry.ModParticleTypes.PTUR_FLAME.get(), com.vestalihy.client.particle.PturFlameParticle.Provider::new);
            // Дым реактивных сопел (система CTAW): обычный и тяжёлый варианты.
            event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.core.particles.SimpleParticleType>)com.vestalihy.registry.ModParticleTypes.VIHR_THRUSTER_SMOKE.get(), com.vestalihy.flame.VihrThrusterSmokeParticle::provider);
            event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.core.particles.SimpleParticleType>)com.vestalihy.registry.ModParticleTypes.C75_THRUSTER_SMOKE.get(), sprites -> com.vestalihy.flame.VihrThrusterSmokeParticle.scaledProvider(sprites, 2.0f));
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            NeoForge.EVENT_BUS.register(AimingHandler.class);
            VeilCompat.registerPreprocessors();
        }

        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(Keybinds.THERMAL_VISION_KEY);
            event.register(Keybinds.LAUNCH_PTUR_KEY);
            event.register(Keybinds.VERBA_RELOAD_KEY);
            event.register(Keybinds.SCOPE_REENTRY_KEY);
            event.register(Keybinds.PERISCOPE_REENTRY_KEY);
            event.register(Keybinds.CONTROL_UP);
            event.register(Keybinds.CONTROL_DOWN);
            event.register(Keybinds.CONTROL_LEFT);
            event.register(Keybinds.CONTROL_RIGHT);
            event.register(Keybinds.RETICLE_COLOR_KEY);
            event.register(Keybinds.RANGE_FINDER_KEY);
            event.register(Keybinds.CYCLE_OPTICS_KEY);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.OPTICS_MODULE_BLOCK_ENTITY.get(), OpticsModuleRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.TUBUS.get(), TubusRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.TUBUS_KD.get(), TubusRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.TUBUS_TOW.get(), TubusTowRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.TUBUS_TOW_KD.get(), TubusTowRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.PTUR.get(), PturRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.TOW.get(), TowRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.PTUR_JET.get(), riftyboi.cbcmodernwarfare.munitions.big_cannon.heap_shell.HEAPBurstRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.INVAR_M_PROJECTILE.get(), com.vestalihy.client.render.InvarMProjectileRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.INVAR_M_MEDIUM_PROJECTILE.get(), com.vestalihy.client.render.InvarMMediumProjectileRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.MALYTKA_LAUNCHER.get(), MalytkaLauncherRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.MALYTKA.get(), MalytkaRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.PERISCOPE.get(), PeriscopeRenderer::new);
            event.registerEntityRenderer((EntityType)ModEntities.VERBA_ROCKET.get(), com.vestalihy.client.render.VerbaRocketRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterShaders(RegisterShadersEvent event) {
            try {
                com.vestalihy.client.render.SableThermalShader.register(event);
            } catch (Exception e) {
            }
            try {
                com.vestalihy.client.render.ThermalShaders.register(event);
            } catch (Exception e) {
            }
        }

        @SubscribeEvent
        public static void onRegisterLayers(RegisterGuiLayersEvent event) {
        }
    }
}
