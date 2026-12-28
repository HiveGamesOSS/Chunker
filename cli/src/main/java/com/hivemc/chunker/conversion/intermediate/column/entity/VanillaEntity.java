package com.hivemc.chunker.conversion.intermediate.column.entity;

import com.google.gson.JsonElement;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerEntityType;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents any vanilla entity which doesn't need its own class (mobs, vehicles, armor stands, dropped items, etc).
 * Properties which weren't present in the input or don't apply to the type are null / false / empty.
 */
public class VanillaEntity extends Entity {
    private final ChunkerVanillaEntityType type;
    private final Map<EquipmentSlot, ChunkerItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
    private final Map<Integer, ChunkerItemStack> inventory = new TreeMap<>();
    private final List<Trade> trades = new ArrayList<>();
    private final List<String> tags = new ArrayList<>();
    private Long uniqueId;
    private Long ownerId;
    private Long leashHolderId;
    @Nullable
    private BlockPosition leashPosition;
    @Nullable
    private ChunkerBlockIdentifier block;
    private JsonElement customName;
    private boolean customNameVisible;
    private boolean persistent;
    private boolean onGround;
    private boolean baby;
    private boolean tamed;
    private boolean sitting;
    private boolean sheared;
    private boolean chested;
    private boolean special;
    private Integer age;
    private Integer air;
    private Integer size;
    private Integer strength;
    private Integer color;
    private Integer secondaryColor;
    private Integer markings;
    private Integer experience;
    private Float health;
    private Float maxHealth;
    private Float movementSpeed;
    private Float jumpStrength;
    private String variant;
    private String profession;
    private String villagerType;
    private int villagerLevel = 1;
    private String lootTable;
    private ChunkerItemStack item;

    /**
     * Create a new vanilla entity.
     *
     * @param type the type of the entity.
     */
    public VanillaEntity(ChunkerVanillaEntityType type) {
        this.type = type;
    }

    @Override
    public ChunkerEntityType getEntityType() {
        return type;
    }

    /**
     * Get the items worn / held by the entity.
     *
     * @return a mutable map of slot to item.
     */
    public Map<EquipmentSlot, ChunkerItemStack> getEquipment() {
        return equipment;
    }

    /**
     * Get the items stored by the entity, excluding equipment.
     *
     * @return a mutable map of zero-indexed slot to item.
     */
    public Map<Integer, ChunkerItemStack> getInventory() {
        return inventory;
    }

    /**
     * Get the trades which the entity has unlocked.
     *
     * @return a mutable list of trades.
     */
    public List<Trade> getTrades() {
        return trades;
    }

    /**
     * Get the command tags on the entity.
     *
     * @return a mutable list of tags.
     */
    public List<String> getTags() {
        return tags;
    }

    /**
     * Get the unique ID of the entity in the input world.
     *
     * @return the unique ID of the entity in the input world, null if it is not present.
     */
    public @Nullable Long getUniqueId() {
        return uniqueId;
    }

    /**
     * Set the unique ID of the entity in the input world.
     *
     * @param uniqueId the unique ID of the entity in the input world.
     */
    public void setUniqueId(@Nullable Long uniqueId) {
        this.uniqueId = uniqueId;
    }

    /**
     * Get the unique ID of the entity (usually a player) which owns this entity.
     *
     * @return the unique ID of the entity (usually a player) which owns this entity, null if it is not present.
     */
    public @Nullable Long getOwnerId() {
        return ownerId;
    }

