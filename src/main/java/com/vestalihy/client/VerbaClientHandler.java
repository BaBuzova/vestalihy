package com.vestalihy.client;

import com.vestalihy.client.Keybinds;
import com.vestalihy.compat.SableClipHelper;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.item.VerbaItem;
import com.vestalihy.network.VerbaFirePacket;
import com.vestalihy.network.VerbaReloadPacket;
import com.vestalihy.registry.ModItems;
import com.vestalihy.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * ПЗРК «Верба» — клиентская логика (ручной пуск):
 *  - наведение на Sable-конструкцию 2 секунды → ГГЦ жужжит (захват цели);
 *  - цель захвачена → ГГЦ пищит;
 *  - ЛКМ при захваченной цели → пуск ракеты 9М340 (серверу уходит цель);
 *  - R → перезарядка ракетой 9М340 из инвентаря.
 */
@EventBusSubscriber(modid = "vestalihy", value = Dist.CLIENT)
public final class VerbaClientHandler {
    /** Захват цели: 40 тиков = 2 секунды. */
    private static final int ACQUIRE_TICKS = 40;
    /** Дальность захвата ГГЦ, блоков. */
    private static final double LOCK_RANGE = 128.0;

    private static int acquireTicks = 0;
    private static boolean locked = false;
    @Nullable
    private static UUID targetSubLevelId = null;
    @Nullable
    private static Vec3 targetLocalPos = null;
    private static long lastFireMs = 0;
    private static long lastHintMs = 0;
    /** Кэш луча захвата: полный клип раз в 2 тика, нечётный тик переиспользует. */
    private static int raycastCounter = 0;
    @Nullable
    private static UUID cachedSubLevelId = null;
    @Nullable
    private static Vec3 cachedHitWorld = null;

    private VerbaClientHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) {
            reset();
            return;
        }
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        ItemStack held = main.getItem() instanceof VerbaItem ? main : off.getItem() instanceof VerbaItem ? off : ItemStack.EMPTY;
        if (held.isEmpty()) {
            reset();
            return;
        }

        // ----- Перезарядка (R) -----
        while (Keybinds.VERBA_RELOAD_KEY.consumeClick()) {
            if (held.is(ModItems.VERBA.get())) {
                boolean hasRocket = false;
                for (int i = 0; i < player.getInventory().getContainerSize() && !hasRocket; i++) {
                    hasRocket = player.getInventory().getItem(i).is(ModItems.VERBA_ROCKET_ITEM.get());
                }
                if (hasRocket || player.getAbilities().instabuild) {
                    PacketDistributor.sendToServer(new VerbaReloadPacket());
                } else {
                    player.displayClientMessage(Component.translatable("message.vestalihy.verba_no_rockets").withStyle(ChatFormatting.RED), true);
                }
            }
        }

        // Захват и пуск — только с заряженной «Вербой» в основных руках.
        if (!main.is(ModItems.VERBA_LOADED.get()) || mc.screen != null) {
            reset();
            return;
        }
        lockAndFire(mc, player);
    }

    private static void lockAndFire(Minecraft mc, LocalPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(LOCK_RANGE));

        // Многорамочный клип недёшев — луч захвата пускаем раз в 2 тика,
        // на нечётных тиках переиспользуем прошлый результат.
        UUID hitSubLevelId;
        Vec3 hitWorld;
        raycastCounter = (raycastCounter + 1) & 1;
        if (raycastCounter == 0 || cachedSubLevelId == null) {
            hitSubLevelId = null;
            hitWorld = null;
            if (SableHelper.isAvailable()) {
                SableClipHelper.ClipResult clip = SableClipHelper.multiFrameClipDetailed(mc.level, eye, end, false);
                if (clip.subLevelId() != null) {
                    hitSubLevelId = clip.subLevelId();
                    hitWorld = clip.hit().getLocation();
                }
            }
            cachedSubLevelId = hitSubLevelId;
            cachedHitWorld = hitWorld;
        } else {
            hitSubLevelId = cachedSubLevelId;
            hitWorld = cachedHitWorld;
        }

        boolean hasTarget = hitSubLevelId != null;
        if (!hasTarget) {
            if (acquireTicks > 0 || locked) {
                reset();
            }
            // ЛКМ без захвата — подсказка (не чаще раза в 2 с).
            if (mc.options.keyAttack.isDown() && System.currentTimeMillis() - lastHintMs > 2000) {
                player.displayClientMessage(Component.translatable("message.vestalihy.verba_not_locked").withStyle(ChatFormatting.YELLOW), true);
                lastHintMs = System.currentTimeMillis();
            }
            return;
        }

        // Смена цели — захват заново.
        if (!hitSubLevelId.equals(targetSubLevelId)) {
            acquireTicks = 0;
            locked = false;
            targetSubLevelId = hitSubLevelId;
        }
        targetLocalPos = worldToSublevel(mc.level, hitSubLevelId, hitWorld);

        if (!locked) {
            acquireTicks++;
            // Жужжание ГГЦ при захвате (2 секунды).
            if (acquireTicks % 4 == 0) {
                player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.35f, 1.45f);
            }
            if (acquireTicks % 10 == 0) {
                player.displayClientMessage(Component.translatable("message.vestalihy.verba_acquiring").withStyle(ChatFormatting.AQUA), true);
            }
            if (acquireTicks >= ACQUIRE_TICKS) {
                locked = true;
                // Цель захвачена = ПУСК РАЗРЕШЁН: один длинный писк.
                player.playNotifySound(ModSounds.VERBA_LAUNCH.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                player.displayClientMessage(Component.translatable("message.vestalihy.verba_locked").withStyle(ChatFormatting.GREEN), true);
            }
        }

        // ----- Пуск (ЛКМ) -----
        if (mc.options.keyAttack.isDown() && locked && targetLocalPos != null
                && System.currentTimeMillis() - lastFireMs > 1000) {
            PacketDistributor.sendToServer(new VerbaFirePacket(targetSubLevelId,
                    targetLocalPos.x, targetLocalPos.y, targetLocalPos.z));
            lastFireMs = System.currentTimeMillis();
            reset();
        }
    }

    @Nullable
    private static Vec3 worldToSublevel(net.minecraft.world.level.Level level, UUID subLevelId, Vec3 worldPos) {
        Object subLevel = SableHelper.getSubLevelById(level, subLevelId);
        return subLevel == null ? null : SableHelper.worldToSublevel(subLevel, worldPos);
    }

    private static void reset() {
        acquireTicks = 0;
        locked = false;
        targetSubLevelId = null;
        targetLocalPos = null;
        cachedSubLevelId = null;
        cachedHitWorld = null;
    }
}
