package com.vestalihy.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class VestalihyMixinPlugin
implements IMixinConfigPlugin {
    public void onLoad(String string) {
    }

    public String getRefMapperConfig() {
        return null;
    }

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String requiredMod = requiredModFor(mixinClassName);
        if (requiredMod == null) {
            return true;
        }
        try {
            boolean loaded = FMLLoader.getLoadingModList().getMods().stream()
                    .anyMatch(modInfo -> requiredMod.equals(modInfo.getModId()));
            if (!loaded) {
                return false;
            }
            String resource = targetClassName.replace('.', '/') + ".class";
            return Thread.currentThread().getContextClassLoader().getResource(resource) != null
                    || this.getClass().getClassLoader().getResource(resource) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Модификаторы для миксинов, которые трогают классы опциональных модов. */
    private static String requiredModFor(String mixinClassName) {
        if (mixinClassName.contains("MixinSynaxis")) return "synaxis";
        if (mixinClassName.contains("MixinSableEntitySubLevelUtil")
                || mixinClassName.contains("MixinFancySubLevelRenderDispatcher")
                || mixinClassName.contains("MixinVanillaSubLevelRenderDispatcher")
                || mixinClassName.contains("MixinGameRendererSeatView")) return "sable";
        if (mixinClassName.contains(".flame.")) return "veil";
        if (mixinClassName.contains("MixinERABlock")
                || mixinClassName.contains("AccessorMediumcannonFuzedProjectile")) return "cbcmodernwarfare";
        if (mixinClassName.contains("MixinCannonMountPoint")
                || mixinClassName.contains("MixinMountedBigCannonContraption")
                || mixinClassName.contains("AccessorFuzedBigCannonProjectile")) return "createbigcannons";
        return null;
    }

    public void acceptTargets(Set<String> set, Set<String> set2) {
    }

    public List<String> getMixins() {
        return null;
    }

    public void preApply(String string, ClassNode classNode, String string2, IMixinInfo iMixinInfo) {
    }

    public void postApply(String string, ClassNode classNode, String string2, IMixinInfo iMixinInfo) {
    }
}
