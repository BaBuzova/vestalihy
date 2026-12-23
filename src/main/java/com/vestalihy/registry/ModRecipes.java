package com.vestalihy.registry;

import com.vestalihy.recipe.InvarMCartridgeRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "vestalihy");

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InvarMCartridgeRecipe>> INVAR_M_CARTRIDGE_SERIALIZER =
            RECIPE_SERIALIZERS.register("invar_m_cartridge", () -> new SimpleCraftingRecipeSerializer<>(InvarMCartridgeRecipe::new));
}
