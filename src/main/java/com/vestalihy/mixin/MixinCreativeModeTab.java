/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.CreativeModeTab$ItemDisplayParameters
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.ItemStackLinkedSet
 *  net.minecraft.world.level.ItemLike
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.vestalihy.mixin;

import com.vestalihy.Vestalihy;
import com.vestalihy.registry.ModItems;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={CreativeModeTab.class})
public class MixinCreativeModeTab {
    @Shadow
    private Collection<ItemStack> displayItems;
    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method={"buildContents"}, at={@At(value="TAIL")})
    private void vestalihy$buildContents(CreativeModeTab.ItemDisplayParameters itemDisplayParameters, CallbackInfo callbackInfo) {
        CreativeModeTab creativeModeTab = (CreativeModeTab)((Object)this);
        if (creativeModeTab == Vestalihy.TAB.get()) {
            int n;
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            // Ряд 1: общая оптика (над баннером СССР).
            arrayList.add(new ItemStack((ItemLike)ModItems.OPTICS_MODULE_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.OPTICS_CONNECTOR_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.COMMANDER_SCOPE_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.PERISCOPE_ARC.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.PERISCOPE_SOLO.get()));
            for (n = 0; n < 4; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            // Ряд 2 (баннер СССР).
            for (n = 0; n < 9; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            // Ряд 3: прицелы СССР и БТР — под баннером СССР.
            arrayList.add(new ItemStack((ItemLike)ModItems.AIMING_BLOCK_USSR_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.AIMING_BLOCK_BTR_ITEM.get()));
            for (n = 0; n < 7; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            // Ряд 4: ракетный блок — ПТУРы и 9М119М1 «Инвар-М».
            arrayList.add(new ItemStack((ItemLike)ModItems.MALYTKA_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.LAUNCH_MALYTKA_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.MALYTKA_RELOD_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.TUBUS_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.TUBUS_KD_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.PHOTORECEIVER_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.INVAR_M_SHELL_ITEM.get()));
            // Картридж Medium Cannon выдаётся СО снарядом внутри (иначе MW-пушка его не стреляет).
            ItemStack invarCartridge = new ItemStack((ItemLike)ModItems.INVAR_M_MEDIUM_CARTRIDGE.get());
            riftyboi.cbcmodernwarfare.munitions.ItemStackDataUtil.setProjectile(invarCartridge, new ItemStack((ItemLike)ModItems.INVAR_M_MEDIUM_ROUND.get()));
            arrayList.add(invarCartridge);
            arrayList.add(new ItemStack((ItemLike)ModItems.THROWING_DEVICE_ITEM.get()));
            // Ряд 5 (баннер США).
            for (n = 0; n < 9; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            arrayList.add(new ItemStack((ItemLike)ModItems.TUBUS_TOW_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.TUBUS_TOW_KD_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.AIMING_BLOCK_NATO_ITEM.get()));
            arrayList.add(new ItemStack((ItemLike)ModItems.AIMING_BLOCK_GERMANY_ITEM.get()));
            for (n = 0; n < 5; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            // Ряд 7 (баннер Китая).
            for (n = 0; n < 9; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            // Ряд 8.
            arrayList.add(new ItemStack((ItemLike)ModItems.AIMING_BLOCK_CHINA_ITEM.get()));
            for (n = 0; n < 8; ++n) {
                arrayList.add(ItemStack.EMPTY);
            }
            this.displayItems = arrayList;
            Set set = ItemStackLinkedSet.createTypeAndComponentsSet();
            for (ItemStack itemStack : arrayList) {
                if (itemStack.isEmpty()) continue;
                set.add(itemStack);
            }
            this.displayItemsSearchTab = set;
        }
    }
}

