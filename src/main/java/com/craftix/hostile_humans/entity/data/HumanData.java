package com.craftix.hostile_humans.entity.data;

import com.craftix.hostile_humans.entity.AggressionMode;
import com.craftix.hostile_humans.entity.HumanEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.BuiltInRegistries;

import javax.annotation.Nonnull;
import java.util.UUID;

public class HumanData {

    public static final String UUID_TAG = "UUID";
    private static final String ENTITY_AGGRESSION_LEVEL = "EntityAggressionLevel";
    private static final String ENTITY_DATA_TAG = "EntityData";
    private static final String ENTITY_ID_TAG = "EntityId";
    private static final String ENTITY_SITTING_TAG = "EntitySitting";
    private static final String ENTITY_TYPE_TAG = "EntityType";
    private static final String LEVEL_TAG = "Level";
    private static final String NAME_TAG = "Name";
    private static final String OWNER_NAME_TAG = "OwnerName";
    private static final String OWNER_TAG = "Owner";
    private static final String POSITION_TAG = "Position";
    private AggressionMode entityAggressionLevel = AggressionMode.PASSIVE;
    private BlockPos blockPos;
    private Level clientLevel;
    private CompoundTag entityData;
    private EntityType<?> entityType;
    private NonNullList<ItemStack> armorItems = NonNullList.withSize(4, ItemStack.EMPTY);
    private NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);
    private NonNullList<ItemStack> inventoryItems = NonNullList.withSize(30, ItemStack.EMPTY);
    private HumanEntity humanMobEntity;

    private ResourceKey<Level> level;
    private ServerLevel serverLevel;
    private String levelName = "";
    private String name = "";
    private String ownerName = "";
    private UUID humanMobUUID = null;
    private UUID ownerUUID = null;

    private boolean entitySitting = false;
    private boolean hasOwner = false;

    private int entityId;

    public HumanData(HumanEntity humanMob) {
        load(humanMob);
    }

    public HumanData(CompoundTag compoundTag, HolderLookup.Provider registries) {
        load(compoundTag, registries);
    }

    public boolean hasOwner() {
        return this.ownerUUID != null;
    }

    public UUID getUUID() {
        return this.humanMobUUID;
    }

    public String getName() {
        return this.name;
    }

    public UUID getOwnerUUID() {
        if (this.ownerUUID == null) {
            return null;
        }
        return this.ownerUUID;
    }

    public HumanEntity getHHFollowerEntity() {
        if (this.humanMobEntity == null) {
            Entity entity = null;
            if (this.serverLevel != null && this.humanMobUUID != null) {
                entity = this.serverLevel.getEntity(this.humanMobUUID);
            } else if (this.clientLevel != null && this.entityId > 0) {
                entity = this.clientLevel.getEntity(this.entityId);
            }
            if (entity instanceof HumanEntity humanEntity) {
                this.humanMobEntity = humanEntity;
            }
        }
        return this.humanMobEntity;
    }

    public NonNullList<ItemStack> getArmorItems() {
        return this.armorItems;
    }

    public void setArmorItems(NonNullList<ItemStack> armor) {
        this.armorItems = armor;
        this.setDirty();
    }

    public void setArmorItem(int index, ItemStack itemStack) {
        this.armorItems.set(index, itemStack);
        this.setDirty();
    }

    public NonNullList<ItemStack> getHandItems() {
        return this.handItems;
    }

    public void setHandItems(NonNullList<ItemStack> hand) {
        this.handItems = hand;
        this.setDirty();
    }

    public void setHandItem(int index, ItemStack itemStack) {
        this.handItems.set(index, itemStack);
        this.setDirty();
    }

    public NonNullList<ItemStack> getInventoryItems() {
        return this.inventoryItems;
    }

    public void setInventoryItem(int index, ItemStack itemStack) {
        this.inventoryItems.set(index, itemStack);
        this.setDirty();
    }

    @Nonnull
    public ItemStack getInventoryItem(int index) {
        return this.inventoryItems.get(index);
    }

    public int getInventoryItemsSize() {
        return this.inventoryItems.size();
    }

    public boolean storeInventoryItem(ItemStack itemStack) {
        if (itemStack.getMaxStackSize() > 1) {
            Item item = itemStack.getItem();
            int numberOfItems = itemStack.getCount();
            //               ⬇️⬇️ pick up limiter to 10 items ⬇️⬇️
            for (int index = getInventoryItemsSize() - 10; index < getInventoryItemsSize(); index++) {
                ItemStack existingItems = getInventoryItem(index);
                if (!existingItems.isEmpty() && existingItems.is(item)
                        && existingItems.getCount() + numberOfItems < existingItems.getMaxStackSize()) {
                    existingItems.grow(numberOfItems);
                    return true;
                }
            }
        }

        //               ⬇️⬇️ pick up limiter to 10 items ⬇️⬇️
        for (int index = getInventoryItemsSize() - 10; index < getInventoryItemsSize(); index++) {
            ItemStack existingItems = getInventoryItem(index);
            if (existingItems.isEmpty()) {
                setInventoryItem(index, itemStack);
                return true;
            }
        }

        return false;
    }

    public void load(HumanEntity humanMob) {
        this.humanMobEntity = humanMob;
        this.humanMobUUID = humanMob.getUUID();
        this.name = humanMob.getCustomHumanMobName();

        this.hasOwner = humanMob.hasOwner();
        if (this.hasOwner) {
            this.ownerUUID = humanMob.getOwnerUUID();
            if (humanMob.getOwner() != null) {
                this.ownerName = humanMob.getOwner().getName().getString();
            }
        }
        this.blockPos = humanMob.blockPosition();
        this.level = humanMob.level().dimension();
        this.levelName = this.level.registry() + "/" + this.level.location();
        this.entityId = humanMob.getId();
        this.entityAggressionLevel = humanMob.getAggressionLevel();

        this.entityType = humanMob.getType();

        this.entitySitting = humanMob.isOrderedToSit();

        this.entityData = humanMob.serializeNBT(humanMob.registryAccess());

        Level humanMobLevel = humanMob.level();

        if (humanMobLevel.isClientSide) {
            this.clientLevel = humanMob.level();
        } else {
            this.serverLevel = (ServerLevel) humanMob.level();
        }

        setArmorItems((NonNullList<ItemStack>) humanMob.getArmorSlots());
        setHandItems((NonNullList<ItemStack>) humanMob.getHandSlots());
    }

    public void load(CompoundTag compoundTag, HolderLookup.Provider registries) {
        this.humanMobUUID = compoundTag.getUUID(UUID_TAG);
        this.name = compoundTag.getString(NAME_TAG);

        this.hasOwner = compoundTag.hasUUID(OWNER_TAG);
        if (this.hasOwner) {
            this.ownerUUID = compoundTag.getUUID(OWNER_TAG);
            if (compoundTag.contains(OWNER_NAME_TAG)) {
                this.ownerName = compoundTag.getString(OWNER_NAME_TAG);
            }
        }

        this.blockPos = readPosition(compoundTag);
        if (compoundTag.contains(LEVEL_TAG)) {
            this.levelName = compoundTag.getString(LEVEL_TAG);
            if (this.levelName.contains("/")) {
                String[] levelNameParts = this.levelName.split("/");
                ResourceLocation registryName = ResourceLocation.parse(levelNameParts[0]);
                ResourceLocation locationName = ResourceLocation.parse(levelNameParts[1]);
                this.level = ResourceKey.create(ResourceKey.createRegistryKey(registryName), locationName);
            }
        }
        if (compoundTag.contains(ENTITY_ID_TAG)) {
            this.entityId = compoundTag.getInt(ENTITY_ID_TAG);
        }
        if (compoundTag.contains(ENTITY_TYPE_TAG)) {
            this.entityType = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(compoundTag.getString(ENTITY_TYPE_TAG)));
        }
        this.entityData = compoundTag.getCompound(ENTITY_DATA_TAG);

        this.entitySitting = compoundTag.getBoolean(ENTITY_SITTING_TAG);

        HumanHelper.loadArmorItems(compoundTag, this.armorItems, registries);

        HumanHelper.loadHandItems(compoundTag, this.handItems, registries);

        HumanHelper.loadInventoryItems(compoundTag, this.inventoryItems, registries);

        if (compoundTag.contains(ENTITY_AGGRESSION_LEVEL)) {
            this.entityAggressionLevel =
                    AggressionMode.get(compoundTag.getString(ENTITY_AGGRESSION_LEVEL));
        }
    }

    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider registries) {
        return save(compoundTag, true, registries);
    }

    public CompoundTag saveMetaData(CompoundTag compoundTag, HolderLookup.Provider registries) {
        return save(compoundTag, false, registries);
    }

    public CompoundTag save(CompoundTag compoundTag, boolean includeData, HolderLookup.Provider registries) {
        compoundTag.putUUID(UUID_TAG, this.humanMobUUID);
        compoundTag.putString(NAME_TAG, this.name);

        compoundTag.put(POSITION_TAG, NbtUtils.writeBlockPos(this.blockPos));
        if (!this.levelName.isEmpty()) {
            compoundTag.putString(LEVEL_TAG, this.levelName);
        }
        compoundTag.putInt(ENTITY_ID_TAG, this.entityId);
        ResourceLocation entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(this.entityType);
        if (entityTypeId != null) {
            compoundTag.putString(ENTITY_TYPE_TAG, entityTypeId.toString());
        }

        HumanEntity humanEntity = this.getHHFollowerEntity();

        if (humanEntity != null && humanEntity.isAlive()) {
            this.entityData = humanEntity.serializeNBT(registries);
        }

        if (includeData && this.entityData != null) {
            compoundTag.put(ENTITY_DATA_TAG, this.entityData);
        }

        if (humanEntity != null && humanEntity.isAlive()) {

            compoundTag.putBoolean(ENTITY_SITTING_TAG, humanEntity.isOrderedToSit());

            compoundTag.putString(ENTITY_AGGRESSION_LEVEL,
                    humanEntity.getAggressionLevel().name());

            if (humanEntity.getOwner() != null) {
                compoundTag.putUUID(OWNER_TAG, humanEntity.getOwner().getUUID());
                compoundTag.putString(OWNER_NAME_TAG,
                        humanEntity.getOwner().getName().getString());
            }

            setArmorItems((NonNullList<ItemStack>) humanEntity.getArmorSlots());

            setHandItems((NonNullList<ItemStack>) humanEntity.getHandSlots());
        } else {

            compoundTag.putBoolean(ENTITY_SITTING_TAG, this.entitySitting);

            compoundTag.putString(ENTITY_AGGRESSION_LEVEL, this.entityAggressionLevel.name());

            if (this.ownerUUID != null) {
                compoundTag.putUUID(OWNER_TAG, this.ownerUUID);
                compoundTag.putString(OWNER_NAME_TAG, this.ownerName);
            }
        }

        HumanHelper.saveArmorItems(compoundTag, this.armorItems, registries);

        HumanHelper.saveHandItems(compoundTag, this.handItems, registries);

        HumanHelper.saveInventoryItems(compoundTag, this.inventoryItems, registries);

        return compoundTag;
    }

    private static BlockPos readPosition(CompoundTag compoundTag) {
        // Worlds saved on 1.20.1 stored the position as a compound with X, Y and Z
        if (compoundTag.contains(POSITION_TAG, Tag.TAG_COMPOUND)) {
            CompoundTag position = compoundTag.getCompound(POSITION_TAG);
            return new BlockPos(position.getInt("X"), position.getInt("Y"), position.getInt("Z"));
        }
        return NbtUtils.readBlockPos(compoundTag, POSITION_TAG).orElse(BlockPos.ZERO);
    }

    private void setDirty() {
        HumanServerData serverData = HumanServerData.get();
        if (serverData != null) {
            serverData.setDirty();
        }
    }

    public boolean is(HumanData humanMobEntity) {
        return this.humanMobUUID == humanMobEntity.humanMobUUID;
    }

    @Override
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        }

        if (!(object instanceof HumanData)) {
            return false;
        }

        HumanData humanMobEntity = (HumanData) object;
        return humanMobEntity.getUUID().equals(this.humanMobUUID);
    }

    @Override
    public int hashCode() {
        return this.humanMobUUID.hashCode();
    }
}
