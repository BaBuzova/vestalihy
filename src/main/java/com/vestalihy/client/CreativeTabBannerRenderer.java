/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
 *  net.minecraft.resources.ResourceLocation
 */
package com.vestalihy.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.ResourceLocation;

public class CreativeTabBannerRenderer {
    public static int currentRow = 0;
    private static final ResourceLocation SSSR_RUSSIA_BANNER = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/banner/sssr_russia.png");
    private static final ResourceLocation USA_NATO_BANNER = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/banner/usa_nato.png");
    private static final ResourceLocation CHINA_BANNER = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/banner/china.png");

    public static void renderBanners(CreativeModeInventoryScreen screen, GuiGraphics graphics, int leftPos, int topPos) {
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        int gridX = leftPos + 8;
        int gridY = topPos + 17;
        CreativeTabBannerRenderer.drawBanner(graphics, SSSR_RUSSIA_BANNER, 1, gridX, gridY);
        CreativeTabBannerRenderer.drawBanner(graphics, USA_NATO_BANNER, 4, gridX, gridY);
        CreativeTabBannerRenderer.drawBanner(graphics, CHINA_BANNER, 6, gridX, gridY);
    }

    private static void drawBanner(GuiGraphics graphics, ResourceLocation texture, int targetRow, int gridX, int gridY) {
        int rowOffset = targetRow - currentRow;
        if (rowOffset >= 0 && rowOffset < 5) {
            int y = gridY + rowOffset * 18;
            graphics.blit(texture, gridX, y, 0.0f, 0.0f, 162, 18, 162, 18);
        }
    }
}

