package com.hivemc.chunker.conversion.encoding.java.base.resolver.entity.handlers;

import com.hivemc.chunker.conversion.encoding.base.Version;
import com.hivemc.chunker.conversion.encoding.base.resolver.entity.EntityHandler;
import com.hivemc.chunker.conversion.encoding.java.base.resolver.JavaResolvers;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity.EquipmentSlot;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType;
import com.hivemc.chunker.nbt.TagType;
import com.hivemc.chunker.nbt.tags.Tag;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.collection.ListTag;
import com.hivemc.chunker.nbt.tags.primitive.FloatTag;
import com.hivemc.chunker.nbt.tags.primitive.DoubleTag;
import com.hivemc.chunker.nbt.tags.primitive.StringTag;
import com.hivemc.chunker.util.JsonTextUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Writes entities which don't have a dedicated handler to Java. Reading is not supported by this handler.
 */
public class JavaVanillaEntityHandler extends EntityHandler<JavaResolvers, CompoundTag, VanillaEntity> {
    private static final long ENTITY_UUID_PREFIX = 0x4368756E6B654000L;
    private static final int BABY_AGE = -24000;
    private static final List<String> CAT_TYPES = List.of("tabby", "black", "red", "siamese", "british_shorthair", "calico", "persian", "ragdoll", "white", "jellie", "all_black");
    private static final List<String> AXOLOTL_VARIANTS = List.of("lucy", "wild", "gold", "cyan", "blue");
    private static final List<String> HORSE_VARIANTS = List.of("white", "creamy", "chestnut", "brown", "black", "gray", "dark_brown");
    private static final List<String> LLAMA_VARIANTS = List.of("creamy", "white", "brown", "gray");
    private static final List<String> PARROT_VARIANTS = List.of("red_blue", "blue", "green", "yellow_blue", "gray");
    private static final List<String> RABBIT_VARIANTS = List.of("brown", "white", "black", "white_splotched", "gold", "salt");

    public JavaVanillaEntityHandler() {
        super(null, VanillaEntity.class, () -> {
            throw new IllegalArgumentException("Unable to construct VanillaEntity without a type!");
        });
    }

    /**
     * Get the UUID used for an entity which was identified by a number.
     *
     * @param uniqueId the unique ID from the input world.
     * @return a UUID which is always the same for the ID, so references between entities are kept.
     */
    public static UUID getEntityUUID(long uniqueId) {
        return new UUID(ENTITY_UUID_PREFIX, uniqueId);
    }

    /**
     * Get the UUID used for a player.
     *
     * @param resolvers the resolvers for the version being written.
     * @param ownerId   the unique ID from the input world.
     * @return the Java Edition UUID if it's known, otherwise a UUID which is always the same for the ID.
     */
    public static UUID getOwnerUUID(JavaResolvers resolvers, long ownerId) {
        return resolvers.converter().getPlayerUUID(ownerId).orElseGet(() -> getEntityUUID(ownerId));
    }

    /**
     * Get the type which should be used to write the entity identifier.
     *
     * @param resolvers the resolvers for the version being written.
     * @param type      the type of the entity.
     * @return the type to use, this differs for blue wither skulls and boats which were previously a single entity.
     */
    public static ChunkerVanillaEntityType getWrittenType(JavaResolvers resolvers, ChunkerVanillaEntityType type) {
        if (type == ChunkerVanillaEntityType.WITHER_SKULL_DANGEROUS) return ChunkerVanillaEntityType.WITHER_SKULL;
        if (isFlattenedBoats(resolvers)) return type;
        if (isChestBoat(type)) return ChunkerVanillaEntityType.OAK_CHEST_BOAT;
        if (isBoat(type)) return ChunkerVanillaEntityType.OAK_BOAT;
        return type;
    }

    private static boolean isFlattenedBoats(JavaResolvers resolvers) {
        return resolvers.dataVersion().getVersion().isGreaterThanOrEqual(1, 21, 2);
    }

    private static boolean isChestBoat(ChunkerVanillaEntityType type) {
        return type.name().endsWith("_CHEST_BOAT") || type == ChunkerVanillaEntityType.BAMBOO_CHEST_RAFT;
    }

