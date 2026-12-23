/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.food.FoodProperties$Builder
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.neoforged.neoforge.registries.DeferredItem
 *  net.neoforged.neoforge.registries.DeferredRegister
 *  net.neoforged.neoforge.registries.DeferredRegister$Items
 */
package com.vestalihy.registry;

import com.vestalihy.item.LaunchMalytkaItem;
import com.vestalihy.item.OpticsConnectorItem;
import com.vestalihy.item.PeriscopeItem;
import com.vestalihy.item.PhotoreceiverItem;
import com.vestalihy.item.InvarMRoundItem;
import com.vestalihy.item.InvarMMediumCartridgeItem;
import com.vestalihy.item.TubusItem;
import com.vestalihy.item.TubusKdItem;
import com.vestalihy.item.TubusTowItem;
import com.vestalihy.item.TubusTowKdItem;
import com.vestalihy.registry.ModBlocks;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems((String)"vestalihy");
    public static final DeferredItem<Item> AIMING_BLOCK_USSR_ITEM = ITEMS.register("aiming_block_ussr", () -> new BlockItem((Block)ModBlocks.AIMING_BLOCK_USSR.get(), new Item.Properties()));
    public static final DeferredItem<Item> AIMING_BLOCK_CHINA_ITEM = ITEMS.register("aiming_block_china", () -> new BlockItem((Block)ModBlocks.AIMING_BLOCK_CHINA.get(), new Item.Properties()));
    public static final DeferredItem<Item> AIMING_BLOCK_NATO_ITEM = ITEMS.register("aiming_block_nato", () -> new BlockItem((Block)ModBlocks.AIMING_BLOCK_NATO.get(), new Item.Properties()));
    public static final DeferredItem<Item> AIMING_BLOCK_GERMANY_ITEM = ITEMS.register("aiming_block_germany", () -> new BlockItem((Block)ModBlocks.AIMING_BLOCK_GERMANY.get(), new Item.Properties()));
    public static final DeferredItem<Item> AIMING_BLOCK_BTR_ITEM = ITEMS.register("aiming_block_btr", () -> new BlockItem((Block)ModBlocks.AIMING_BLOCK_BTR.get(), new Item.Properties()));
    public static final DeferredItem<Item> EMR_ITEM = ITEMS.register("emr", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build())));
    public static final DeferredItem<Item> OPTICS_MODULE_ITEM = ITEMS.register("optics_module", () -> new BlockItem((Block)ModBlocks.OPTICS_MODULE.get(), new Item.Properties()));
    public static final DeferredItem<Item> OPTICS_CONNECTOR_ITEM = ITEMS.register("optics_connector", () -> new OpticsConnectorItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> COMMANDER_SCOPE_ITEM = ITEMS.register("commander_scope", () -> new BlockItem((Block)ModBlocks.COMMANDER_SCOPE.get(), new Item.Properties()));
    public static final DeferredItem<Item> TUBUS_ITEM = ITEMS.register("tubus", () -> new TubusItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> TUBUS_KD_ITEM = ITEMS.register("tubus_kd", () -> new TubusKdItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> TUBUS_TOW_ITEM = ITEMS.register("tubus_tow", () -> new TubusTowItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> TUBUS_TOW_KD_ITEM = ITEMS.register("tubus_tow_kd", () -> new TubusTowKdItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> MALYTKA_ITEM = ITEMS.register("malytka", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> LAUNCH_MALYTKA_ITEM = ITEMS.register("launch_malytka", () -> new LaunchMalytkaItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<Item> MALYTKA_RELOD_ITEM = ITEMS.register("malytka_relod", () -> new LaunchMalytkaItem(new Item.Properties().stacksTo(16), true));
    public static final DeferredItem<Item> PERISCOPE_ARC = ITEMS.register("periscope_arc", () -> new PeriscopeItem(new Item.Properties().stacksTo(16), true));
    public static final DeferredItem<Item> PERISCOPE_SOLO = ITEMS.register("periscope_solo", () -> new PeriscopeItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<Item> PHOTORECEIVER_ITEM = ITEMS.register("photoreceiver", () -> new PhotoreceiverItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> INVAR_M_SHELL_ITEM = ITEMS.register("invar_m_shell", () -> new rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlockItem((Block)ModBlocks.INVAR_M_SHELL.get(), new Item.Properties()));
    public static final DeferredItem<Item> INVAR_M_MEDIUM_ROUND = ITEMS.register("invar_m_medium_round", () -> new InvarMRoundItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> INVAR_M_MEDIUM_CARTRIDGE = ITEMS.register("invar_m_medium_cartridge", () -> new InvarMMediumCartridgeItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> THROWING_DEVICE_ITEM = ITEMS.register("throwing_device", () -> new BlockItem((Block)ModBlocks.THROWING_DEVICE.get(), new Item.Properties().stacksTo(16)));
    // ПЗРК «Верба»: незаряженный, заряженный (с ракетой в трубе) и сама ракета 9М340 (боеприпас).
    public static final DeferredItem<Item> VERBA = ITEMS.register("verba", () -> new com.vestalihy.item.VerbaItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> VERBA_LOADED = ITEMS.register("verba_loaded", () -> new com.vestalihy.item.VerbaItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> VERBA_ROCKET_ITEM = ITEMS.register("verba_rocket", () -> new com.vestalihy.item.VerbaItem(new Item.Properties().stacksTo(16)));
    @Deprecated
    public static final DeferredItem<Item> AIMING_BLOCK_ITEM = AIMING_BLOCK_USSR_ITEM;
}

