package com.craftix.hostile_humans;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import static com.craftix.hostile_humans.HostileHumans.MOD_ID;

public class EventHandlerMod {

    public static void addPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }

        boolean quark = ModList.get().isLoaded("quark");
        boolean mctb = ModList.get().isLoaded("mctb");
        boolean farmersdelight = ModList.get().isLoaded("farmersdelight");
        boolean waystones = ModList.get().isLoaded("waystones") && !Config.noWaystones.get();
        if (farmersdelight && waystones && quark && mctb)
            registerAddon(event, "craftin_farmers_waystones");
        else if (farmersdelight && quark && mctb)
            registerAddon(event, "craftin_farmers");
        else if (waystones && quark && mctb)
            registerAddon(event, "craftin_waystones");
        else if (farmersdelight && waystones)
            registerAddon(event, "farmers_waystones");
        else if (quark && mctb)
            registerAddon(event, "craftin");
        else if (farmersdelight)
            registerAddon(event, "farmers");
        else if (waystones)
            registerAddon(event, "waystones");
    }

    private static void registerAddon(final AddPackFindersEvent event, final String packName) {
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "datapacks/" + packName),
                PackType.SERVER_DATA,
                Component.literal(packName),
                PackSource.DEFAULT,
                true,
                Pack.Position.TOP
        );
    }
}