    private static boolean isBoat(ChunkerVanillaEntityType type) {
        return type.name().endsWith("_BOAT") || type == ChunkerVanillaEntityType.BAMBOO_RAFT;
    }

    @Override
    public void read(@NotNull JavaResolvers resolvers, @NotNull CompoundTag input, @NotNull VanillaEntity value) {
        throw new IllegalArgumentException("Reading vanilla entities is not supported for Java.");
    }

    @Override
    public void write(@NotNull JavaResolvers resolvers, @NotNull CompoundTag output, @NotNull VanillaEntity value) {
        Version version = resolvers.dataVersion().getVersion();
        ChunkerVanillaEntityType type = (ChunkerVanillaEntityType) value.getEntityType();
        boolean mob = type.isVanillaSpawnEgg();

        // Generic properties
        if (value.getUniqueId() != null) {
            UUID uuid = getEntityUUID(value.getUniqueId());
            if (version.isGreaterThanOrEqual(1, 16, 0)) {
                output.put("UUID", toIntArray(uuid));
            } else {
                output.put("UUIDMost", uuid.getMostSignificantBits());
                output.put("UUIDLeast", uuid.getLeastSignificantBits());
            }
        }
        if (value.getCustomName() != null) {
            output.put("CustomName", JsonTextUtil.toNBT(value.getCustomName(), resolvers.dataVersion()));
            putBoolean(output, "CustomNameVisible", value.isCustomNameVisible());
        }
        putBoolean(output, "OnGround", value.isOnGround());
        output.put("Air", (short) (value.getAir() == null ? 300 : value.getAir()));
        if (!value.getTags().isEmpty()) {
            ListTag<StringTag, String> tags = new ListTag<>(TagType.STRING, value.getTags().size());
            value.getTags().forEach(tag -> tags.add(new StringTag(tag)));
            output.put("Tags", tags);
        }

        if (mob || type == ChunkerVanillaEntityType.ARMOR_STAND) {
            writeEquipment(resolvers, version, output, value);
        }
        if (mob) {
            writeMob(resolvers, version, output, value, type);
            writeVariant(version, output, value, type);
        }

        if (mob || isBoat(type) || isChestBoat(type)) {
            writeLeash(version, output, value);
        }

        // Specific types
        switch (type) {
            case ARMOR_STAND -> putBoolean(output, "ShowArms", true); // Bedrock armor stands always have arms
            case END_CRYSTAL -> putBoolean(output, "ShowBottom", value.isSpecial());
            case HOPPER_MINECART -> putBoolean(output, "Enabled", true);
            case ITEM -> {
                output.put("Health", (short) 5);
                output.put("Age", (short) (value.getAge() == null ? 0 : value.getAge()));
                output.put("PickupDelay", (short) 0);
                if (value.getItem() != null) {
                    resolvers.writeItem(value.getItem()).ifPresent(item -> output.put("Item", item));
                }
            }
            case FALLING_BLOCK -> {
                if (value.getBlock() != null) output.put("BlockState", resolvers.writeBlock(value.getBlock()));
                output.put("Time", getOrDefault(value.getAge(), 1));
                putBoolean(output, "DropItem", true);
            }
            case WITHER_SKULL, WITHER_SKULL_DANGEROUS -> {
                putBoolean(output, "dangerous", type == ChunkerVanillaEntityType.WITHER_SKULL_DANGEROUS);

                // Bedrock leaves skulls hanging in the air, Java would continue moving them until they explode
                ListTag<DoubleTag, Double> motion = new ListTag<>(TagType.DOUBLE, 3);
                for (int i = 0; i < 3; i++) motion.add(new DoubleTag(0D));
                output.put("Motion", motion);
                if (version.isGreaterThanOrEqual(1, 21, 0)) {
                    output.put("acceleration_power", 0D);
                } else {
                    output.put("power", motion.clone());
                }

                // The direction the skull faces is measured differently
                ListTag<FloatTag, Float> rotation = new ListTag<>(TagType.FLOAT, 2);
                rotation.add(new FloatTag(180F - value.getYaw()));
                rotation.add(new FloatTag(-value.getPitch()));
                output.put("Rotation", rotation);
            }
            case EXPERIENCE_ORB -> {
                output.put("Health", (short) 5);
                output.put("Age", (short) (value.getAge() == null ? 0 : value.getAge()));
                output.put("Value", (short) getOrDefault(value.getExperience(), 1));
                output.put("Count", 1);
            }
            case VILLAGER, ZOMBIE_VILLAGER -> writeVillager(resolvers, version, output, value);
            // Allow the usual time before the trader leaves, as the default is to never leave
            case WANDERING_TRADER -> {
                output.put("DespawnDelay", 48000);
                writeTrades(resolvers, version, output, value);
            }
            default -> {
                if (!isFlattenedBoats(resolvers) && isBoat(type)) {
                    output.put("Type", type.name().toLowerCase(Locale.ROOT)
                            .replace("_chest_boat", "").replace("_chest_raft", "")
                            .replace("_boat", "").replace("_raft", ""));
                }
            }
        }

        writeInventory(resolvers, version, output, value, type);
    }

