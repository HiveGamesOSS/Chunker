package com.hivemc.chunker.conversion.bedrock.resolver;

import com.google.common.base.Preconditions;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.JsonElement;
import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockEncoders;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.itemstack.BedrockItemStackResolver;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.BannerBlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.BlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.DecoratedPotBlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerItemStackIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerItemStackIdentifierType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerCustomBlockType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerVanillaBlockType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.item.ChunkerItemType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.item.ChunkerVanillaItemType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.*;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.banner.ChunkerBannerPattern;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.enchantment.ChunkerEnchantmentType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.firework.ChunkerFireworkExplosion;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.firework.ChunkerFireworkShape;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.firework.ChunkerFireworks;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.trim.ChunkerTrim;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.trim.ChunkerTrimMaterial;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.trim.ChunkerTrimPattern;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerEntityType;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import com.hivemc.chunker.conversion.intermediate.level.map.ChunkerMap;
import com.hivemc.chunker.conversion.intermediate.world.Dimension;
import com.hivemc.chunker.conversion.intermediate.world.DimensionRegistry;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.resolver.property.Property;
import com.hivemc.chunker.util.JsonTextUtil;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to ensure Bedrock Item properties encode / decode symmetrically.
 */
public class BedrockBasicItemResolverTests {
    public static final Map<ChunkerItemProperty<?>, Object> DEFAULTS = Map.of(ChunkerItemProperty.AMOUNT, 1);
    public static final Set<ChunkerItemProperty<?>> SKIPPED_PROPERTIES = Set.of(
            ChunkerItemProperty.HORN_INSTRUMENT, // Inferred from item ID
            ChunkerItemProperty.POTION, // Inferred from item ID
            ChunkerItemProperty.STEW_EFFECT, // Inferred from item ID
            ChunkerItemProperty.ENTITY, // Not supported AFAIK
            ChunkerItemProperty.OMINOUS_BOTTLE_AMPLIFIER, // Inferred from item ID
            ChunkerItemProperty.EXPLORER_MAP, // Inferred from item ID
            ChunkerItemProperty.MAP_DECORATION // Stored in the map data rather than on the item
    );
    public static final Map<Class<? extends Enum<?>>, Set<?>> UNSUPPORTED_ENUMS = Map.of(
            ChunkerEnchantmentType.class, Set.of(ChunkerEnchantmentType.SWEEPING_EDGE),
            ChunkerVanillaEntityType.class, Set.of(
                    ChunkerVanillaEntityType.BLOCK_DISPLAY,
                    ChunkerVanillaEntityType.ITEM_DISPLAY,
                    ChunkerVanillaEntityType.TEXT_DISPLAY,
                    ChunkerVanillaEntityType.INTERACTION,
                    ChunkerVanillaEntityType.MARKER,
                    ChunkerVanillaEntityType.SPAWNER_MINECART,
                    ChunkerVanillaEntityType.SPECTRAL_ARROW,
                    ChunkerVanillaEntityType.GLOW_ITEM_FRAME,
                    ChunkerVanillaEntityType.ITEM_FRAME,
                    ChunkerVanillaEntityType.ILLUSIONER,
                    ChunkerVanillaEntityType.GIANT,
                    ChunkerVanillaEntityType.SPRUCE_BOAT,
                    ChunkerVanillaEntityType.BIRCH_BOAT,
                    ChunkerVanillaEntityType.JUNGLE_BOAT,
                    ChunkerVanillaEntityType.ACACIA_BOAT,
                    ChunkerVanillaEntityType.CHERRY_BOAT,
                    ChunkerVanillaEntityType.DARK_OAK_BOAT,
                    ChunkerVanillaEntityType.PALE_OAK_BOAT,
                    ChunkerVanillaEntityType.MANGROVE_BOAT,
                    ChunkerVanillaEntityType.BAMBOO_RAFT,
                    ChunkerVanillaEntityType.POPLAR_BOAT,
                    ChunkerVanillaEntityType.OAK_CHEST_BOAT,
                    ChunkerVanillaEntityType.SPRUCE_CHEST_BOAT,
                    ChunkerVanillaEntityType.BIRCH_CHEST_BOAT,
                    ChunkerVanillaEntityType.JUNGLE_CHEST_BOAT,
                    ChunkerVanillaEntityType.ACACIA_CHEST_BOAT,
                    ChunkerVanillaEntityType.CHERRY_CHEST_BOAT,
                    ChunkerVanillaEntityType.DARK_OAK_CHEST_BOAT,
                    ChunkerVanillaEntityType.PALE_OAK_CHEST_BOAT,
                    ChunkerVanillaEntityType.MANGROVE_CHEST_BOAT,
                    ChunkerVanillaEntityType.BAMBOO_CHEST_RAFT,
                    ChunkerVanillaEntityType.POPLAR_CHEST_BOAT,
                    ChunkerVanillaEntityType.MANNEQUIN,
                    ChunkerVanillaEntityType.CUSHION
            )
    );
    // Mock converter with two mock maps
    public static final WorldConverter converter = new MockConverter(new ChunkerLevel(null, null, List.of(
            new ChunkerMap(
                    1,
                    1,
                    100,
                    100,
                    (byte) 0,
                    Dimension.OVERWORLD,
                    0,
                    0,
                    true,
                    true,
                    null,
                    null
            ),
            new ChunkerMap(
                    2,
                    2,
                    100,
                    100,
                    (byte) 0,
                    Dimension.OVERWORLD,
                    0,
                    0,
                    true,
                    true,
                    null,
                    null
            )

    ), null, Collections.emptyList()));
    public static final BiMap<ChunkerLodestoneData, Integer> TEMP_LODESTONE_DATA = HashBiMap.create();
    public static final BedrockResolvers resolvers = BedrockEncoders.latest()
            .writerConstructor()
            .construct(null, BedrockDataVersion.latest().getVersion(), converter)
            .buildResolvers(converter)
            // Override the lodestoneData since it uses LevelDB
            .lodestoneData(TEMP_LODESTONE_DATA.inverse()::get, (data) -> {
                synchronized (TEMP_LODESTONE_DATA) {
                    return TEMP_LODESTONE_DATA.computeIfAbsent(data, a -> TEMP_LODESTONE_DATA.size() + 1);
                }
            })
            .build();
    public static final BedrockItemStackResolver RESOLVER = new BedrockItemStackResolver(resolvers);

