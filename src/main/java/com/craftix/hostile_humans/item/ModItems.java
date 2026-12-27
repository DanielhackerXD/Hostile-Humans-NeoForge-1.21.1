package com.craftix.hostile_humans.item;

import com.craftix.hostile_humans.HostileHumans;
import com.craftix.hostile_humans.entity.entities.ModEntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(HostileHumans.MOD_ID);
    public static final DeferredItem<Item> HUMAN1_SPAWN_EGG = ITEMS.register("human_tier1_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityType.HUMAN1, MapColor.COLOR_ORANGE.col,
                    MapColor.TERRACOTTA_WHITE.col,
                    new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> HUMAN2_SPAWN_EGG = ITEMS.register("human_tier2_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityType.HUMAN2, MapColor.COLOR_ORANGE.col,
                    MapColor.GOLD.col,
                    new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> ROAMER_SPAWN_EGG = ITEMS.register("human_roamer_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityType.ROAMER, MapColor.COLOR_ORANGE.col,
                    MapColor.COLOR_BLACK.col,
                    new Item.Properties().rarity(Rarity.EPIC)));
}