    /**
     * Set the unique ID of the entity (usually a player) which owns this entity.
     *
     * @param ownerId the unique ID of the entity (usually a player) which owns this entity.
     */
    public void setOwnerId(@Nullable Long ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * Get the unique ID of the entity holding the leash of this entity.
     *
     * @return the unique ID of the entity holding the leash of this entity, null if it is not present.
     */
    public @Nullable Long getLeashHolderId() {
        return leashHolderId;
    }

    /**
     * Set the unique ID of the entity holding the leash of this entity.
     *
     * @param leashHolderId the unique ID of the entity holding the leash of this entity.
     */
    public void setLeashHolderId(@Nullable Long leashHolderId) {
        this.leashHolderId = leashHolderId;
    }

    /**
     * Get the custom name as a text component.
     *
     * @return the custom name as a text component, null if it is not present.
     */
    public @Nullable JsonElement getCustomName() {
        return customName;
    }

    /**
     * Set the custom name as a text component.
     *
     * @param customName the custom name as a text component.
     */
    public void setCustomName(@Nullable JsonElement customName) {
        this.customName = customName;
    }

    /**
     * Get whether the custom name is always shown.
     *
     * @return whether the custom name is always shown.
     */
    public boolean isCustomNameVisible() {
        return customNameVisible;
    }

    /**
     * Set whether the custom name is always shown.
     *
     * @param customNameVisible whether the custom name is always shown.
     */
    public void setCustomNameVisible(boolean customNameVisible) {
        this.customNameVisible = customNameVisible;
    }

    /**
     * Get whether the entity should never naturally despawn.
     *
     * @return whether the entity should never naturally despawn.
     */
    public boolean isPersistent() {
        return persistent;
    }

    /**
     * Set whether the entity should never naturally despawn.
     *
     * @param persistent whether the entity should never naturally despawn.
     */
    public void setPersistent(boolean persistent) {
        this.persistent = persistent;
    }

    /**
     * Get whether the entity is on the ground.
     *
     * @return whether the entity is on the ground.
     */
    public boolean isOnGround() {
        return onGround;
    }

    /**
     * Set whether the entity is on the ground.
     *
     * @param onGround whether the entity is on the ground.
     */
    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    /**
     * Get whether the entity is a baby.
     *
     * @return whether the entity is a baby.
     */
    public boolean isBaby() {
        return baby;
    }

    /**
     * Set whether the entity is a baby.
     *
     * @param baby whether the entity is a baby.
     */
    public void setBaby(boolean baby) {
        this.baby = baby;
    }

    /**
     * Get whether the entity is tamed.
     *
     * @return whether the entity is tamed.
     */
    public boolean isTamed() {
        return tamed;
    }

    /**
     * Set whether the entity is tamed.
     *
     * @param tamed whether the entity is tamed.
     */
    public void setTamed(boolean tamed) {
        this.tamed = tamed;
    }

    /**
     * Get whether the entity has been told to sit.
     *
     * @return whether the entity has been told to sit.
     */
    public boolean isSitting() {
        return sitting;
    }

    /**
     * Set whether the entity has been told to sit.
     *
     * @param sitting whether the entity has been told to sit.
     */
    public void setSitting(boolean sitting) {
        this.sitting = sitting;
    }

    /**
     * Get whether the entity is sheared.
     *
     * @return whether the entity is sheared.
     */
    public boolean isSheared() {
        return sheared;
    }

    /**
     * Set whether the entity is sheared.
     *
     * @param sheared whether the entity is sheared.
     */
    public void setSheared(boolean sheared) {
        this.sheared = sheared;
    }

    /**
     * Get whether the entity is carrying a chest.
     *
     * @return whether the entity is carrying a chest.
     */
    public boolean isChested() {
        return chested;
    }

    /**
     * Set whether the entity is carrying a chest.
     *
     * @param chested whether the entity is carrying a chest.
     */
    public void setChested(boolean chested) {
        this.chested = chested;
    }

    /**
     * Get whether the single type specific flag is set (e.g. charged creeper, player built golem, screaming goat, bee with nectar).
     *
     * @return whether the single type specific flag is set (e.g. charged creeper, player built golem, screaming goat, bee with nectar).
     */
    public boolean isSpecial() {
        return special;
    }

    /**
     * Set whether the single type specific flag is set (e.g. charged creeper, player built golem, screaming goat, bee with nectar).
     *
     * @param special whether the single type specific flag is set (e.g. charged creeper, player built golem, screaming goat, bee with nectar).
     */
    public void setSpecial(boolean special) {
        this.special = special;
    }

    /**
     * Get the age in ticks (negative for babies).
     *
     * @return the age in ticks (negative for babies), null if it is not present.
     */
    public @Nullable Integer getAge() {
        return age;
    }

    /**
     * Set the age in ticks (negative for babies).
     *
     * @param age the age in ticks (negative for babies).
     */
    public void setAge(@Nullable Integer age) {
        this.age = age;
    }

    /**
     * Get the remaining air in ticks.
     *
     * @return the remaining air in ticks, null if it is not present.
     */
    public @Nullable Integer getAir() {
        return air;
    }

    /**
     * Set the remaining air in ticks.
     *
     * @param air the remaining air in ticks.
     */
    public void setAir(@Nullable Integer air) {
        this.air = air;
    }

    /**
     * Get the size of the entity (slimes, where 1 is the smallest).
     *
     * @return the size of the entity (slimes, where 1 is the smallest), null if it is not present.
     */
    public @Nullable Integer getSize() {
        return size;
    }

    /**
     * Set the size of the entity (slimes, where 1 is the smallest).
     *
     * @param size the size of the entity (slimes, where 1 is the smallest).
     */
    public void setSize(@Nullable Integer size) {
        this.size = size;
    }

    /**
     * Get the strength of the entity (llamas).
     *
     * @return the strength of the entity (llamas), null if it is not present.
     */
    public @Nullable Integer getStrength() {
        return strength;
    }

    /**
     * Set the strength of the entity (llamas).
     *
     * @param strength the strength of the entity (llamas).
     */
    public void setStrength(@Nullable Integer strength) {
        this.strength = strength;
    }

    /**
     * Get the primary dye color ID (wool, collar, shulker or fish body).
     *
     * @return the primary dye color ID (wool, collar, shulker or fish body), null if it is not present.
     */
    public @Nullable Integer getColor() {
        return color;
    }

    /**
     * Set the primary dye color ID (wool, collar, shulker or fish body).
     *
     * @param color the primary dye color ID (wool, collar, shulker or fish body).
     */
    public void setColor(@Nullable Integer color) {
        this.color = color;
    }

    /**
     * Get the secondary dye color ID (fish pattern).
     *
     * @return the secondary dye color ID (fish pattern), null if it is not present.
     */
    public @Nullable Integer getSecondaryColor() {
        return secondaryColor;
    }

    /**
     * Set the secondary dye color ID (fish pattern).
     *
     * @param secondaryColor the secondary dye color ID (fish pattern).
     */
    public void setSecondaryColor(@Nullable Integer secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    /**
     * Get the numeric marking / pattern.
     *
     * @return the numeric marking / pattern, null if it is not present.
     */
    public @Nullable Integer getMarkings() {
        return markings;
    }

    /**
     * Set the numeric marking / pattern.
     *
     * @param markings the numeric marking / pattern.
     */
    public void setMarkings(@Nullable Integer markings) {
        this.markings = markings;
    }

    /**
     * Get the experience held by the entity.
     *
     * @return the experience held by the entity, null if it is not present.
     */
    public @Nullable Integer getExperience() {
        return experience;
    }

    /**
     * Set the experience held by the entity.
     *
     * @param experience the experience held by the entity.
     */
    public void setExperience(@Nullable Integer experience) {
        this.experience = experience;
    }

    /**
     * Get the current health.
     *
     * @return the current health, null if it is not present.
     */
    public @Nullable Float getHealth() {
        return health;
    }

    /**
     * Set the current health.
     *
     * @param health the current health.
     */
    public void setHealth(@Nullable Float health) {
        this.health = health;
    }

    /**
     * Get the maximum health.
     *
     * @return the maximum health, null if it is not present.
     */
    public @Nullable Float getMaxHealth() {
        return maxHealth;
    }

    /**
     * Set the maximum health.
     *
     * @param maxHealth the maximum health.
     */
    public void setMaxHealth(@Nullable Float maxHealth) {
        this.maxHealth = maxHealth;
    }

    /**
     * Get the base movement speed.
     *
     * @return the base movement speed, null if it is not present.
     */
    public @Nullable Float getMovementSpeed() {
        return movementSpeed;
    }

    /**
     * Set the base movement speed.
     *
     * @param movementSpeed the base movement speed.
     */
    public void setMovementSpeed(@Nullable Float movementSpeed) {
        this.movementSpeed = movementSpeed;
    }

    /**
     * Get the base jump strength.
     *
     * @return the base jump strength, null if it is not present.
     */
    public @Nullable Float getJumpStrength() {
        return jumpStrength;
    }

    /**
     * Set the base jump strength.
     *
     * @param jumpStrength the base jump strength.
     */
    public void setJumpStrength(@Nullable Float jumpStrength) {
        this.jumpStrength = jumpStrength;
    }

    /**
     * Get the name of the variant using Java Edition naming without a namespace.
     *
     * @return the name of the variant using Java Edition naming without a namespace, null if it is not present.
     */
    public @Nullable String getVariant() {
        return variant;
    }

    /**
     * Set the name of the variant using Java Edition naming without a namespace.
     *
     * @param variant the name of the variant using Java Edition naming without a namespace.
     */
    public void setVariant(@Nullable String variant) {
        this.variant = variant;
    }

    /**
     * Get the villager profession without a namespace.
     *
     * @return the villager profession without a namespace, null if it is not present.
     */
    public @Nullable String getProfession() {
        return profession;
    }

    /**
     * Set the villager profession without a namespace.
     *
     * @param profession the villager profession without a namespace.
     */
    public void setProfession(@Nullable String profession) {
        this.profession = profession;
    }

    /**
     * Get the villager biome type without a namespace.
     *
     * @return the villager biome type without a namespace, null if it is not present.
     */
    public @Nullable String getVillagerType() {
        return villagerType;
    }

    /**
     * Set the villager biome type without a namespace.
     *
     * @param villagerType the villager biome type without a namespace.
     */
    public void setVillagerType(@Nullable String villagerType) {
        this.villagerType = villagerType;
    }

    /**
     * Get the villager level (1-5).
     *
     * @return the villager level (1-5).
     */
    public int getVillagerLevel() {
        return villagerLevel;
    }

    /**
     * Set the villager level (1-5).
     *
     * @param villagerLevel the villager level (1-5).
     */
    public void setVillagerLevel(int villagerLevel) {
        this.villagerLevel = villagerLevel;
    }

    /**
     * Get the loot table used to fill the inventory.
     *
     * @return the loot table used to fill the inventory, null if it is not present.
     */
    public @Nullable String getLootTable() {
        return lootTable;
    }

    /**
     * Set the loot table used to fill the inventory.
     *
     * @param lootTable the loot table used to fill the inventory.
     */
    public void setLootTable(@Nullable String lootTable) {
        this.lootTable = lootTable;
    }

    /**
     * Get the item represented by a dropped item.
     *
     * @return the item represented by a dropped item, null if it is not present.
     */
    public @Nullable ChunkerItemStack getItem() {
        return item;
    }

    /**
     * Set the item represented by a dropped item.
     *
     * @param item the item represented by a dropped item.
     */
    public void setItem(@Nullable ChunkerItemStack item) {
        this.item = item;
    }

    /**
     * Get the position of the fence this entity is leashed to.
     *
     * @return the position or null if it isn't leashed to a fence.
     */
    @Nullable
    public BlockPosition getLeashPosition() {
        return leashPosition;
    }

    /**
     * Set the position of the fence this entity is leashed to.
     *
     * @param leashPosition the position or null if it isn't leashed to a fence.
     */
    public void setLeashPosition(@Nullable BlockPosition leashPosition) {
        this.leashPosition = leashPosition;
    }

    /**
     * Get the block this entity represents, used for falling blocks.
     *
     * @return the block or null if the entity isn't a block.
     */
    @Nullable
    public ChunkerBlockIdentifier getBlock() {
        return block;
    }

    /**
     * Set the block this entity represents, used for falling blocks.
     *
     * @param block the block or null if the entity isn't a block.
     */
    public void setBlock(@Nullable ChunkerBlockIdentifier block) {
        this.block = block;
    }

    /**
     * The position of a block.
     *
     * @param x the global x co-ordinate.
     * @param y the global y co-ordinate.
     * @param z the global z co-ordinate.
     */
    public record BlockPosition(int x, int y, int z) {
    }

    @Override
    public String toString() {
        return "VanillaEntity{" +
                "type=" + type +
                ", entity=" + super.toString() +
                '}';
    }

    /**
     * The slots which an entity can have equipment in.
     */
    public enum EquipmentSlot {
        HEAD("head"),
        CHEST("chest"),
        LEGS("legs"),
        FEET("feet"),
        BODY("body"),
        SADDLE("saddle"),
        MAIN_HAND("mainhand"),
        OFF_HAND("offhand");

        private final String name;

        EquipmentSlot(String name) {
            this.name = name;
        }

        /**
         * Get the name of the slot.
         *
         * @return the name used by Java Edition.
         */
        public String getName() {
            return name;
        }
    }

    /**
     * A trade offered by a villager.
     *
     * @param buyA            the first input.
     * @param buyB            the second input, null if there isn't one.
     * @param sell            the output.
     * @param uses            the number of times it has been used.
     * @param maxUses         the number of times it can be used before a restock.
     * @param demand          the demand used for price adjustment.
     * @param priceMultiplier the price multiplier for demand.
     * @param experience      the experience given to the villager.
     * @param rewardPlayer    whether the player is given experience.
     */
    public record Trade(ChunkerItemStack buyA, @Nullable ChunkerItemStack buyB, ChunkerItemStack sell, int uses,
                        int maxUses, int demand, float priceMultiplier, int experience, boolean rewardPlayer) {
    }
}