    @ParameterizedTest
    @CsvSource({
            "minecraft:torch, TORCH",
            "minecraft:redstone_torch, REDSTONE_TORCH",
            "minecraft:soul_torch, SOUL_TORCH",
            "minecraft:copper_torch, COPPER_TORCH"
    })
    public void torchItemsIgnoreWallFacing(String name, ChunkerVanillaBlockType type) {
        CompoundTag item = new CompoundTag();
        item.put("Name", name);
        item.put("Count", (byte) 3);
        CompoundTag block = item.getOrCreateCompound("Block");
        block.put("name", name);
        block.getOrCreateCompound("states").put("torch_facing_direction", "east");

        ChunkerItemStack stack = RESOLVER.to(item).orElseThrow();
        assertEquals(type, stack.getIdentifier().getItemStackType());
        assertEquals(name, RESOLVER.from(stack).orElseThrow().getString("Name"));
    }

    @SuppressWarnings({"rawtypes"})
    public static Stream<Arguments> propertyTests() {
        Map<String, ChunkerItemProperty> properties = Property.getProperties(ChunkerItemProperty.class);

        return properties.values().stream().filter(a -> !SKIPPED_PROPERTIES.contains(a)).map(chunkerItemProperty -> Arguments.of(
                chunkerItemProperty,
                generatePropertyValues(chunkerItemProperty.getType(), chunkerItemProperty)
        ));
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] generatePropertyValues(Type type, ChunkerItemProperty<?> property) {
        Class<T> asClass = type instanceof Class<?> ? (Class<T>) type : ((Class<T>) ((ParameterizedType) type).getRawType());
        if (asClass.isEnum()) {
            Preconditions.checkArgument(asClass.getEnumConstants().length > 0, "Enum missing values! " + asClass.getName());

            // Ensure we only return constants that can actually be converted
            T[] constants = asClass.getEnumConstants();
            Set<T> unsupported = (Set<T>) UNSUPPORTED_ENUMS.get(asClass);

            // Remove unsupported entries
            if (unsupported != null) {
                constants = (T[]) Arrays.stream(constants).filter(entry -> !unsupported.contains(entry)).toArray();
            }
            return constants;
        } else if (asClass.equals(String.class)) {
            return (T[]) new String[]{"Test", "Test 123", "", "123"};
        } else if (asClass.equals(JsonElement.class)) {
            return (T[]) new JsonElement[]{
                    JsonTextUtil.fromText("Text"),
                    JsonTextUtil.fromText("Test 123"),
                    JsonTextUtil.fromText(""),
                    JsonTextUtil.fromText("123"),
            };
        } else if (asClass.equals(Integer.class)) {
            if (property == ChunkerItemProperty.DURABILITY || property == ChunkerItemProperty.ENCHANTMENTS) {
                // Bedrock only handles durability up to short max value
                return (T[]) new Integer[]{0, -1, (int) Short.MIN_VALUE, (int) Short.MAX_VALUE, 1337};
            } else if (property == ChunkerItemProperty.AMOUNT) {
                // Amount is actually a byte
                return (T[]) new Integer[]{0, -1, (int) Byte.MAX_VALUE, (int) Byte.MIN_VALUE};
            } else if (property == ChunkerItemProperty.MAP_INDEX) {
                // Just use index 0 and 1 since that is our pretend maps
                return (T[]) new Integer[]{0, 1};
            } else {
                return (T[]) new Integer[]{0, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, 1337};
            }
        } else if (asClass.equals(Boolean.class)) {
            return (T[]) new Boolean[]{true, false};
        } else if (asClass.equals(BlockEntity.class)) {
            DecoratedPotBlockEntity decoratedPotBlockEntity = new DecoratedPotBlockEntity();
            decoratedPotBlockEntity.setBack(ChunkerVanillaItemType.ARCHER_POTTERY_SHERD);

            BannerBlockEntity bannerBlockEntity = new BannerBlockEntity();
            bannerBlockEntity.getPatterns().add(Pair.of(ChunkerDyeColor.BLUE, ChunkerBannerPattern.DIAGONAL_LEFT));
            return (T[]) new BlockEntity[]{
                    decoratedPotBlockEntity,
                    bannerBlockEntity
            };
        } else if (property == ChunkerItemProperty.BUNDLE_CONTENTS && asClass.equals(ChunkerItemStack.class)) {
            // This is used for bundles at the minute, just basic item tests
            return (T[]) Stream.of(new ChunkerVanillaItemType[]{
                            ChunkerVanillaItemType.APPLE,
                            ChunkerVanillaItemType.BLAZE_ROD,
                            ChunkerVanillaItemType.CHERRY_BOAT
                    })
                    .map(a -> new ChunkerItemStack(a, Map.of(
                            ChunkerItemProperty.AMOUNT, 1
                    )))
                    .toArray();
        } else if (asClass.equals(ChunkerBlockIdentifier.class)) {
            return (T[]) new ChunkerBlockIdentifier[]{
                    new ChunkerBlockIdentifier(ChunkerVanillaBlockType.GRANITE),
                    new ChunkerBlockIdentifier(ChunkerVanillaBlockType.END_STONE),
                    new ChunkerBlockIdentifier(new ChunkerCustomBlockType("test:block", Collections.emptySet())),
            };
        } else if (asClass.equals(ChunkerItemStackIdentifier.class)) {
            return (T[]) Stream.<ChunkerItemStackIdentifier>concat(
                    Arrays.stream(generatePropertyValues(ChunkerVanillaItemType.class, property)),
                    Arrays.stream(generatePropertyValues(ChunkerBlockIdentifier.class, property))
            ).toArray();
        } else if (asClass.equals(ChunkerItemStackIdentifierType.class)) {
            return (T[]) Stream.<ChunkerItemStackIdentifierType>concat(
                    Arrays.stream(generatePropertyValues(ChunkerVanillaItemType.class, property)),
                    Stream.of(new ChunkerCustomBlockType("custom_block:test", Collections.emptySet()))
            ).toArray();
        } else if (asClass.equals(ChunkerItemType.class)) {
            return generatePropertyValues(ChunkerVanillaItemType.class, property);
        } else if (asClass.equals(ChunkerEntityType.class)) {
            return generatePropertyValues(ChunkerVanillaEntityType.class, property);
        } else if (asClass.equals(ChunkerItemDisplay.class)) {
            return (T[]) new ChunkerItemDisplay[]{
                    new ChunkerItemDisplay(JsonTextUtil.fromText("Hi"), null, null),
                    new ChunkerItemDisplay(null, List.of(JsonTextUtil.fromText("Hi!")), null),
                    new ChunkerItemDisplay(null, null, Color.BLACK),
                    new ChunkerItemDisplay(JsonTextUtil.fromText("Hi"), List.of(JsonTextUtil.fromText("Hello")), Color.RED),
                    new ChunkerItemDisplay(JsonTextUtil.fromText("Hi"), List.of(), Color.RED),
                    new ChunkerItemDisplay(JsonTextUtil.fromText("Hi"), List.of(JsonTextUtil.fromText("Hi"), JsonTextUtil.fromText("Hello")), null)
            };
        } else if (asClass.equals(ChunkerFireworks.class)) {
            return (T[]) new ChunkerFireworks[]{
                    new ChunkerFireworks((byte) 2, Collections.emptyList()),
                    new ChunkerFireworks((byte) 1, List.of(new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.SMALL_BALL,
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB()), new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB()), new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            false,
                            false
                    ))),
                    new ChunkerFireworks((byte) 1, List.of(new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.LARGE_BALL,
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB())),
                            List.of(new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            true,
                            true
                    ))),
                    new ChunkerFireworks((byte) 1, List.of(new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.CREEPER,
                            List.of(new Color(ChunkerDyeColor.BLACK.getJavaRGB())),
                            List.of(),
                            true,
                            true
                    ))),
            };
        } else if (asClass.equals(ChunkerFireworkExplosion.class)) {
            return (T[]) new ChunkerFireworkExplosion[]{
                    new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.SMALL_BALL,
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB()), new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB()), new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            false,
                            false
                    ),
                    new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.LARGE_BALL,
                            List.of(new Color(ChunkerDyeColor.RED.getJavaRGB())),
                            List.of(new Color(ChunkerDyeColor.GREEN.getJavaRGB())),
                            true,
                            true
                    ),
                    new ChunkerFireworkExplosion(
                            ChunkerFireworkShape.CREEPER,
                            List.of(new Color(ChunkerDyeColor.BLACK.getJavaRGB())),
                            List.of(),
                            true,
                            true
                    ),
            };
        } else if (asClass.equals(ChunkerTrim.class)) {
            Object[] patterns = generatePropertyValues(ChunkerTrimPattern.class, property);
            Object[] materials = generatePropertyValues(ChunkerTrimMaterial.class, property);
            List<ChunkerTrim> trims = new ArrayList<>();

            // Now add entries ascending up to the amount
            for (int i = 0; i < Math.max(patterns.length, materials.length); i++) {
                trims.add(new ChunkerTrim((ChunkerTrimMaterial) materials[i % materials.length], (ChunkerTrimPattern) patterns[i % patterns.length]));
            }

            return (T[]) trims.toArray();
        } else if (asClass.equals(ChunkerLodestoneData.class)) {
            List<ChunkerLodestoneData> chunkerLodestoneDatas = new ArrayList<>();
            DimensionRegistry dimensionRegistry = converter.getDimensionRegistry();
            for (Dimension dimension : dimensionRegistry.getDimensions()) {
                chunkerLodestoneDatas.add(new ChunkerLodestoneData(
                        dimension,
                        10,
                        10,
                        50,
                        true
                ));
                chunkerLodestoneDatas.add(new ChunkerLodestoneData(
                        dimension,
                        10,
                        10,
                        50,
                        false
                ));
                chunkerLodestoneDatas.add(new ChunkerLodestoneData(
                        dimension,
                        -100,
                        0,
                        -50,
                        true
                ));
            }

            return (T[]) chunkerLodestoneDatas.toArray();
        } else if (asClass.equals(List.class)) {
            Type listType = Object.class;
            if (type instanceof ParameterizedType) {
                listType = ((ParameterizedType) type).getActualTypeArguments()[0];
            }
            return (T[]) new List[]{
                    List.of(), // Empty list
                    List.of(generatePropertyValues(listType, property)), // Single value list
                    List.of(generatePropertyValues(listType, property)) // Every value list
            };
        } else if (asClass.equals(Pair.class)) {
            Type keyType = Object.class;
            if (type instanceof ParameterizedType) {
                keyType = ((ParameterizedType) type).getActualTypeArguments()[0];
            }
            Type valueType = Object.class;
            if (type instanceof ParameterizedType) {
                valueType = ((ParameterizedType) type).getActualTypeArguments()[1];
            }
            Object[] keys = generatePropertyValues(keyType, property);
            Object[] values = generatePropertyValues(valueType, property);
            List<Pair<?, ?>> pairs = new ArrayList<>();
            // Now add entries ascending up to the amount
            for (int i = 0; i < Math.max(keys.length, values.length); i++) {
                pairs.add(Pair.of(keys[i % keys.length], values[i % values.length]));
            }

            return (T[]) pairs.toArray();
        } else if (asClass.equals(Map.class)) {
            Type keyType = Object.class;
            if (type instanceof ParameterizedType) {
                keyType = ((ParameterizedType) type).getActualTypeArguments()[0];
            }
            Type valueType = Object.class;
            if (type instanceof ParameterizedType) {
                valueType = ((ParameterizedType) type).getActualTypeArguments()[1];
            }
            Object[] keys = generatePropertyValues(keyType, property);
            Object[] values = generatePropertyValues(valueType, property);
            List<Map<?, ?>> maps = new ArrayList<>();
            maps.add(Map.of()); // Empty map

            // Now add entries ascending up to the amount
            for (int i = 0; i < Math.max(keys.length, values.length); i++) {
                Map<Object, Object> map = new Object2ObjectOpenHashMap<>();
                for (int j = 0; j < i; j++) {
                    maps.add(Map.of(keys[j % keys.length], values[j % values.length]));
                }
                maps.add(map);
            }

            return (T[]) maps.toArray();
        } else {
            throw new IllegalArgumentException("Please add example tests for " + type);
        }
    }

    @ParameterizedTest
    @MethodSource("propertyTests")
    public <T> void checkPropertySupported(ChunkerItemProperty<T> property) {
        assertTrue(RESOLVER.getSupportedProperties().contains(property));
    }

    @ParameterizedTest
    @MethodSource("propertyTests")
    public <T> void checkPropertyValues(ChunkerItemProperty<T> property, T[] propertyValues) {
        for (T value : propertyValues) {
            ChunkerItemStack item;

            // Block entity needs specific block types
            if (property == ChunkerItemProperty.BLOCK_ENTITY) {
                if (value instanceof DecoratedPotBlockEntity) {
                    item = new ChunkerItemStack(new ChunkerBlockIdentifier(ChunkerVanillaBlockType.DECORATED_POT));
                } else {
                    item = new ChunkerItemStack(new ChunkerBlockIdentifier(ChunkerVanillaBlockType.WHITE_BANNER));
                }
            } else {
                // Use AIR
                item = new ChunkerItemStack(ChunkerBlockIdentifier.AIR);
            }
            item.put(property, value);
            Optional<CompoundTag> from = RESOLVER.from(item);
            assertTrue(from.isPresent(), () -> "Failed to convert " + item);

            Optional<ChunkerItemStack> to = RESOLVER.to(from.get());
            assertTrue(to.isPresent(), () -> "Failed to convert " + from.get());

            // Check property equals
            assertEquals(value, to.get().get(property));
        }
    }

    @ParameterizedTest
    @MethodSource("propertyTests")
    public <T> void checkPropertyAbsent(ChunkerItemProperty<T> property) {
        ChunkerItemStack item = new ChunkerItemStack(ChunkerBlockIdentifier.AIR);
        Optional<CompoundTag> from = RESOLVER.from(item);
        assertTrue(from.isPresent());

        Optional<ChunkerItemStack> to = RESOLVER.to(from.get());
        assertTrue(to.isPresent());

        // If the property has a default value check it is the default value
        if (DEFAULTS.containsKey(property)) {
            assertEquals(DEFAULTS.get(property), to.get().get(property));
        } else {
            assertNull(to.get().get(property));
        }
    }
}
