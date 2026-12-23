package com.vestalihy.mixin;

import com.vestalihy.Vestalihy;
import com.vestalihy.client.CreativeTabBannerRenderer;
import com.vestalihy.mixin.accessor.AbstractContainerScreenAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={CreativeModeInventoryScreen.class})
public abstract class MixinCreativeModeInventoryScreen {
    @Shadow
    private static CreativeModeTab selectedTab;

    @Inject(method={"render"}, at={@At(value="TAIL")})
    private void vestalihy$render(GuiGraphics guiGraphics, int n, int n2, float f, CallbackInfo callbackInfo) {
        if (selectedTab == Vestalihy.TAB.get()) {
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor)((Object)this);
            CreativeTabBannerRenderer.renderBanners((CreativeModeInventoryScreen)((Object)this), guiGraphics, abstractContainerScreenAccessor.getLeftPos(), abstractContainerScreenAccessor.getTopPos());
        }
    }
}
