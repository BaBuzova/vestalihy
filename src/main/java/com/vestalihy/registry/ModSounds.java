/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.vestalihy.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create((ResourceKey)Registries.SOUND_EVENT, (String)"vestalihy");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERMAL_ON = SOUND_EVENTS.register("thermal_on", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"thermal_on")));
    public static final DeferredHolder<SoundEvent, SoundEvent> THERMAL_OFF = SOUND_EVENTS.register("thermal_off", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"thermal_off")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FONTS = SOUND_EVENTS.register("fonts", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"fonts")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FIRE_PTUR = SOUND_EVENTS.register("fire_ptur", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"fire_ptur")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ATGM_RELOAD = SOUND_EVENTS.register("atgm_reload", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"atgm_reload")));
    public static final DeferredHolder<SoundEvent, SoundEvent> NONONO = SOUND_EVENTS.register("nonono", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"nonono")));
    // ГГЦ «Вербы»: один длинный писк «ПУСК РАЗРЕШЁН» при захвате цели.
    public static final DeferredHolder<SoundEvent, SoundEvent> VERBA_LAUNCH = SOUND_EVENTS.register("verba_launch", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"verba_launch")));
}

