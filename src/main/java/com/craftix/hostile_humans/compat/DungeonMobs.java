package com.craftix.hostile_humans.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;

public class DungeonMobs {

    @Nullable
    public static EntityType<?> getRedstoneGolem() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("dungeons_mobs", "redstone_golem")).orElse(null);
    }
}
