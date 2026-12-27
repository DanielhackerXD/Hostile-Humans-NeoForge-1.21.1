package com.craftix.hostile_humans.compat;

import com.craftix.hostile_humans.entity.entities.Human;
import com.craftix.hostile_humans.entity.entities.HumanInventoryGenerator;
import com.craftix.hostile_humans.entity.entities.HumanTier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

import static net.minecraft.world.item.Items.IRON_HELMET;

public class ImmersiveArmors {

    public static void apply(Human human, float damagePercentMin, float damagePercentMax) {
        RandomSource random = human.getRandom();
        int equipmentLevel;
        switch (human.getTier()) {
            case LEVEL2 -> equipmentLevel = random.nextInt(5, 8);
            case ROAMER -> equipmentLevel = random.nextInt(3, 6);
            default -> equipmentLevel = random.nextInt(0, 3);
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                continue;
            }
            Item item = getItemForSlot(slot, equipmentLevel);
            if (item != null) {
                human.setItemSlot(slot, HumanInventoryGenerator.damage(human, item.getDefaultInstance(), damagePercentMin, damagePercentMax));
            }
        }
    }

    // Material picked for each equipment level, 0-7
    private static final String[] MATERIALS = {"wooden", "warrior", "warrior", "divine", "prismarine", "slime", "wooden", "heavy"};

    public static Item getItemForSlot(EquipmentSlot equipmentSlot, int equipmentLevel) {
        if (equipmentLevel < 0 || equipmentLevel >= MATERIALS.length) {
            return null;
        }

        String material = MATERIALS[equipmentLevel];
        String piece = switch (equipmentSlot) {
            case HEAD -> "_helmet";
            case CHEST -> "_chestplate";
            case LEGS -> "_leggings";
            case FEET -> "_boots";
            default -> null;
        };
        if (piece == null) {
            return null;
        }
        if (equipmentSlot == EquipmentSlot.HEAD && material.equals("warrior")) {
            return IRON_HELMET;
        }
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("immersive_armors", material + piece)).orElse(null);
    }
}