    private static void writeMob(JavaResolvers resolvers, Version version, CompoundTag output, VanillaEntity value, ChunkerVanillaEntityType type) {
        if (value.getHealth() != null) output.put("Health", (float) value.getHealth());
        putBoolean(output, "PersistenceRequired", value.isPersistent());

        // Animals use a negative age where as monsters use a flag
        if (value.isBaby()) {
            switch (type) {
                case ZOMBIE, HUSK, DROWNED, ZOMBIE_VILLAGER, ZOMBIFIED_PIGLIN, PIGLIN, ZOGLIN ->
                        putBoolean(output, "IsBaby", true);
                default ->
                        output.put("Age", value.getAge() != null && value.getAge() < 0 ? value.getAge() : BABY_AGE);
            }
        }

        // Ownership
        if (value.isTamed()) {
            putBoolean(output, "Tame", true);
            putBoolean(output, "Sitting", value.isSitting());
            if (value.getOwnerId() != null) {
                UUID owner = getOwnerUUID(resolvers, value.getOwnerId());
                if (version.isGreaterThanOrEqual(1, 16, 0)) {
                    output.put("Owner", toIntArray(owner));
                } else {
                    output.put("OwnerUUID", owner.toString());
                }
            }
        }
        // Attributes are only written for mobs where they differ between individuals
        switch (type) {
            case HORSE, DONKEY, MULE, SKELETON_HORSE, ZOMBIE_HORSE, LLAMA, TRADER_LLAMA -> {
                ListTag<CompoundTag, Map<String, Tag<?>>> attributes = new ListTag<>(TagType.COMPOUND, 3);
                addAttribute(version, attributes, "max_health", "generic.maxHealth", value.getMaxHealth());
                addAttribute(version, attributes, "movement_speed", "generic.movementSpeed", value.getMovementSpeed());
                addAttribute(version, attributes, "jump_strength", "horse.jumpStrength", value.getJumpStrength());
                output.put(version.isGreaterThanOrEqual(1, 21, 0) ? "attributes" : "Attributes", attributes);
            }
            case WOLF -> {
                ListTag<CompoundTag, Map<String, Tag<?>>> attributes = new ListTag<>(TagType.COMPOUND, 1);
                addAttribute(version, attributes, "max_health", "generic.maxHealth", value.getMaxHealth());
                output.put(version.isGreaterThanOrEqual(1, 21, 0) ? "attributes" : "Attributes", attributes);
            }
            default -> {
            }
        }
    }

    private static void writeLeash(Version version, CompoundTag output, VanillaEntity value) {
        if (value.getLeashPosition() != null) {
            VanillaEntity.BlockPosition position = value.getLeashPosition();
            if (version.isGreaterThanOrEqual(1, 20, 5)) {
                output.put("leash", new int[]{position.x(), position.y(), position.z()});
            } else {
                CompoundTag leash = new CompoundTag(3);
                leash.put("X", position.x());
                leash.put("Y", position.y());
                leash.put("Z", position.z());
                output.put("Leash", leash);
            }
        } else if (value.getLeashHolderId() != null && version.isGreaterThanOrEqual(1, 16, 0)) {
            CompoundTag leash = new CompoundTag(1);
            leash.put("UUID", toIntArray(getEntityUUID(value.getLeashHolderId())));
            output.put(version.isGreaterThanOrEqual(1, 20, 5) ? "leash" : "Leash", leash);
        }
    }

