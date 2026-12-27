package com.craftix.hostile_humans.sounds;

import com.craftix.hostile_humans.HostileHumans;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

public class ModSoundEvents {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, HostileHumans.MOD_ID);

    protected ModSoundEvents() {
    }
}
