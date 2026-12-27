package com.craftix.hostile_humans.compat;

import com.craftix.hostile_humans.HostileHumans;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Villager Names integration. The package that mod uses differs between its releases, so it is
 * looked up at runtime instead of being compiled against.
 */
public class CollectiveVillagerNames {

    private static final String[] NAMES_CLASSES = {
            "com.serilum.villagernames.util.Names",
            "com.natamus.villagernames.util.Names",
            "com.serilum.villagernames_common_neoforge.util.Names",
            "com.natamus.villagernames_common_neoforge.util.Names"
    };

    private static boolean resolved;
    private static Method getRandomName;
    private static Field customNames;

    public static void nameEntity(Entity e) {
        resolve();
        if (getRandomName == null) return;
        try {
            if (getRandomName.invoke(null) instanceof String name && !name.isEmpty()) {
                e.setCustomName(Component.literal(name));
            }
        } catch (ReflectiveOperationException | LinkageError error) {
            disable(error);
        }
    }

    public static void addCustomName(String name) {
        resolve();
        if (customNames == null) return;
        try {
            if (customNames.get(null) instanceof List<?> list && !list.contains(name)) {
                @SuppressWarnings("unchecked")
                List<String> mutableList = (List<String>) list;
                mutableList.add(name);
            }
        } catch (ReflectiveOperationException | UnsupportedOperationException | LinkageError error) {
            disable(error);
        }
    }

    private static void resolve() {
        if (resolved) return;
        resolved = true;
        for (String className : NAMES_CLASSES) {
            try {
                Class<?> names = Class.forName(className);
                getRandomName = names.getMethod("getRandomName");
                customNames = findCustomNames(names);
                return;
            } catch (ReflectiveOperationException | LinkageError ignored) {
                getRandomName = null;
                customNames = null;
            }
        }
        HostileHumans.LOGGER.warn("Villager Names integration disabled, this version is not compatible");
    }

    private static Field findCustomNames(Class<?> names) throws NoSuchFieldException {
        try {
            return names.getField("customVillagerNames");
        } catch (NoSuchFieldException ignored) {
            return names.getField("customnames");
        }
    }

    private static void disable(Throwable error) {
        getRandomName = null;
        customNames = null;
        HostileHumans.LOGGER.warn("Villager Names integration disabled, this version is not compatible: {}", error.toString());
    }
}
