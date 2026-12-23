package com.vestalihy.client.gui;

import com.vestalihy.entity.CalibratableEntity;
import com.vestalihy.network.EntityCalibrationPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Калибровка энтити (ПТУР/перископ): сдвиг ±X/±Y/±Z (шаг 1/16 блока) и поворот
 * по 3 осям (рыскание/тангаж/крен, шаг 5°). Каждое нажатие шлёт пакет — сервер
 * двигает и крутит РЕАЛЬНОЕ энтити (хитбокс едет вместе с ним).
 */
public class EntityCalibrationScreen extends Screen {
    private static final float POS_STEP = 0.0625f;
    private static final float ROT_STEP = 5.0f;

    private final java.util.UUID entityId;
    private final float startYaw;
    private final float startPitch;
    private final float startRoll;

    private float offX;
    private float offY;
    private float offZ;
    private float yaw;
    private float pitch;
    private float roll;

    public EntityCalibrationScreen(CalibratableEntity entity, Component title) {
        super(title);
        this.entityId = entity.getUUID();
        this.yaw = entity.getRenderYaw();
        this.pitch = entity.getCalibPitch();
        this.roll = entity.getCalibRoll();
        this.startYaw = this.yaw;
        this.startPitch = this.pitch;
        this.startRoll = this.roll;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - 195;
        int midL = centerX - 110;
        int midR = centerX + 30;
        int right = centerX + 115;

        // Позиция: ±X / ±Y / ±Z
        this.addRenderableWidget(Button.builder(Component.literal("-X"), b -> this.move(-POS_STEP, 0.0f, 0.0f)).bounds(left, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+X"), b -> this.move(POS_STEP, 0.0f, 0.0f)).bounds(midL, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("-Y"), b -> this.move(0.0f, -POS_STEP, 0.0f)).bounds(left, centerY - 15, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+Y"), b -> this.move(0.0f, POS_STEP, 0.0f)).bounds(midL, centerY - 15, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("-Z"), b -> this.move(0.0f, 0.0f, -POS_STEP)).bounds(left, centerY + 10, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+Z"), b -> this.move(0.0f, 0.0f, POS_STEP)).bounds(midL, centerY + 10, 80, 20).build());

        // Поворот: рыскание (yaw) / тангаж (pitch) / крен (roll)
        this.addRenderableWidget(Button.builder(Component.literal("-Рыск"), b -> this.rotate(-ROT_STEP, 0.0f, 0.0f)).bounds(midR, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+Рыск"), b -> this.rotate(ROT_STEP, 0.0f, 0.0f)).bounds(right, centerY - 40, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("-Танг"), b -> this.rotate(0.0f, -ROT_STEP, 0.0f)).bounds(midR, centerY - 15, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+Танг"), b -> this.rotate(0.0f, ROT_STEP, 0.0f)).bounds(right, centerY - 15, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("-Крен"), b -> this.rotate(0.0f, 0.0f, -ROT_STEP)).bounds(midR, centerY + 10, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+Крен"), b -> this.rotate(0.0f, 0.0f, ROT_STEP)).bounds(right, centerY + 10, 80, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Сброс"), b -> this.resetAll()).bounds(centerX - 40, centerY + 45, 80, 20).build());
    }

    private void send(float dx, float dy, float dz) {
        PacketDistributor.sendToServer(new EntityCalibrationPacket(
                this.entityId, dx, dy, dz, this.yaw, this.pitch, this.roll));
    }

    private void move(float dx, float dy, float dz) {
        this.offX = Mth.clamp(this.offX + dx, -16.0f, 16.0f);
        this.offY = Mth.clamp(this.offY + dy, -16.0f, 16.0f);
        this.offZ = Mth.clamp(this.offZ + dz, -16.0f, 16.0f);
        this.send(dx, dy, dz);
    }

    private void rotate(float dyaw, float dpitch, float droll) {
        this.yaw = Mth.wrapDegrees(this.yaw + dyaw);
        this.pitch = Mth.wrapDegrees(this.pitch + dpitch);
        this.roll = Mth.wrapDegrees(this.roll + droll);
        this.send(0.0f, 0.0f, 0.0f);
    }

    private void resetAll() {
        this.send(-this.offX, -this.offY, -this.offZ);
        this.offX = 0.0f;
        this.offY = 0.0f;
        this.offZ = 0.0f;
        this.yaw = this.startYaw;
        this.pitch = this.startPitch;
        this.roll = this.startRoll;
        this.send(0.0f, 0.0f, 0.0f);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Позиция (шаг 1/16)", this.width / 2 - 110, this.height / 2 - 55, 0xAAAAAA);
        graphics.drawCenteredString(this.font, "Поворот (шаг 5°)", this.width / 2 + 110, this.height / 2 - 55, 0xAAAAAA);
        String offsets = String.format("Сдвиг: X %+.3f  Y %+.3f  Z %+.3f", this.offX, this.offY, this.offZ);
        String angles = String.format("Углы: Рыск %+.1f  Танг %+.1f  Крен %+.1f", this.yaw, this.pitch, this.roll);
        graphics.drawCenteredString(this.font, offsets, this.width / 2, this.height / 2 + 35, 0xAAAAAA);
        graphics.drawCenteredString(this.font, angles, this.width / 2, this.height / 2 + 47, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
