package com.vestalihy.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.vestalihy.block.InvarMShellBlock;
import com.vestalihy.block.ThrowingDeviceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.CannonMountPoint;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Интеграция метательного устройства с механической рукой (точка CBC на лафете):
 *  — рука умеет вставлять метательное устройство в орудие с заряженным Инвар-М
 *    (со сдвигом снаряда вперёд, как это делает картридж);
 *  — охрана: рука не вставит картридж Medium Cannon к заряженному Инвар-М
 *    (чтобы случайно не попал не тот пропеллент).
 *
 * QuickfiringBreechBlockEntity/CBCConfigs трогаем через рефлексию: их иерархия
 * (SmartBlockEntity/ConfigBase) отсутствует в slim-джаре Create на компиляции.
 */
@Mixin(value = CannonMountPoint.class, remap = false)
public abstract class MixinCannonMountPoint {

    private static boolean reflectionResolved = false;
    private static Class<?> qfBreechClass = null;
    private static Method qfCanBeAutoLoaded = null;
    private static Method qfSetLoadingCooldown = null;
    private static Object qfCooldownConfigValue = null;

    private static void resolveReflection() {
        if (reflectionResolved) {
            return;
        }
        reflectionResolved = true;
        try {
            qfBreechClass = Class.forName("rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity");
            qfCanBeAutoLoaded = qfBreechClass.getMethod("canBeAutomaticallyLoaded");
            qfSetLoadingCooldown = qfBreechClass.getMethod("setLoadingCooldown", int.class);
        } catch (Throwable t) {
            qfBreechClass = null;
        }
        try {
            Class<?> cfgClass = Class.forName("rbasamoyai.createbigcannons.config.CBCConfigs");
            Object serverCfg = cfgClass.getMethod("server").invoke(null);
            Object cannonsCfg = serverCfg.getClass().getField("cannons").get(serverCfg);
            Field cooldownField = cannonsCfg.getClass().getField("quickfiringBreechLoadingCooldown");
            qfCooldownConfigValue = cooldownField.get(cannonsCfg);
        } catch (Throwable t) {
            qfCooldownConfigValue = null;
        }
    }

    private static boolean canBreechAutoLoad(Object breech) {
        try {
            return (Boolean) qfCanBeAutoLoaded.invoke(breech);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void setBreechCooldown(Object breech) {
        try {
            int cooldown = (Integer) qfCooldownConfigValue.getClass().getMethod("get").invoke(qfCooldownConfigValue);
            qfSetLoadingCooldown.invoke(breech, cooldown);
        } catch (Throwable ignored) {
            // Кулдаун — рейт-лимит; не критично.
        }
    }

    @Inject(method = "bigCannonInsert", at = @At("HEAD"), cancellable = true)
    private static void vestalihy$throwingDeviceArmInsert(ItemStack stack, boolean simulate, MountedBigCannonContraption bigCannon, PitchOrientedContraptionEntity poce, CallbackInfoReturnable<ItemStack> cir) {
        Block fromBlock = stack.getItem() instanceof BlockItem blockItem ? blockItem.getBlock() : null;

        // 1) Охрана: картридж не вставляется за Инвар-М (там должно быть метательное устройство).
        if (fromBlock instanceof BigCartridgeBlock) {
            if (MixinCannonMountPoint.firstLoadedBlock(bigCannon) instanceof InvarMShellBlock) {
                cir.setReturnValue(stack);
            }
            return;
        }

        // 2) Вставка метательного устройства рукой.
        if (!(fromBlock instanceof ThrowingDeviceBlock)) {
            return;
        }
        resolveReflection();
        if (qfBreechClass == null) {
            return;
        }

        Direction pushDirection = bigCannon.initialOrientation();
        BlockPos startPos = bigCannon.getStartPos();
        BlockPos breechPos = startPos.relative(pushDirection.getOpposite());
        BlockEntity breechBe = bigCannon.presentBlockEntities.get(breechPos);
        if (!qfBreechClass.isInstance(breechBe) || !MixinCannonMountPoint.canBreechAutoLoad(breechBe)) {
            return;
        }

        // Ствол за казёнником должен быть пуст (как у ванильной автозагрузки).
        BlockPos nextPos = startPos.relative(pushDirection);
        int barrelLength = 0;
        while (bigCannon.presentBlockEntities.get(nextPos) instanceof IBigCannonBlockEntity cbe) {
            if (!cbe.cannonBehavior().block().state().isAir()) {
                return;
            }
            nextPos = nextPos.relative(pushDirection);
            ++barrelLength;
        }
        if (barrelLength == 0) {
            return;
        }

        // Устройство кладётся ЗА заряженный Инвар-М (как картридж за снаряд).
        if (!(MixinCannonMountPoint.firstLoadedBlock(bigCannon) instanceof InvarMShellBlock)) {
            return;
        }

        if (!simulate) {
            CannonMountPoint.loadCartridge(stack, (ThrowingDeviceBlock) fromBlock, (AbstractContraptionEntity) poce, bigCannon);
            MixinCannonMountPoint.setBreechCooldown(breechBe);
        }
        ItemStack copy = stack.copy();
        copy.shrink(1);
        cir.setReturnValue(copy);
    }

    private static Block firstLoadedBlock(MountedBigCannonContraption cannon) {
        BlockEntity be = cannon.presentBlockEntities.get(cannon.getStartPos());
        if (be instanceof IBigCannonBlockEntity cbe) {
            return cbe.cannonBehavior().block().state().getBlock();
        }
        return null;
    }
}
