package com.vestalihy.recipe;

import com.vestalihy.item.InvarMMediumCartridgeItem;
import com.vestalihy.item.PhotoreceiverItem;
import com.vestalihy.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import riftyboi.cbcmodernwarfare.munitions.ItemStackDataUtil;

/**
 * Крафты Medium Cannon-патрона 9М119М1 (два варианта, один рецепт-тип):
 *
 * A) заполненная гильза CBC MW (cbcmodernwarfare:filled_mediumcannon_cartridge)
 *    + снаряд 9М119М1 (invar_m_medium_round)
 *    -> гильза 9М119М1 (invar_m_medium_cartridge) со снарядом внутри.
 *
 * B) гильза 9М119М1 (со снарядом, без детонатора)
 *    + привязанный Фотоприёмник
 *    -> та же гильза, но во вложенный снаряд записан Фотоприёмник-детонатор
 *       с его привязкой к прицелу (FUZE-компонент round'а).
 */
public class InvarMCartridgeRecipe extends CustomRecipe {

    private static Item mwFilledCartridge() {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("cbcmodernwarfare", "filled_mediumcannon_cartridge"));
    }

    public InvarMCartridgeRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isMwFilledCartridge(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == mwFilledCartridge();
    }

    private static boolean isRound(ItemStack stack) {
        return stack.is(ModItems.INVAR_M_MEDIUM_ROUND.get());
    }

    private static boolean isOurCartridge(ItemStack stack) {
        return stack.getItem() instanceof InvarMMediumCartridgeItem;
    }

    private static ItemStack roundOf(ItemStack cartridge) {
        return ItemStackDataUtil.getProjectile(cartridge);
    }

    private static boolean cartridgeHasFuze(ItemStack cartridge) {
        ItemStack round = roundOf(cartridge);
        return !round.isEmpty() && !ItemStackDataUtil.getFuze(round).isEmpty();
    }

    private static boolean isBoundPhotoreceiver(ItemStack stack) {
        return stack.getItem() instanceof PhotoreceiverItem && PhotoreceiverItem.getScopePos(stack) != null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        // Вариант A: заполненная гильза MW + снаряд.
        boolean aCartridge = false, aRound = false;
        // Вариант B: наша гильза (снаряд внутри, без детонатора) + привязанный Фотоприёмник.
        boolean bCartridge = false, bReceiver = false;
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (isMwFilledCartridge(stack) && !aCartridge) {
                aCartridge = true;
            } else if (isRound(stack) && !aRound) {
                aRound = true;
            } else if (isOurCartridge(stack) && !cartridgeHasFuze(stack) && !bCartridge) {
                bCartridge = true;
            } else if (isBoundPhotoreceiver(stack) && !bReceiver) {
                bReceiver = true;
            } else {
                return false;
            }
        }
        return (aCartridge && aRound) || (bCartridge && bReceiver);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        // Вариант A: гильза MW + снаряд -> наша гильза со снарядом.
        ItemStack mwCartridge = ItemStack.EMPTY;
        ItemStack round = ItemStack.EMPTY;
        // Вариант B: наша гильза + привязанный Фотоприёмник.
        ItemStack ourCartridge = ItemStack.EMPTY;
        ItemStack receiver = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (isMwFilledCartridge(stack)) {
                mwCartridge = stack.copy();
            } else if (isRound(stack)) {
                round = stack.copy();
            } else if (isOurCartridge(stack)) {
                ourCartridge = stack.copy();
            } else if (isBoundPhotoreceiver(stack)) {
                receiver = stack.copy();
            }
        }
        if (!mwCartridge.isEmpty() && !round.isEmpty()) {
            // Вариант A: снаряд -> PROJECTILE-компонент нашей гильзы.
            round.setCount(1);
            ItemStack cartridge = new ItemStack(ModItems.INVAR_M_MEDIUM_CARTRIDGE.get());
            ItemStackDataUtil.setProjectile(cartridge, round);
            return cartridge;
        }
        if (!ourCartridge.isEmpty() && !receiver.isEmpty()) {
            // Вариант B: Фотоприёмник (с его привязкой) -> FUZE вложенного снаряда.
            ItemStack roundInCartridge = roundOf(ourCartridge);
            if (roundInCartridge.isEmpty()) {
                roundInCartridge = new ItemStack(ModItems.INVAR_M_MEDIUM_ROUND.get());
            }
            receiver.setCount(1);
            ItemStackDataUtil.setFuze(roundInCartridge, receiver);
            ItemStackDataUtil.setProjectile(ourCartridge, roundInCartridge);
            return ourCartridge;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // Вариант A: заполненная гильза MW после крафта превращается в пустую.
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); ++i) {
            if (isMwFilledCartridge(input.getItem(i))) {
                ItemStack empty = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath("cbcmodernwarfare", "empty_mediumcannon_cartridge")));
                if (!empty.isEmpty()) {
                    remaining.set(i, empty);
                }
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return com.vestalihy.registry.ModRecipes.INVAR_M_CARTRIDGE_SERIALIZER.get();
    }
}
