package com.vestalihy.compat;

import com.mojang.logging.LogUtils;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

public final class SableBlueprintHelper {
    private static boolean registered = false;

    private SableBlueprintHelper() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        try {
            Class<?> registryClass = Class.forName("dev.rew1nd.sableschematicapi.api.blueprint.SableBlueprintMapperRegistry");
            Class<?> mapperInterface = Class.forName("dev.rew1nd.sableschematicapi.api.blueprint.SableBlueprintBlockMapper");

            Object mapperProxy = Proxy.newProxyInstance(
                SableBlueprintHelper.class.getClassLoader(),
                new Class<?>[]{mapperInterface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        String methodName = method.getName();
                        if (methodName.equals("save")) {
                            return handleSave(args[0], (CompoundTag) args[1]);
                        } else if (methodName.equals("afterLoadBlockEntity")) {
                            handleAfterLoad(args[0], (BlockEntity) args[1], (CompoundTag) args[2]);
                            return null;
                        }
                        if (methodName.equals("toString")) return "VestalihySableBlueprintMapper";
                        if (methodName.equals("equals")) return proxy == args[0];
                        if (methodName.equals("hashCode")) return System.identityHashCode(proxy);
                        return null;
                    }
                }
            );

            Method registerMethod = registryClass.getMethod("register", BlockEntityType.class, mapperInterface);
            registerMethod.invoke(null, ModBlockEntities.COMMANDER_SCOPE_BLOCK_ENTITY.get(), mapperProxy);
            registerMethod.invoke(null, ModBlockEntities.AIMING_BLOCK_ENTITY.get(), mapperProxy);

            registered = true;
        } catch (Throwable t) {
        }
    }

    private static CompoundTag handleSave(Object context, CompoundTag defaultTag) {
        if (defaultTag == null) {
            return null;
        }
        try {
            Method getBlockEntityMethod = context.getClass().getMethod("blockEntity");
            BlockEntity be = (BlockEntity) getBlockEntityMethod.invoke(context);
            java.util.List<BlockPos> moduleList = null;
            int activeIndex = 0;

            if (be instanceof CommanderScopeBlockEntity cse) {
                moduleList = new java.util.ArrayList<>(cse.getOpticsModuleList());
                activeIndex = cse.getActiveOpticsIndex();
            } else if (be instanceof AimingBlockEntity abe) {
                moduleList = new java.util.ArrayList<>(abe.getOpticsModuleList());
                activeIndex = abe.getActiveOpticsIndex();
            }

            if (moduleList != null && !moduleList.isEmpty()) {
                Class<?> refClass = Class.forName("dev.rew1nd.sableschematicapi.api.blueprint.BlueprintBlockRef");
                net.minecraft.nbt.ListTag links = new net.minecraft.nbt.ListTag();
                for (BlockPos targetPos : moduleList) {
                    Object refOpt = getBlockRef(context, targetPos);
                    if (refOpt instanceof Optional<?> opt && opt.isPresent()) {
                        Object ref = opt.get();
                        Method subLevelIdMethod = ref.getClass().getMethod("subLevelId");
                        Method localPosMethod = ref.getClass().getMethod("localPos");

                        int subLevelId = (Integer) subLevelIdMethod.invoke(ref);
                        BlockPos localPos = (BlockPos) localPosMethod.invoke(ref);

                        CompoundTag linkTag = new CompoundTag();
                        linkTag.putInt("subLevelId", subLevelId);
                        linkTag.putInt("localX", localPos.getX());
                        linkTag.putInt("localY", localPos.getY());
                        linkTag.putInt("localZ", localPos.getZ());
                        links.add(linkTag);
                    }
                }

                if (!links.isEmpty()) {
                    CompoundTag tag = defaultTag.copy();
                    tag.put("vestalihy_blueprint_links", links);
                    tag.putInt("vestalihy_blueprint_active", activeIndex);
                    return tag;
                }
            }
        } catch (Throwable t) {
        }
        return defaultTag;
    }

    private static void handleAfterLoad(Object context, BlockEntity be, CompoundTag tag) {
        if (tag == null) {
            return;
        }
        try {
            Class<?> refClass = Class.forName("dev.rew1nd.sableschematicapi.api.blueprint.BlueprintBlockRef");
            Constructor<?> refConstructor = refClass.getConstructor(int.class, BlockPos.class);

            // Новый формат: список модулей оптики + активный индекс.
            if (tag.contains("vestalihy_blueprint_links", 9)) {
                net.minecraft.nbt.ListTag links = tag.getList("vestalihy_blueprint_links", 10);
                boolean mapped = false;
                for (int i = 0; i < links.size(); ++i) {
                    CompoundTag linkTag = links.getCompound(i);
                    BlockPos mappedPos = SableBlueprintHelper.mapLink(context, refConstructor, linkTag);
                    if (mappedPos != null) {
                        if (be instanceof CommanderScopeBlockEntity cse) {
                            cse.setOpticsModulePos(mappedPos);
                        } else if (be instanceof AimingBlockEntity abe) {
                            abe.setOpticsModulePos(mappedPos);
                        }
                        mapped = true;
                    }
                }
                if (mapped && be instanceof CommanderScopeBlockEntity cse2) {
                    cse2.setActiveOpticsIndex(tag.getInt("vestalihy_blueprint_active"));
                    be.setChanged();
                } else if (mapped && be instanceof AimingBlockEntity abe2) {
                    abe2.setActiveOpticsIndex(tag.getInt("vestalihy_blueprint_active"));
                    be.setChanged();
                }
                return;
            }

            // Старый формат (одиночный модуль).
            if (!tag.contains("vestalihy_blueprint_link", 10)) {
                return;
            }
            BlockPos mappedPos = SableBlueprintHelper.mapLink(context, refConstructor, tag.getCompound("vestalihy_blueprint_link"));
            if (mappedPos != null) {
                if (be instanceof CommanderScopeBlockEntity cse) {
                    cse.setOpticsModulePos(mappedPos);
                } else if (be instanceof AimingBlockEntity abe) {
                    abe.setOpticsModulePos(mappedPos);
                }
                be.setChanged();
            }
        } catch (Throwable t) {
        }
    }

    private static BlockPos mapLink(Object context, Constructor<?> refConstructor, CompoundTag linkTag) {
        try {
            int subLevelId = linkTag.getInt("subLevelId");
            int localX = linkTag.getInt("localX");
            int localY = linkTag.getInt("localY");
            int localZ = linkTag.getInt("localZ");
            Object refObj = refConstructor.newInstance(subLevelId, new BlockPos(localX, localY, localZ));
            return mapBlock(context, refObj);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object getBlockRef(Object context, BlockPos pos) {
        try {
            Method m = context.getClass().getMethod("blockRef", BlockPos.class);
            return m.invoke(context, pos);
        } catch (Throwable t1) {
            try {
                Method getSession = context.getClass().getMethod("session");
                Object session = getSession.invoke(context);
                Method m = session.getClass().getMethod("blockRef", BlockPos.class);
                return m.invoke(session, pos);
            } catch (Throwable t2) {
                return null;
            }
        }
    }

    private static BlockPos mapBlock(Object context, Object ref) {
        try {
            Method m = context.getClass().getMethod("mapBlock", ref.getClass());
            return (BlockPos) m.invoke(context, ref);
        } catch (Throwable t1) {
            try {
                Method getSession = context.getClass().getMethod("session");
                Object session = getSession.invoke(context);
                Method m = session.getClass().getMethod("mapBlock", ref.getClass());
                return (BlockPos) m.invoke(session, ref);
            } catch (Throwable t2) {
                return null;
            }
        }
    }
}
