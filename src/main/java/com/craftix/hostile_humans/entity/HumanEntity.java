package com.craftix.hostile_humans.entity;

import com.craftix.hostile_humans.HumanUtil;
import com.craftix.hostile_humans.entity.ai.control.HumanEntityWalkControl;
import com.craftix.hostile_humans.entity.data.HumanData;
import com.craftix.hostile_humans.entity.data.HumanServerData;
import com.craftix.hostile_humans.entity.entities.Human;
import com.craftix.hostile_humans.entity.type.human.PickUpLoot;
import com.google.common.collect.Lists;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

import javax.annotation.Nullable;

public class HumanEntity extends HumanMobEntityData {

    public static final MobCategory CATEGORY = MobCategory.CREATURE;
    protected PickUpLoot pick;

    public HumanEntity(EntityType<? extends HumanEntity> entityType, Level level) {
        super(entityType, level);

        this.setSyncReference(this);
        navigation.setCanFloat(true);
        setDataSyncNeeded();
        this.moveControl = new HumanEntityWalkControl(this);

        this.setAggressionLevel(AggressionMode.AGGRESSIVE_MONSTER);
        this.pick = new PickUpLoot(this, level);
    }

    public Item getTameItem() {
        return null;
    }

    public Ingredient getFoodItems() {
    	List<ItemStack> all = Lists.newArrayList(HumanUtil.EDIBLE_ITEMS);
    	all.addAll(Lists.newArrayList(HumanUtil.EDIBLE_ITEMS_2));
    	all.addAll(Lists.newArrayList(Human.EXTRA_EDIBLE_ITEMS));
        return Ingredient.of(all.stream());
    }

    protected void pet() {
        if (this.getHealth() < this.getMaxHealth()) {
            this.setHealth((float) (this.getHealth() + 0.1));
        }
    }

    public void follow() {

        this.setOrderedToSit(false);
        this.navigation.recomputePath();
    }

    public boolean eat(ItemStack itemStack, Player player) {
        if (!canEat(itemStack)) {
            return false;
        }
        this.gameEvent(GameEvent.ENTITY_INTERACT, player);

        FoodProperties food = itemStack.getFoodProperties(this);
        this.heal(food != null ? food.nutrition() : 0.5F);
        if (food != null) {
            for (FoodProperties.PossibleEffect possibleEffect : food.effects()) {
                if (!this.level().isClientSide && this.getRandom().nextFloat() < possibleEffect.probability()) {
                    this.addEffect(possibleEffect.effect());
                }
            }
        }
        if (player != null && !player.getAbilities().instabuild) {
            itemStack.shrink(1);
        }
        this.gameEvent(GameEvent.EAT);
        return true;
    }

    public boolean canEat() {
        return this.getHealth() < this.getMaxHealth() && ((Human)this).needsFood();
    }

    public boolean canEat(ItemStack itemStack) {
        return this.isFood(itemStack) && this.getHealth() < this.getMaxHealth() && ((Human)this).needsFood();
    }

    protected void sit() {
        this.setOrderedToSit(true);
        this.navigation.stop();
        entityData.set(DATA_SIT_POS, this.blockPosition());
        super.setTarget(null);
    }

    @Override
    public void tick() {
        super.tick();
        pick.tick();
    }

    public void handleCommand(HumanCommand command) {
        switch (command) {
            case SIT -> sit();
            case FOLLOW -> follow();
            case SIT_FOLLOW_TOGGLE -> {
                if (isOrderedToSit()) {

                    follow();
                } else {
                    sit();
                }
            }
            case AGGRESSION_LEVEL_TOGGLE -> this.toggleAggressionLevel();
            case PET -> pet();
        }
    }

    public void finalizeSpawn() {
        if (!this.hasCustomName()) {
//            this.setCustomName(this.getCustomHumanMobNameComponent());
        }
        registerData();
    }

    public void sendOwnerMessage(Component component) {
        LivingEntity owner = this.getOwner();
        if (component != null && owner instanceof Player player) {
            player.displayClientMessage(component, false);
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public float getSoundVolume() {
        return 1.0F;
    }

    @Override
    public void setTarget(@Nullable LivingEntity livingEntity) {
        if (this.getTarget() == livingEntity) {
            return;
        }

        if (livingEntity == null || !livingEntity.isAlive()) {
            super.setTarget(null);
            setDataSyncNeeded();
            return;
        }

        super.setTarget(livingEntity);
        setDataSyncNeeded();
    }

    @Override
    public void tame(Player player) {
        super.tame(player);

        if (player instanceof ServerPlayer) {
            this.registerData();
        }
    }

    @Override
    public HumanEntity getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return null;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;

        // ItemStack itemStack = player.getItemInHand(player.getUsedItemHand());

        // if (this.level.isClientSide) {
        //     return InteractionResult.PASS;
        // }

        // if (this.canEat(itemStack) && this.eat(itemStack, player)) {
        //     return InteractionResult.sidedSuccess(this.level.isClientSide);
        // }

        // return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        if (this.getFoodItems() != null) {
            return this.getFoodItems().test(itemStack);
        }

        return false;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        setDataSyncNeeded();
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficulty, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        spawnGroupData = super.finalizeSpawn(serverLevelAccessor, difficulty, mobSpawnType, spawnGroupData);

        finalizeSpawn();

        return spawnGroupData;
    }

    @Override
    protected void dropEquipment() {
        HumanData humanMobEntityData;
        if (!this.level().isClientSide) {

            humanMobEntityData = HumanServerData.get().getHumanMob(getUUID());

            if (humanMobEntityData == null) {
                return;
            }

            float dropChance = 0.2f; //move to config

            NonNullList<ItemStack> inventory = humanMobEntityData.getInventoryItems();
            if (inventory != null) {
                for (ItemStack itemstack : inventory) {
                    if (!itemstack.isEmpty() && !EnchantmentHelper.has(itemstack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {

                        if (this.getMainHandItem() == itemstack) {
                            if (random.nextFloat() < dropChance)
                                this.spawnAtLocation(itemstack);
                        } else {
                            this.spawnAtLocation(itemstack);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        clearFire();
        dropLeash(true, true);
        removeAllEffects();
    }

    @Override
    public void setOrderedToSit(boolean sit) {
        if (this.isOrderedToSit() != sit) {
            super.setOrderedToSit(sit);
            setDataSyncNeeded();
        }
    }
}
