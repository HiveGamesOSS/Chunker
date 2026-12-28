package com.hivemc.chunker.conversion.bedrock.resolver.entity;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.bedrock.resolver.MockConverter;
import com.hivemc.chunker.conversion.encoding.base.Version;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockEncoders;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.java.JavaDataVersion;
import com.hivemc.chunker.conversion.encoding.java.JavaEncoders;
import com.hivemc.chunker.conversion.encoding.java.base.resolver.JavaResolvers;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkCoordPair;
import com.hivemc.chunker.conversion.intermediate.column.entity.Entity;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import com.hivemc.chunker.nbt.TagType;
import com.hivemc.chunker.nbt.tags.Tag;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.collection.ListTag;
import com.hivemc.chunker.nbt.tags.primitive.DoubleTag;
import com.hivemc.chunker.nbt.tags.primitive.FloatTag;
import com.hivemc.chunker.nbt.tags.primitive.StringTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to ensure entities without a dedicated handler are converted from Bedrock to Java.
 */
public class VanillaEntityConversionTests {
    private static final long WORLD_OWNER = -4294967295L;
    private static final UUID PLAYER = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final int[] PLAYER_INTS = {0x11111111, 0x22223333, 0x44445555, 0x55555555};
    private static final long OTHER_PLAYER_ID = -12884901884L;
    private static final UUID OTHER_PLAYER = UUID.fromString("66666666-7777-7777-0000-000100000002");

    private static CompoundTag bedrock(String identifier, String... definitions) {
        CompoundTag tag = new CompoundTag();
        tag.put("identifier", identifier);
        tag.put("UniqueID", -1234L);
        tag.put("OwnerNew", -1L);
        tag.put("LeasherID", -1L);
        tag.put("Pos", floats(1.5F, 64F, -2.5F));
        tag.put("Motion", floats(0F, 0F, 0F));
        tag.put("Rotation", floats(90F, 0F));
        ListTag<StringTag, String> list = new ListTag<>(TagType.STRING, definitions.length);
        for (String definition : definitions) list.add(new StringTag(definition));
        tag.put("definitions", list);
        return tag;
    }

    private static ListTag<FloatTag, Float> floats(float... values) {
        ListTag<FloatTag, Float> list = new ListTag<>(TagType.FLOAT, values.length);
        for (float value : values) list.add(new FloatTag(value));
        return list;
    }

    private static CompoundTag item(String name, int slot) {
        CompoundTag item = new CompoundTag();
        item.put("Name", name);
        item.put("Count", (byte) 1);
        item.put("Damage", (short) 0);
        item.put("Slot", (byte) slot);
        return item;
    }

    private static Optional<Entity> read(CompoundTag input, WorldConverter converter) {
        BedrockResolvers resolvers = BedrockEncoders.latest().writerConstructor()
                .construct(null, BedrockDataVersion.latest().getVersion(), converter)
                .buildResolvers(converter).build();
        return resolvers.entityResolver().to(input);
    }

    private static Optional<CompoundTag> convert(CompoundTag input, Version version) {
        WorldConverter converter = new MockConverter(new ChunkerLevel());
        converter.setPlayerUUIDs(Map.of(WORLD_OWNER, PLAYER, OTHER_PLAYER_ID, OTHER_PLAYER));
        JavaResolvers java = JavaEncoders.getNearestEncoder(JavaDataVersion.getNearestVersion(version)).writerConstructor()
                .construct(null, version, converter).buildResolvers(converter).build();
        return java.entityResolver().from(read(input, converter).orElseThrow());
    }

    private static CompoundTag convertLatest(CompoundTag input) {
        return convert(input, JavaDataVersion.latest().getVersion()).orElseThrow();
    }

    @Test
    public void testHorse() {
        CompoundTag input = bedrock("minecraft:horse", "+minecraft:horse_adult", "-minecraft:horse_wild", "+minecraft:horse_tamed", "+minecraft:base_darkbrown", "+minecraft:markings_white_fields");
        input.put("IsTamed", (byte) 1);
        input.put("OwnerNew", WORLD_OWNER);
        input.put("Variant", 6);
        input.put("MarkVariant", 2);
        input.put("CustomName", "Test");
        ListTag<CompoundTag, Map<String, Tag<?>>> items = new ListTag<>(TagType.COMPOUND, 2);
        items.add(item("minecraft:saddle", 0));
        items.add(item("minecraft:golden_horse_armor", 1));
        input.put("ChestItems", items);

        CompoundTag output = convertLatest(input);
        assertEquals("minecraft:horse", output.getString("id"));
        assertEquals(6 | 2 << 8, output.getInt("Variant"));
        assertEquals((byte) 1, output.getByte("Tame"));
        assertArrayEquals(PLAYER_INTS, output.getIntArray("Owner"));
        assertTrue(output.contains("CustomName"));
        assertEquals("minecraft:saddle", output.getCompound("equipment").getCompound("saddle").getString("id"));
        assertEquals("minecraft:golden_horse_armor", output.getCompound("equipment").getCompound("body").getString("id"));

        // Before equipment was combined
        CompoundTag old = convert(input, new Version(1, 20, 4)).orElseThrow();
        assertFalse(old.contains("equipment"));
        assertEquals("minecraft:saddle", old.getCompound("SaddleItem").getString("id"));
        assertEquals("minecraft:golden_horse_armor", old.getCompound("ArmorItem").getString("id"));
    }

