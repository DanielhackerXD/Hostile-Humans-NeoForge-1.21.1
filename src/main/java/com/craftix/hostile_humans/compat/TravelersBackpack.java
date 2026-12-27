package com.craftix.hostile_humans.compat;

import com.craftix.hostile_humans.entity.entities.ModEntityType;
import com.craftix.hostile_humans.HostileHumans;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.List;

public class TravelersBackpack {
    private static final String BACK_SLOT = "back";
    private static final String BACKPACK_MOD = "travelersbackpack";

    public static void apply(LivingEntity living) {
        if (living.getRandom().nextInt(0, 3) != 0) {
            return;
        }

        CuriosApi.getCuriosInventory(living).ifPresent(curiosInventory ->
                curiosInventory.getStacksHandler(BACK_SLOT).ifPresent(backSlot -> equipBackpack(curiosInventory, backSlot, living))
        );
    }

    private static void equipBackpack(ICuriosItemHandler curiosInventory, ICurioStacksHandler backSlot, LivingEntity living) {
        if (backSlot.getStacks().getSlots() <= 0 || !backSlot.getStacks().getStackInSlot(0).isEmpty()) {
            return;
        }

        ItemStack backpack = pickBackpack(living);
        if (backpack.isEmpty()) {
            return;
        }

        setSleepingBagColor(backpack, DyeColor.values()[living.getRandom().nextInt(DyeColor.values().length)].getId());
        curiosInventory.setEquippedCurio(BACK_SLOT, 0, backpack);
    }

    @SuppressWarnings("unchecked")
    private static void setSleepingBagColor(ItemStack backpack, int color) {
        DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath(BACKPACK_MOD, "sleeping_bag_color"));
        if (type != null) {
            backpack.set((DataComponentType<Integer>) type, color);
        }
    }

    // The list is rebuilt whenever that mod's config reloads, so it is read again each time.
    @SuppressWarnings("unchecked")
    private static List<Item> getOverworldBackpacks() {
        try {
            Object value = Class.forName("com.tiviacz.travelersbackpack.init.ModItems").getField("COMPATIBLE_OVERWORLD_BACKPACK_ENTRIES").get(null);
            return value instanceof List<?> list ? (List<Item>) list : List.of();
        } catch (ReflectiveOperationException | LinkageError error) {
            HostileHumans.LOGGER.debug("Could not read Traveler's Backpack mob backpack list", error);
            return List.of();
        }
    }

    private static ItemStack pickBackpack(LivingEntity living) {
        List<Item> entries = getOverworldBackpacks();
        if (entries.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack standardBackpack = BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(BACKPACK_MOD, "standard"))
                .map(Item::getDefaultInstance)
                .orElse(ItemStack.EMPTY);
        for (int attempt = 0; attempt < 8; attempt++) {
            ItemStack backpack = entries.get(living.getRandom().nextInt(entries.size())).getDefaultInstance();
            String itemPath = getItemPath(backpack);

            if (itemPath.contains("end")) {
                continue;
            }

            if (living.getType() != ModEntityType.HUMAN2.get()
                    && (itemPath.contains("netherite")
                    || itemPath.contains("diamond")
                    || itemPath.contains("gold")
                    || itemPath.contains("emerald"))) {
                continue;
            }

            if (!standardBackpack.isEmpty() && living.getRandom().nextFloat() < 0.5f) {
                backpack = standardBackpack.copy();
            }

            return backpack;
        }

        return standardBackpack.isEmpty() ? ItemStack.EMPTY : standardBackpack.copy();
    }

    private static String getItemPath(ItemStack stack) {
        return stack.getItem().builtInRegistryHolder().key().location().getPath();
    }
}