    private static void addAttribute(Version version, ListTag<CompoundTag, Map<String, Tag<?>>> attributes, String name, String legacyName, @Nullable Float value) {
        if (value == null) return;
        String id;
        if (version.isGreaterThanOrEqual(1, 21, 2)) {
            id = "minecraft:" + name;
        } else if (version.isGreaterThanOrEqual(1, 16, 0)) {
            boolean horseJump = name.equals("jump_strength") && version.isLessThan(1, 20, 5);
            id = "minecraft:" + (horseJump ? "horse." : "generic.") + name;
        } else {
            id = legacyName;
        }

        boolean modern = version.isGreaterThanOrEqual(1, 21, 0);
        CompoundTag attribute = new CompoundTag(2);
        attribute.put(modern ? "id" : "Name", id);
        attribute.put(modern ? "base" : "Base", (double) value);
        attributes.add(attribute);
    }

    private static void writeVariant(Version version, CompoundTag output, VanillaEntity value, ChunkerVanillaEntityType type) {
        String variant = value.getVariant();
        int color = getOrDefault(value.getColor(), 0);
        switch (type) {
            case CAT -> {
                if (version.isGreaterThanOrEqual(1, 19, 0)) {
                    putVariant(output, variant);
                } else {
                    output.put("CatType", indexOf(CAT_TYPES, variant));
                }
                if (value.isTamed()) output.put("CollarColor", (byte) color);
            }
            case WOLF -> {
                if (version.isGreaterThanOrEqual(1, 20, 5)) putVariant(output, variant);
                if (value.isTamed()) output.put("CollarColor", (byte) color);
            }
            case FROG -> putVariant(output, variant);
            case COW, PIG, CHICKEN -> {
                if (version.isGreaterThanOrEqual(1, 21, 5)) putVariant(output, variant);
            }
            case AXOLOTL -> output.put("Variant", indexOf(AXOLOTL_VARIANTS, variant));
            case FOX -> {
                if (variant != null) output.put("Type", variant);
                putBoolean(output, "Sitting", value.isSitting());
            }
            case HORSE ->
                    output.put("Variant", indexOf(HORSE_VARIANTS, variant) | getOrDefault(value.getMarkings(), 0) << 8);
            case LLAMA, TRADER_LLAMA -> {
                output.put("Variant", indexOf(LLAMA_VARIANTS, variant));
                output.put("Strength", getOrDefault(value.getStrength(), 1));
            }
            case MOOSHROOM -> {
                if (variant != null) output.put("Type", variant);
            }
            case PANDA -> {
                // Only the visible gene is known, using it for both ensures the panda looks the same
                if (variant != null) {
                    output.put("MainGene", variant);
                    output.put("HiddenGene", variant);
                }
            }
            case PARROT -> output.put("Variant", indexOf(PARROT_VARIANTS, variant));
            case RABBIT -> output.put("RabbitType", indexOf(RABBIT_VARIANTS, variant));
            case SALMON -> {
                if (variant != null && version.isGreaterThanOrEqual(1, 21, 2)) output.put("type", variant);
            }
            case TROPICAL_FISH -> output.put("Variant", ("large".equals(variant) ? 1 : 0)
                    | getOrDefault(value.getMarkings(), 0) << 8
                    | color << 16
                    | getOrDefault(value.getSecondaryColor(), 0) << 24);
            case SHEEP -> {
                output.put("Color", (byte) color);
                putBoolean(output, "Sheared", value.isSheared());
            }
            case SHULKER -> output.put("Color", (byte) color);
            case SLIME, MAGMA_CUBE -> output.put("Size", Math.max(0, getOrDefault(value.getSize(), 1) - 1));
            case SNOW_GOLEM -> putBoolean(output, "Pumpkin", !value.isSheared());
            case BOGGED -> putBoolean(output, "sheared", value.isSheared());
            case CREEPER -> putBoolean(output, "powered", value.isSpecial());
            case IRON_GOLEM -> putBoolean(output, "PlayerCreated", value.isSpecial());
            case GOAT -> {
                putBoolean(output, "IsScreamingGoat", value.isSpecial());
                putBoolean(output, "HasLeftHorn", true);
                putBoolean(output, "HasRightHorn", true);
            }
            case BEE -> putBoolean(output, "HasNectar", value.isSpecial());
            case DOLPHIN -> output.put("Moistness", 2400); // Without this older versions treat it as dried out
            case TURTLE -> {
                // Without this older versions send turtles to 0, 0
                int x = (int) Math.floor(value.getPositionX());
                int y = (int) Math.floor(value.getPositionY());
                int z = (int) Math.floor(value.getPositionZ());
                if (version.isGreaterThanOrEqual(1, 21, 5)) {
                    output.put("home_pos", new int[]{x, y, z});
                } else {
                    output.put("HomePosX", x);
                    output.put("HomePosY", y);
                    output.put("HomePosZ", z);
                }
            }
            default -> {
            }
        }
    }

