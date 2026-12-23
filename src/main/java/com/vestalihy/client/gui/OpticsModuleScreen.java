/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.vestalihy.client.gui;

import com.vestalihy.network.OpticsOffsetPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

public class OpticsModuleScreen
extends Screen {
    private final BlockPos blockPos;
    private float currentX;
    private float currentY;
    private float currentZ;

    public OpticsModuleScreen(BlockPos pos, float startX, float startY, float startZ) {
        super((Component)Component.literal((String)"Optics Module Calibration"));
        this.blockPos = pos;
        this.currentX = startX;
        this.currentY = startY;
        this.currentZ = startZ;
    }

    protected void init() {
        float step = 0.0625f;
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"-X (East)"), b -> this.adjust(-step, 0.0f, 0.0f)).bounds(centerX - 100, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"+X (West)"), b -> this.adjust(step, 0.0f, 0.0f)).bounds(centerX + 20, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"-Y (Down)"), b -> this.adjust(0.0f, -step, 0.0f)).bounds(centerX - 100, centerY - 10, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"+Y (Up)"), b -> this.adjust(0.0f, step, 0.0f)).bounds(centerX + 20, centerY - 10, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"-Z (North)"), b -> this.adjust(0.0f, 0.0f, -step)).bounds(centerX - 100, centerY + 20, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"+Z (South)"), b -> this.adjust(0.0f, 0.0f, step)).bounds(centerX + 20, centerY + 20, 80, 20).build());
    }

    private void adjust(float dx, float dy, float dz) {
        this.currentX += dx;
        this.currentY += dy;
        this.currentZ += dz;
        PacketDistributor.sendToServer((CustomPacketPayload)new OpticsOffsetPacket(this.blockPos, this.currentX, this.currentY, this.currentZ), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        pGuiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        String coords = String.format("X: %.3f   Y: %.3f   Z: %.3f", Float.valueOf(this.currentX), Float.valueOf(this.currentY), Float.valueOf(this.currentZ));
        pGuiGraphics.drawCenteredString(this.font, coords, this.width / 2, 40, 0xAAAAAA);
    }

    public boolean isPauseScreen() {
        return false;
    }
}

