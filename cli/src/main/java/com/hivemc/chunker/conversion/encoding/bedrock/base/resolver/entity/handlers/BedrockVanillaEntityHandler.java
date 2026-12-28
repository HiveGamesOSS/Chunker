package com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers;

import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.BedrockBlockCompoundTag;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.legacy.BedrockNumericItemResolver;
import com.hivemc.chunker.conversion.encoding.base.resolver.entity.EntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.blockentity.handlers.BedrockRandomizableContainerBlockEntityHandler;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerDyeColor;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity.EquipmentSlot;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerEntityType;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType;
import com.hivemc.chunker.nbt.tags.Tag;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.collection.ListTag;
import com.hivemc.chunker.nbt.tags.primitive.StringTag;
import com.hivemc.chunker.util.JsonTextUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType.*;

/**
 * Reads Bedrock entities which don't have a dedicated handler. Writing is not supported by this handler.
 */
public class BedrockVanillaEntityHandler extends EntityHandler<BedrockResolvers, CompoundTag, VanillaEntity> {
    // Entities which aren't mobs but can be converted (mobs are detected by having a spawn egg)
    private static final Set<ChunkerVanillaEntityType> SUPPORTED_NON_MOBS = EnumSet.of(
            ARMOR_STAND, ITEM, EXPERIENCE_ORB, END_CRYSTAL, OAK_BOAT, OAK_CHEST_BOAT,
            MINECART, CHEST_MINECART, HOPPER_MINECART, TNT_MINECART, FALLING_BLOCK,
            WITHER_SKULL, WITHER_SKULL_DANGEROUS,
            LEASH_KNOT // Only used to find the position of leashes
    );
    // Bedrock uses a single entity for each boat with the wood being the variant
    private static final List<ChunkerVanillaEntityType> BOATS = List.of(
            OAK_BOAT, SPRUCE_BOAT, BIRCH_BOAT, JUNGLE_BOAT, ACACIA_BOAT, DARK_OAK_BOAT, MANGROVE_BOAT, BAMBOO_RAFT,
            CHERRY_BOAT, PALE_OAK_BOAT, POPLAR_BOAT
    );
    private static final List<ChunkerVanillaEntityType> CHEST_BOATS = List.of(
            OAK_CHEST_BOAT, SPRUCE_CHEST_BOAT, BIRCH_CHEST_BOAT, JUNGLE_CHEST_BOAT, ACACIA_CHEST_BOAT,
            DARK_OAK_CHEST_BOAT, MANGROVE_CHEST_BOAT, BAMBOO_CHEST_RAFT, CHERRY_CHEST_BOAT, PALE_OAK_CHEST_BOAT,
            POPLAR_CHEST_BOAT
    );
    // Names are ordered by the numeric variant used by Bedrock
    private static final Map<ChunkerVanillaEntityType, List<String>> VARIANTS = Map.ofEntries(
            Map.entry(AXOLOTL, List.of("lucy", "cyan", "gold", "wild", "blue")),
            Map.entry(CAT, List.of("white", "black", "red", "siamese", "british_shorthair", "calico", "persian", "ragdoll", "tabby", "all_black", "jellie")),
            Map.entry(FOX, List.of("red", "snow")),
            Map.entry(FROG, List.of("temperate", "cold", "warm")),
            Map.entry(HORSE, List.of("white", "creamy", "chestnut", "brown", "black", "gray", "dark_brown")),
            Map.entry(LLAMA, List.of("creamy", "white", "brown", "gray")),
            Map.entry(TRADER_LLAMA, List.of("creamy", "white", "brown", "gray")),
            Map.entry(MOOSHROOM, List.of("red", "brown")),
            Map.entry(PANDA, List.of("normal", "lazy", "worried", "playful", "brown", "weak", "aggressive")),
            Map.entry(PARROT, List.of("red_blue", "blue", "green", "yellow_blue", "gray")),
            Map.entry(RABBIT, List.of("brown", "white", "black", "white_splotched", "gold", "salt")),
            Map.entry(TROPICAL_FISH, List.of("small", "large"))
    );
    private static final List<String> WOLF_VARIANTS = List.of("pale", "ashen", "black", "chestnut", "rusty", "snowy", "spotted", "striped", "woods");
    private static final List<String> PROFESSIONS = List.of(
            "none", "farmer", "fisherman", "shepherd", "fletcher", "librarian", "cartographer", "cleric", "armorer",
            "weaponsmith", "toolsmith", "butcher", "leatherworker", "mason", "nitwit"
    );
    private static final List<String> VILLAGER_TYPES = List.of("plains", "desert", "jungle", "savanna", "snow", "swamp", "taiga");
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.BODY};
    private static final float UNBOUNDED = 1.0E30F;

    public BedrockVanillaEntityHandler() {
        super(null, VanillaEntity.class, () -> {
            throw new IllegalArgumentException("Unable to construct VanillaEntity without a type!");
        });
    }

    /**
     * Create the entity which should be used for an input.
     *
     * @param type  the type of the entity.
     * @param input the input NBT.
     * @return the entity to read into or null if the type isn't supported.
     */
    @Nullable
    public static VanillaEntity create(ChunkerEntityType type, CompoundTag input) {
        if (!(type instanceof ChunkerVanillaEntityType vanillaType)) return null;

        // The dragon is controlled by the fight data in the level, a second one would break the fight
        if (vanillaType == ENDER_DRAGON) return null;
        if (!vanillaType.isVanillaSpawnEgg() && !SUPPORTED_NON_MOBS.contains(vanillaType)) return null;

        // Tamed ocelots from before cats were added don't exist in Java
        if (vanillaType == OCELOT && getBoolean(input, "IsTamed")) return new VanillaEntity(CAT);

        // Resolve the type of boat
        if (vanillaType == OAK_BOAT || vanillaType == OAK_CHEST_BOAT) {
            List<ChunkerVanillaEntityType> boats = vanillaType == OAK_BOAT ? BOATS : CHEST_BOATS;
            vanillaType = getOrDefault(boats, getInt(input, "Variant", 0), vanillaType);
        }
        return new VanillaEntity(vanillaType);
    }

    @Override
    public void read(@NotNull BedrockResolvers resolvers, @NotNull CompoundTag input, @NotNull VanillaEntity value) {
        ChunkerVanillaEntityType type = (ChunkerVanillaEntityType) value.getEntityType();
        Set<String> definitions = readDefinitions(input);
        int variant = getInt(input, "Variant", getInt(input, "RabbitType", 0));

        // Bedrock stores the position of these entities higher than Java
        value.setPositionY(value.getPositionY() - getHeightOffset(type));

        // Generic properties
        value.setUniqueId(getLong(input, "UniqueID"));
        value.setOwnerId(getLong(input, "OwnerNew"));
        value.setLeashHolderId(getLong(input, "LeasherID"));
        value.setCustomName(input.getOptionalValue("CustomName", String.class)
                .filter(name -> !name.isEmpty())
                .map(JsonTextUtil::fromText)
                .orElse(null));
        value.setCustomNameVisible(getBoolean(input, "CustomNameVisible"));
        value.setPersistent(getBoolean(input, "Persistent"));
        value.setOnGround(getBoolean(input, "OnGround"));
        value.setBaby(getBoolean(input, "IsBaby"));
        value.setTamed(getBoolean(input, "IsTamed"));
        value.setSitting(getBoolean(input, "Sitting"));
        value.setSheared(getBoolean(input, "Sheared"));
        value.setChested(getBoolean(input, "Chested"));
        value.setAge(getOptionalInt(input, "Age"));
        value.setAir(getOptionalInt(input, "Air"));
        value.setSize(getOptionalInt(input, "Size"));
        value.setStrength(getOptionalInt(input, "Strength"));
        value.setColor(getInt(input, "Color", 0));
        value.setSecondaryColor(getInt(input, "Color2", 0));
        value.setMarkings(getInt(input, "MarkVariant", 0));
        List<String> tags = input.getListValues("Tags", StringTag.class, null);
        if (tags != null) value.getTags().addAll(tags);

        readAttributes(input, value);
        readEquipment(resolvers, input, value);
        readInventory(resolvers, input, value);

        // Variants, names are preferred as they're reliable even when the numeric variant wasn't saved
        value.setVariant(getOrDefault(VARIANTS.getOrDefault(type, List.of()), variant, null));
        switch (type) {
            case COW, PIG, CHICKEN -> value.setVariant(Optional.ofNullable(input.getCompound("properties"))
                    .map(properties -> properties.getString("minecraft:climate_variant", null))
                    .orElse("temperate"));
            case WOLF -> value.setVariant(WOLF_VARIANTS.stream()
                    .filter(name -> definitions.contains("minecraft:wolf_" + name))
                    .findFirst().orElse("pale"));
            case SALMON -> value.setVariant(definitions.contains("scale_small") ? "small" : definitions.contains("scale_large") ? "large" : "medium");
            // Undyed is 16, otherwise the name of the color is used
            case SHULKER -> value.setColor(Arrays.stream(ChunkerDyeColor.values())
                    .filter(color -> definitions.contains("minecraft:shulker_" + color.getName())
                            || (color == ChunkerDyeColor.LIGHT_GRAY && definitions.contains("minecraft:shulker_silver")))
                    .map(ChunkerDyeColor::getID)
                    .findFirst().orElse(16));
            case CAT -> {
                // Wild ocelots use 0, the other variants match cats
                if (variant == 0 && input.getString("identifier", "").equals("minecraft:ocelot")) value.setVariant("tabby");
            }
            case FALLING_BLOCK -> {
                CompoundTag block = input.getCompound("FallingBlock");
                if (block != null) value.setBlock(resolvers.readBlock(new BedrockBlockCompoundTag(block, false)));
                value.setAge(Math.max(1, getInt(input, "Time", 1)));
            }
            case CREEPER -> value.setSpecial(definitions.contains("minecraft:charged_creeper"));
            case IRON_GOLEM -> value.setSpecial(definitions.contains("minecraft:player_created"));
            case GOAT -> value.setSpecial(definitions.contains("goat_screamer") || definitions.contains("minecraft:goat_screamer"));
            case BEE -> value.setSpecial(definitions.contains("has_nectar"));
            case END_CRYSTAL -> value.setSpecial(getBoolean(input, "ShowBottom"));
            case VILLAGER, ZOMBIE_VILLAGER -> readVillager(input, value, definitions, variant);
            case ITEM -> {
                CompoundTag item = input.getCompound("Item");
                if (item != null) value.setItem(readItem(resolvers, item));
            }
            case EXPERIENCE_ORB -> value.setExperience(getInt(input, "experience value", 1));
            default -> {
            }
        }

        // Only the trades which have been unlocked should be present
        readTrades(resolvers, input, value);
    }

    @Override
    public void write(@NotNull BedrockResolvers resolvers, @NotNull CompoundTag output, @NotNull VanillaEntity value) {
        throw new IllegalArgumentException("Writing vanilla entities is not supported for Bedrock.");
    }

    private static double getHeightOffset(ChunkerVanillaEntityType type) {
        if (type == ITEM) return 0.125;
        if (type == FALLING_BLOCK) return 0.49;
        if (type == MINECART || type == CHEST_MINECART || type == HOPPER_MINECART || type == TNT_MINECART) return 0.4375;
        if (BOATS.contains(type) || CHEST_BOATS.contains(type)) return 0.375;
        return 0;
    }

    /**
     * Get the component groups which are active, these are stored as an ordered list of additions / removals.
     */
    private static Set<String> readDefinitions(CompoundTag input) {
        Set<String> active = new HashSet<>();
        List<String> definitions = input.getListValues("definitions", StringTag.class, null);
        if (definitions == null) return active;
        for (String definition : definitions) {
            if (definition.startsWith("+")) {
                active.add(definition.substring(1));
            } else if (definition.startsWith("-")) {
                active.remove(definition.substring(1));
            }
        }
        return active;
    }

    private static void readAttributes(CompoundTag input, VanillaEntity value) {
        ListTag<CompoundTag, Map<String, Tag<?>>> attributes = input.getList("Attributes", CompoundTag.class, null);
        if (attributes == null) return;
        for (CompoundTag attribute : attributes) {
            // Current is only saved when it's different on newer versions
            float base = attribute.getFloat("Base", 0F);
            float current = attribute.getFloat("Current", base);
            switch (attribute.getString("Name", "")) {
                case "minecraft:health", "generic.health" -> {
                    float max = attribute.getFloat("Max", attribute.getFloat("DefaultMax", base));
                    value.setHealth(current);
                    value.setMaxHealth(max < UNBOUNDED ? max : base);
                }
                case "minecraft:movement", "generic.movementSpeed" -> value.setMovementSpeed(base);
                case "minecraft:horse.jump_strength", "horse.jumpStrength" -> value.setJumpStrength(base);
                default -> {
                }
            }
        }
    }

    private static void readEquipment(BedrockResolvers resolvers, CompoundTag input, VanillaEntity value) {
        ListTag<CompoundTag, Map<String, Tag<?>>> armor = input.getList("Armor", CompoundTag.class, null);
        if (armor != null) {
            int index = 0;
            for (CompoundTag item : armor) {
                if (index >= ARMOR_SLOTS.length) break;
                putEquipment(value, ARMOR_SLOTS[index++], readItem(resolvers, item));
            }
        }
        for (EquipmentSlot slot : List.of(EquipmentSlot.MAIN_HAND, EquipmentSlot.OFF_HAND)) {
            ListTag<CompoundTag, Map<String, Tag<?>>> hand = input.getList(slot == EquipmentSlot.MAIN_HAND ? "Mainhand" : "Offhand", CompoundTag.class, null);
            if (hand != null && hand.size() > 0) {
                putEquipment(value, slot, readItem(resolvers, hand.iterator().next()));
            }
        }
    }

    private static void readInventory(BedrockResolvers resolvers, CompoundTag input, VanillaEntity value) {
        ChunkerVanillaEntityType type = (ChunkerVanillaEntityType) value.getEntityType();
        String lootTable = input.getString("LootTable", null);
        if (lootTable != null && !lootTable.isEmpty() && !type.isVanillaSpawnEgg() && resolvers.converter().shouldProcessLootTables()) {
            value.setLootTable(BedrockRandomizableContainerBlockEntityHandler.bedrockLootTableToChunker(lootTable));
        }

        ListTag<CompoundTag, Map<String, Tag<?>>> items = input.getList("ChestItems", CompoundTag.class, null);
        if (items != null) {
            int index = 0;
            for (CompoundTag itemTag : items) {
                int slot = getInt(itemTag, "Slot", index++);
                ChunkerItemStack item = readItem(resolvers, itemTag);
                if (item == null) continue;

                // Animals which can be ridden use the first slots for their equipment
                switch (type) {
                    case HORSE, SKELETON_HORSE, ZOMBIE_HORSE, CAMEL, CAMEL_HUSK -> {
                        if (slot == 0) putEquipment(value, EquipmentSlot.SADDLE, item);
                        if (slot == 1) putEquipment(value, EquipmentSlot.BODY, item);
                    }
                    case DONKEY, MULE, LLAMA, TRADER_LLAMA -> {
                        if (slot == 0) {
                            boolean llama = type == LLAMA || type == TRADER_LLAMA;
                            putEquipment(value, llama ? EquipmentSlot.BODY : EquipmentSlot.SADDLE, item);
                        } else {
                            value.getInventory().put(slot - 1, item);
                        }
                    }
                    default -> value.getInventory().put(slot, item);
                }
            }
        }

        // Some animals only use a flag for being saddled
        if (getBoolean(input, "Saddled") && !value.getEquipment().containsKey(EquipmentSlot.SADDLE)) {
            CompoundTag saddle = new CompoundTag();
            saddle.put("Name", "minecraft:saddle");
            saddle.put("Count", (byte) 1);
            saddle.put("Damage", (short) 0);
            putEquipment(value, EquipmentSlot.SADDLE, readItem(resolvers, saddle));
        }
    }

    private static void readVillager(CompoundTag input, VanillaEntity value, Set<String> definitions, int variant) {
        // The numeric values are only valid for the newer villagers, but the definitions are valid for both
        boolean modern = input.getString("identifier", "").endsWith("_v2");
        value.setProfession(PROFESSIONS.stream().filter(definitions::contains).findFirst()
                .orElseGet(() -> getOrDefault(PROFESSIONS, modern ? variant : 0, "none")));
        value.setVillagerType(VILLAGER_TYPES.stream().filter(name -> definitions.contains(name + "_villager")).findFirst()
                .orElseGet(() -> getOrDefault(VILLAGER_TYPES, modern ? getInt(input, "MarkVariant", 0) : 0, "plains")));
        value.setVillagerLevel(Math.max(1, Math.min(5, getInt(input, "TradeTier", 0) + 1)));
        value.setExperience(getInt(input, "TradeExperience", 0));
    }

    private static void readTrades(BedrockResolvers resolvers, CompoundTag input, VanillaEntity value) {
        CompoundTag offers = input.getCompound("Offers");
        if (offers == null) return;
        ListTag<CompoundTag, Map<String, Tag<?>>> recipes = offers.getList("Recipes", CompoundTag.class, null);
        if (recipes == null) return;

        for (CompoundTag recipe : recipes) {
            // Bedrock generates every tier in advance, Java generates them when the villager levels up
            if (getInt(recipe, "tier", 0) >= value.getVillagerLevel()) continue;

            ChunkerItemStack buyA = readTradeItem(resolvers, recipe, "buyA", "buyCountA");
            ChunkerItemStack buyB = readTradeItem(resolvers, recipe, "buyB", "buyCountB");
            ChunkerItemStack sell = readTradeItem(resolvers, recipe, "sell", null);

            // Never write a trade which is missing part of the price, as this would make it cheaper
            boolean missingB = buyB == null && recipe.getCompound("buyB") != null && isPresent(recipe.getCompound("buyB"));
            if (buyA == null || sell == null || missingB) continue;

            value.getTrades().add(new VanillaEntity.Trade(
                    buyA, buyB, sell,
                    getInt(recipe, "uses", 0),
                    getInt(recipe, "maxUses", 1),
                    getInt(recipe, "demand", 0),
                    recipe.getFloat("priceMultiplierA", 0F),
                    getInt(recipe, "traderExp", 0),
                    getBoolean(recipe, "rewardExp")
            ));
        }
    }

    @Nullable
    private static ChunkerItemStack readTradeItem(BedrockResolvers resolvers, CompoundTag recipe, String name, @Nullable String countName) {
        CompoundTag item = recipe.getCompound(name);
        if (item == null) return null;

        // The count on the recipe is what is used for the price
        int count = countName == null ? 0 : getInt(recipe, countName, 0);
        if (count > 0 && isPresent(item)) {
            item = item.clone();
            item.put("Count", (byte) Math.min(count, Byte.MAX_VALUE));
        }
        return readItem(resolvers, item);
    }

    private static boolean isPresent(CompoundTag item) {
        return (!item.getString("Name", "").isEmpty() || BedrockNumericItemResolver.isNumeric(item)) && getInt(item, "Count", 0) != 0;
    }

    @Nullable
    private static ChunkerItemStack readItem(BedrockResolvers resolvers, CompoundTag item) {
        if (!isPresent(item)) return null; // Empty slots are stored as items without a name
        ChunkerItemStack itemStack = resolvers.readItem(item);
        return itemStack.getIdentifier().isAir() ? null : itemStack;
    }

    private static void putEquipment(VanillaEntity value, EquipmentSlot slot, @Nullable ChunkerItemStack item) {
        if (item != null) value.getEquipment().put(slot, item);
    }

    private static <T> T getOrDefault(List<T> values, int index, T defaultValue) {
        return index >= 0 && index < values.size() ? values.get(index) : defaultValue;
    }

    // The type of number used varies between entities and versions
    @Nullable
    private static Number getNumber(CompoundTag input, String name) {
        Tag<?> tag = input.get(name);
        return tag != null && tag.getBoxedValue() instanceof Number number ? number : null;
    }

    @Nullable
    private static Integer getOptionalInt(CompoundTag input, String name) {
        Number number = getNumber(input, name);
        return number == null ? null : (Integer) number.intValue();
    }

    private static int getInt(CompoundTag input, String name, int defaultValue) {
        Number number = getNumber(input, name);
        return number == null ? defaultValue : number.intValue();
    }

    private static boolean getBoolean(CompoundTag input, String name) {
        return getInt(input, name, 0) != 0;
    }

    /**
     * Get an entity ID, where -1 and 0 are used for no entity.
     */
    @Nullable
    private static Long getLong(CompoundTag input, String name) {
        Number number = getNumber(input, name);
        return number == null || number.longValue() == -1L || number.longValue() == 0L ? null : (Long) number.longValue();
    }
}