    private static void writeEquipment(JavaResolvers resolvers, Version version, CompoundTag output, VanillaEntity value) {
        if (version.isGreaterThanOrEqual(1, 21, 5)) {
            CompoundTag equipment = new CompoundTag();
            CompoundTag dropChances = new CompoundTag();
            value.getEquipment().forEach((slot, item) -> resolvers.writeItem(item).ifPresent(tag -> {
                equipment.put(slot.getName(), tag);

                // Saddles and animal armor were put on by a player so should always be dropped
                if (slot == EquipmentSlot.SADDLE || slot == EquipmentSlot.BODY) {
                    dropChances.put(slot.getName(), 2.0F);
                }
            }));
            if (equipment.size() > 0) output.put("equipment", equipment);
            if (dropChances.size() > 0) output.put("drop_chances", dropChances);
            return;
        }

        // Older versions use a list for each group of slots
        output.put("HandItems", writeSlots(resolvers, value, EquipmentSlot.MAIN_HAND, EquipmentSlot.OFF_HAND));
        output.put("ArmorItems", writeSlots(resolvers, value, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD));
        ChunkerItemStack saddle = value.getEquipment().get(EquipmentSlot.SADDLE);
        if (saddle != null) {
            putBoolean(output, "Saddle", true); // Pigs and striders
            resolvers.writeItem(saddle).ifPresent(tag -> output.put("SaddleItem", tag));
        }
        ChunkerItemStack body = value.getEquipment().get(EquipmentSlot.BODY);
        if (body != null) {
            boolean llama = value.getEntityType() == ChunkerVanillaEntityType.LLAMA || value.getEntityType() == ChunkerVanillaEntityType.TRADER_LLAMA;
            String name = version.isGreaterThanOrEqual(1, 20, 5) ? "body_armor_item" : llama ? "DecorItem" : "ArmorItem";
            resolvers.writeItem(body).ifPresent(tag -> output.put(name, tag));
        }
    }

    private static ListTag<CompoundTag, Map<String, Tag<?>>> writeSlots(JavaResolvers resolvers, VanillaEntity value, EquipmentSlot... slots) {
        ListTag<CompoundTag, Map<String, Tag<?>>> items = new ListTag<>(TagType.COMPOUND, slots.length);
        for (EquipmentSlot slot : slots) {
            items.add(Optional.ofNullable(value.getEquipment().get(slot)).flatMap(resolvers::writeItem).orElseGet(CompoundTag::new));
        }
        return items;
    }

    private static void writeInventory(JavaResolvers resolvers, Version version, CompoundTag output, VanillaEntity value, ChunkerVanillaEntityType type) {
        int slotOffset = 0;
        String name = "Items";
        switch (type) {
            case DONKEY, MULE, LLAMA, TRADER_LLAMA -> {
                putBoolean(output, "ChestedHorse", value.isChested());
                if (!value.isChested()) return;
                slotOffset = version.isGreaterThanOrEqual(1, 20, 5) ? 0 : 2;
            }
            // These use a list without any slots
            case VILLAGER, PIGLIN, PILLAGER, ALLAY -> name = "Inventory";
            case CHEST_MINECART, HOPPER_MINECART -> {
            }
            default -> {
                if (!isChestBoat(type)) return;
            }
        }

        // The items aren't generated until it's opened if there is a loot table
        if (value.getLootTable() != null) {
            output.put("LootTable", value.getLootTable());
            return;
        }

        boolean slots = name.equals("Items");
        ListTag<CompoundTag, Map<String, Tag<?>>> items = new ListTag<>(TagType.COMPOUND, value.getInventory().size());
        for (Map.Entry<Integer, ChunkerItemStack> entry : value.getInventory().entrySet()) {
            Optional<CompoundTag> item = resolvers.writeItem(entry.getValue());
            if (item.isEmpty()) continue;
            if (slots) item.get().put("Slot", (byte) (entry.getKey() + slotOffset));
            items.add(item.get());
        }
        output.put(name, items);
    }