    @Test
    public void testSecondOwner() {
        CompoundTag input = bedrock("minecraft:horse", "+minecraft:horse_tamed");
        input.put("IsTamed", (byte) 1);
        input.put("OwnerNew", OTHER_PLAYER_ID);
        assertArrayEquals(new int[]{0x66666666, 0x77777777, 1, 2}, convertLatest(input).getIntArray("Owner"));
    }

    @Test
    public void testOtherOwnerIsNotReplaced() {
        CompoundTag input = bedrock("minecraft:cat", "+minecraft:cat_tame");
        input.put("IsTamed", (byte) 1);
        input.put("OwnerNew", -999L);
        input.put("Variant", 3);
        CompoundTag output = convertLatest(input);
        assertEquals("minecraft:siamese", output.getString("variant"));
        assertEquals(4, output.getIntArray("Owner").length);
        assertFalse(Arrays.equals(PLAYER_INTS, output.getIntArray("Owner")));
    }

    @Test
    public void testBabies() {
        CompoundTag cow = bedrock("minecraft:cow", "+minecraft:cow_baby");
        cow.put("IsBaby", (byte) 1);
        cow = convertLatest(cow);
        assertTrue(cow.getInt("Age") < 0);
        assertFalse(cow.contains("IsBaby"));

        CompoundTag zombie = bedrock("minecraft:zombie", "+minecraft:zombie_baby");
        zombie.put("IsBaby", (byte) 1);
        zombie = convertLatest(zombie);
        assertEquals((byte) 1, zombie.getByte("IsBaby"));
        assertFalse(zombie.contains("Age"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"torch", "redstone_torch", "soul_torch", "copper_torch"})
    public void testWallTorchItem(String torch) {
        CompoundTag states = new CompoundTag();
        states.put("torch_facing_direction", "west");
        CompoundTag block = new CompoundTag();
        block.put("name", "minecraft:" + torch);
        block.put("states", states);
        block.put("version", 17959425);
        CompoundTag item = item("minecraft:" + torch, 0);
        item.put("Block", block);
        CompoundTag input = bedrock("minecraft:item");
        input.put("Item", item);
        assertEquals("minecraft:" + torch, convertLatest(input).getCompound("Item").getString("id"));
        if (!torch.equals("copper_torch")) {
            CompoundTag old = convert(input, new Version(1, 20, 4)).orElseThrow();
            assertEquals("minecraft:" + torch, old.getCompound("Item").getString("id"));
        }
    }

    @Test
    public void testBoatTypeBeforeSplit() {
        CompoundTag input = bedrock("minecraft:boat");
        input.put("Variant", 5);
        assertEquals("minecraft:dark_oak_boat", convertLatest(input).getString("id"));
        CompoundTag old = convert(input, new Version(1, 20, 4)).orElseThrow();
        assertEquals("minecraft:boat", old.getString("id"));
        assertEquals("dark_oak", old.getString("Type"));
    }

    @Test
    public void testDuplicatesAreRemoved() {
        WorldConverter converter = new MockConverter(new ChunkerLevel());
        BedrockResolvers resolvers = BedrockEncoders.latest().writerConstructor()
                .construct(null, BedrockDataVersion.latest().getVersion(), converter)
                .buildResolvers(converter).build();
        Entity entity = resolvers.entityResolver().to(bedrock("minecraft:cow")).orElseThrow();
        assertFalse(resolvers.entityResolver().shouldRemoveBeforeProcess(null, entity));
        assertTrue(resolvers.entityResolver().shouldRemoveBeforeProcess(null, entity));
    }

    @Test
    public void testUnsupportedIsMissing() {
        assertTrue(read(bedrock("minecraft:arrow"), new MockConverter(new ChunkerLevel())).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.13.2", "1.14.4", "1.15.2", "1.16.5", "1.18.2", "1.19.4", "1.20.4", "1.20.6", "1.21.1", "1.21.4", "1.21.5"})
    public void testVersions(String version) {
        String[] parts = version.split("\\.");
        Version target = new Version(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        for (String identifier : new String[]{"cow", "horse", "wolf", "villager_v2", "zombie", "chest_minecart", "armor_stand", "sheep", "slime"}) {
            CompoundTag output = convert(bedrock("minecraft:" + identifier), target).orElseThrow(() -> new AssertionError(identifier));
            assertEquals(target.isGreaterThanOrEqual(1, 16, 0), output.contains("UUID"), identifier);
            assertEquals(3, output.getListValues("Pos", DoubleTag.class, null).size());
        }
    }

    @ParameterizedTest
    @CsvSource({"10,chicken", "2854,enderman", "1116962,skeleton", "199456,zombie", "98,chest_minecart"})
    public void testNumericIdentifiers(int id, String expected) {
        CompoundTag input = bedrock("");
        input.remove("identifier");
        input.put("id", id);
        assertEquals("minecraft:" + expected, convertLatest(input).getString("id"));
    }

    @Test
    public void testTamedOcelotBecomesCat() {
        CompoundTag input = bedrock("minecraft:ocelot");
        assertEquals("minecraft:ocelot", convertLatest(input).getString("id"));
        input.put("IsTamed", (byte) 1);
        input.put("OwnerNew", WORLD_OWNER);
        input.put("Variant", 2);
        CompoundTag output = convertLatest(input);
        assertEquals("minecraft:cat", output.getString("id"));
        assertEquals("minecraft:red", output.getString("variant"));
        assertArrayEquals(PLAYER_INTS, output.getIntArray("Owner"));
    }

    @Test
    public void testFallingBlock() {
        CompoundTag block = new CompoundTag();
        block.put("name", "minecraft:gravel");
        block.put("states", new CompoundTag());
        block.put("version", 17959425);
        CompoundTag input = bedrock("minecraft:falling_block");
        input.put("FallingBlock", block);
        input.put("Time", (byte) 9);
        CompoundTag output = convertLatest(input);
        assertEquals("minecraft:falling_block", output.getString("id"));
        assertEquals(9, output.getInt("Time"));
        assertTrue(output.getCompound("BlockState").toSNBT().contains("minecraft:gravel"));
    }

    @Test
    public void testSharedIdAndFenceLeash() {
        WorldConverter converter = new MockConverter(new ChunkerLevel());
        BedrockResolvers bedrock = BedrockEncoders.latest().writerConstructor()
                .construct(null, BedrockDataVersion.latest().getVersion(), converter)
                .buildResolvers(converter).build();
        CompoundTag knotTag = bedrock("minecraft:leash_knot");
        knotTag.put("UniqueID", -55L);
        knotTag.put("Pos", floats(4.5F, 70.25F, -3.5F));
        CompoundTag boatTag = bedrock("minecraft:boat");
        boatTag.put("UniqueID", -66L);
        boatTag.put("LeasherID", -55L);
        CompoundTag cowTag = bedrock("minecraft:cow");
        cowTag.put("LeasherID", -55L);

        ChunkerColumn column = new ChunkerColumn(new ChunkCoordPair(0, 0));
        Entity knot = bedrock.entityResolver().to(knotTag).orElseThrow();
        Entity cow = bedrock.entityResolver().to(cowTag).orElseThrow();
        column.getEntities().add(knot);
        column.getEntities().add(cow);
        cow = bedrock.entityResolver().updateBeforeProcess(column, cow);
        assertTrue(bedrock.entityResolver().shouldRemoveBeforeProcess(column, knot));
        assertFalse(bedrock.entityResolver().shouldRemoveBeforeProcess(column, cow));

        Version version = JavaDataVersion.latest().getVersion();
        JavaResolvers java = JavaEncoders.getNearestEncoder(JavaDataVersion.latest()).writerConstructor()
                .construct(null, version, converter).buildResolvers(converter).build();
        assertArrayEquals(new int[]{4, 70, -4}, java.entityResolver().from(cow).orElseThrow().getIntArray("leash"));

        // Boats can also be leashed
        Entity boat = bedrock.entityResolver().updateBeforeProcess(column, bedrock.entityResolver().to(boatTag).orElseThrow());
        assertArrayEquals(new int[]{4, 70, -4}, java.entityResolver().from(boat).orElseThrow().getIntArray("leash"));

        // A different entity which uses the same ID should be kept, but with a new ID
        VanillaEntity pig = (VanillaEntity) bedrock.entityResolver().to(bedrock("minecraft:pig")).orElseThrow();
        assertFalse(bedrock.entityResolver().shouldRemoveBeforeProcess(column, pig));
        assertNotEquals(((VanillaEntity) cow).getUniqueId(), pig.getUniqueId());
    }

    @ParameterizedTest
    @CsvSource({"minecraft:wither_skull,0", "minecraft:wither_skull_dangerous,1"})
    public void testWitherSkullsStayInPlace(String identifier, byte dangerous) {
        CompoundTag input = bedrock(identifier);
        input.put("Motion", floats(-1.013905F, 0.23278098F, 0.60184354F));
        input.put("Rotation", floats(-59.307068F, 11.168093F));
        CompoundTag output = convertLatest(input);
        assertEquals("minecraft:wither_skull", output.getString("id"));
        assertEquals(dangerous, output.getByte("dangerous"));
        assertEquals(List.of(0D, 0D, 0D), output.getListValues("Motion", DoubleTag.class));
        assertEquals(0D, output.getDouble("acceleration_power"));
        assertEquals(List.of(239.307068F, -11.168093F), output.getListValues("Rotation", FloatTag.class));
    }
}
