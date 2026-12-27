package com.craftix.hostile_humans.entity.entities;

import com.craftix.hostile_humans.HostileHumans;
import com.craftix.hostile_humans.entity.HumanEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModEntityType {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, HostileHumans.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<Human>> HUMAN1 = ENTITIES.register("human_tier1",
            () -> EntityType.Builder.<Human>of((entityEntityType, level) -> new Human(entityEntityType, level, HumanTier.LEVEL1), HumanEntity.CATEGORY)
                    .sized(0.6F, 1.8F).clientTrackingRange(16).build("human_tier1"));
    public static final DeferredHolder<EntityType<?>, EntityType<Human>> HUMAN2 = ENTITIES.register("human_tier2",
            () -> EntityType.Builder.<Human>of((entityEntityType, level) -> new Human(entityEntityType, level, HumanTier.LEVEL2), HumanEntity.CATEGORY)
                    .sized(0.6F, 1.8F).clientTrackingRange(16).build("human_tier2"));
    public static final DeferredHolder<EntityType<?>, EntityType<Human>> ROAMER = ENTITIES.register("human_roamer",
            () -> EntityType.Builder.<Human>of((entityEntityType, level) -> new Human(entityEntityType, level, HumanTier.ROAMER), HumanEntity.CATEGORY)
                    .sized(0.6F, 1.8F).clientTrackingRange(16).build("human_roamer"));
    public static final DeferredHolder<EntityType<?>, EntityType<SpawnerEntity>> SPAWNER_ENTITY = ENTITIES.register("human_group",
            () -> EntityType.Builder.of(SpawnerEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F).clientTrackingRange(16).build("human_group"));

    protected ModEntityType() {

    }

    public static void entityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(HUMAN1.get(), Human.createAttributes().build());
        event.put(HUMAN2.get(), Human.createAttributes().build());
        event.put(ROAMER.get(), Human.createAttributes().build());
        event.put(SPAWNER_ENTITY.get(), Human.createAttributes().build());
    }
}
