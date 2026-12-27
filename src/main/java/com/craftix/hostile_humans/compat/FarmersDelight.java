package com.craftix.hostile_humans.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.craftix.hostile_humans.HumanUtil.EDIBLE_ITEMS;

public class FarmersDelight {

    private static final String[] FOODS = {
            "cooked_chicken_cuts",
            "cooked_bacon",
            "cooked_cod_slice",
            "cooked_salmon_slice",
            "cooked_mutton_chops",
            "smoked_ham",
            "barbecue_stick",
            "chicken_sandwich",
            "hamburger",
            "bacon_sandwich",
            "mutton_wrap",
            "beef_stew",
            "chicken_soup",
            "fish_stew",
            "baked_cod_stew",
            "bacon_and_eggs",
            "pasta_with_meatballs",
            "pasta_with_mutton_chop",
            "roasted_mutton_chops",
            "steak_and_potatoes",
            "grilled_salmon",
            "roast_chicken",
            "honey_glazed_ham",
            "shepherds_pie"
    };

    public static void addFoodItems() {
        var list = new ArrayList<>(List.of(EDIBLE_ITEMS));
        for (String food : FOODS) {
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("farmersdelight", food))
                    .map(Item::getDefaultInstance)
                    .ifPresent(list::add);
        }

        EDIBLE_ITEMS = list.toArray(new ItemStack[]{});
    }
}