    private static void writeVillager(JavaResolvers resolvers, Version version, CompoundTag output, VanillaEntity value) {
        CompoundTag villagerData = new CompoundTag(3);
        villagerData.put("profession", "minecraft:" + (value.getProfession() == null ? "none" : value.getProfession()));
        villagerData.put("type", "minecraft:" + (value.getVillagerType() == null ? "plains" : value.getVillagerType()));
        villagerData.put("level", value.getVillagerLevel());
        output.put("VillagerData", villagerData);
        putBoolean(output, "VillagerDataFinalized", true); // Prevents the type being replaced using the biome
        output.put("Xp", getOrDefault(value.getExperience(), 0));
        writeTrades(resolvers, version, output, value);
    }

    private static void writeTrades(JavaResolvers resolvers, Version version, CompoundTag output, VanillaEntity value) {
        if (value.getTrades().isEmpty()) return; // These are generated by the game when they're missing
        ListTag<CompoundTag, Map<String, Tag<?>>> recipes = new ListTag<>(TagType.COMPOUND, value.getTrades().size());
        for (VanillaEntity.Trade trade : value.getTrades()) {
            Optional<CompoundTag> buyA = writeCost(resolvers, version, trade.buyA());
            Optional<CompoundTag> buyB = trade.buyB() == null ? Optional.empty() : writeCost(resolvers, version, trade.buyB());
            Optional<CompoundTag> sell = resolvers.writeItem(trade.sell());

            // Never write a trade which is missing part of the price, as this would make it cheaper
            if (buyA.isEmpty() || sell.isEmpty() || (trade.buyB() != null && buyB.isEmpty())) continue;

            CompoundTag recipe = new CompoundTag(10);
            recipe.put("buy", buyA.get());
            buyB.ifPresent(tag -> recipe.put("buyB", tag));
            recipe.put("sell", sell.get());
            recipe.put("uses", trade.uses());
            recipe.put("maxUses", trade.maxUses());
            putBoolean(recipe, "rewardExp", trade.rewardPlayer());
            recipe.put("specialPrice", 0);
            recipe.put("demand", trade.demand());
            recipe.put("priceMultiplier", trade.priceMultiplier());
            recipe.put("xp", trade.experience());
            recipes.add(recipe);
        }

        CompoundTag offers = new CompoundTag(1);
        offers.put("Recipes", recipes);
        output.put("Offers", offers);
    }

    private static Optional<CompoundTag> writeCost(JavaResolvers resolvers, Version version, ChunkerItemStack item) {
        Optional<CompoundTag> tag = resolvers.writeItem(item);

        // Components on a cost are required to match exactly, so undamaged items would otherwise be needed
        if (version.isGreaterThanOrEqual(1, 20, 5)) tag.ifPresent(compoundTag -> compoundTag.remove("components"));
        return tag;
    }

    private static void putVariant(CompoundTag output, @Nullable String variant) {
        if (variant != null) output.put("variant", "minecraft:" + variant);
    }

    private static void putBoolean(CompoundTag output, String name, boolean value) {
        output.put(name, value ? (byte) 1 : (byte) 0);
    }

    private static int indexOf(List<String> values, @Nullable String value) {
        return value == null ? 0 : Math.max(0, values.indexOf(value));
    }

    private static int getOrDefault(@Nullable Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private static int[] toIntArray(UUID uuid) {
        long most = uuid.getMostSignificantBits();
        long least = uuid.getLeastSignificantBits();
        return new int[]{(int) (most >> 32), (int) most, (int) (least >> 32), (int) least};
    }
}
