/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.vestalihy.registry;

import com.vestalihy.entity.MalytkaEntity;
import com.vestalihy.entity.MalytkaLauncherEntity;
import com.vestalihy.entity.PeriscopeEntity;
import com.vestalihy.entity.PturEntity;
import com.vestalihy.entity.PturJetEntity;
import com.vestalihy.entity.TowEntity;
import com.vestalihy.entity.TubusEntity;
import com.vestalihy.entity.TubusKdEntity;
import com.vestalihy.entity.TubusTowEntity;
import com.vestalihy.entity.TubusTowKdEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create((ResourceKey)Registries.ENTITY_TYPE, (String)"vestalihy");
    public static final DeferredHolder<EntityType<?>, EntityType<TubusEntity>> TUBUS = ENTITIES.register("tubus", () -> EntityType.Builder.of(TubusEntity::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).noSummon().build("tubus"));
    public static final DeferredHolder<EntityType<?>, EntityType<TubusKdEntity>> TUBUS_KD = ENTITIES.register("tubus_kd", () -> EntityType.Builder.of(TubusKdEntity::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).noSummon().build("tubus_kd"));
    public static final DeferredHolder<EntityType<?>, EntityType<TubusTowEntity>> TUBUS_TOW = ENTITIES.register("tubus_tow", () -> EntityType.Builder.of(TubusTowEntity::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).noSummon().build("tubus_tow"));
    public static final DeferredHolder<EntityType<?>, EntityType<TubusTowKdEntity>> TUBUS_TOW_KD = ENTITIES.register("tubus_tow_kd", () -> EntityType.Builder.of(TubusTowKdEntity::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).noSummon().build("tubus_tow_kd"));
    public static final DeferredHolder<EntityType<?>, EntityType<PturEntity>> PTUR = ENTITIES.register("ptur", () -> EntityType.Builder.of(PturEntity::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(512).updateInterval(1).build("ptur"));
    public static final DeferredHolder<EntityType<?>, EntityType<TowEntity>> TOW = ENTITIES.register("tow", () -> EntityType.Builder.of(TowEntity::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(512).updateInterval(1).build("tow"));
    public static final DeferredHolder<EntityType<?>, EntityType<PturJetEntity>> PTUR_JET = ENTITIES.register("ptur_jet", () -> EntityType.Builder.of(PturJetEntity::new, (MobCategory)MobCategory.MISC).sized(0.8f, 0.8f).fireImmune().noSummon().build("ptur_jet"));
    public static final DeferredHolder<EntityType<?>, EntityType<MalytkaLauncherEntity>> MALYTKA_LAUNCHER = ENTITIES.register("malytka_launcher", () -> EntityType.Builder.of(MalytkaLauncherEntity::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).noSummon().build("malytka_launcher"));
    public static final DeferredHolder<EntityType<?>, EntityType<MalytkaEntity>> MALYTKA = ENTITIES.register("malytka", () -> EntityType.Builder.of(MalytkaEntity::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(512).updateInterval(1).build("malytka"));
    public static final DeferredHolder<EntityType<?>, EntityType<PeriscopeEntity>> PERISCOPE = ENTITIES.register("periscope", () -> EntityType.Builder.of(PeriscopeEntity::new, (MobCategory)MobCategory.MISC).sized(0.35f, 0.8f).noSummon().build("periscope"));
    // Оба снаряда входят в RPL-тег precise_motion (data/ritchiesprojectilelib/tags/
    // entity_type/precise_motion.json) — как все CBC-снаряды: сервер шлёт точную
    // синхронизацию каждый тик, ванильные пакеты движения подавлены.
    public static final DeferredHolder<EntityType<?>, EntityType<com.vestalihy.entity.InvarMProjectile>> INVAR_M_PROJECTILE = ENTITIES.register("invar_m_projectile", () -> EntityType.Builder.of(com.vestalihy.entity.InvarMProjectile::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(512).updateInterval(1).noSummon().build("invar_m_projectile"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.vestalihy.entity.InvarMMediumProjectile>> INVAR_M_MEDIUM_PROJECTILE = ENTITIES.register("invar_m_medium_projectile", () -> EntityType.Builder.of(com.vestalihy.entity.InvarMMediumProjectile::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(512).updateInterval(1).noSummon().build("invar_m_medium_projectile"));
    // ПЗРК «Верба»: ракета 9М340 с рук игрока, самонаведение на Sable-конструкцию.
    public static final DeferredHolder<EntityType<?>, EntityType<com.vestalihy.entity.VerbaRocketEntity>> VERBA_ROCKET = ENTITIES.register("verba_rocket", () -> EntityType.Builder.of(com.vestalihy.entity.VerbaRocketEntity::new, (MobCategory)MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(512).updateInterval(1).noSummon().build("verba_rocket"));
}

