package com.hivemc.chunker.conversion.bedrock.resolver;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockEncoders;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.legacy.BedrockNumericItemResolver;
import com.hivemc.chunker.conversion.encoding.java.JavaDataVersion;
import com.hivemc.chunker.conversion.encoding.java.JavaEncoders;
import com.hivemc.chunker.conversion.encoding.java.base.resolver.JavaResolvers;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import com.hivemc.chunker.nbt.TagType;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.collection.ListTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for items from early versions of Bedrock which use a number as the identifier.
 */
public class BedrockNumericItemTests {
    private final WorldConverter converter = new MockConverter(new ChunkerLevel());
    private final BedrockResolvers bedrock = BedrockEncoders.latest().writerConstructor()
            .construct(null, BedrockDataVersion.latest().getVersion(), converter)
            .buildResolvers(converter).build();
    private final JavaResolvers java = JavaEncoders.getNearestEncoder(JavaDataVersion.latest()).writerConstructor()
            .construct(null, JavaDataVersion.latest().getVersion(), converter).buildResolvers(converter).build();

    private static CompoundTag item(int id, int damage) {
        CompoundTag tag = new CompoundTag();
        tag.put("id", (short) id);
        tag.put("Damage", (short) damage);
        tag.put("Count", (byte) 3);
        return tag;
    }

    @Test
    public void testEveryIdIsKnown() {
        for (int id : BedrockNumericItemResolver.getNames().keySet()) {
            ChunkerItemStack item = bedrock.readItem(item(id, 0));
            String name = BedrockNumericItemResolver.getNames().get(id);
            assertEquals(name.equals("minecraft:air"), item.getIdentifier().isAir(), id + " " + name);
            if (!item.getIdentifier().isAir()) assertTrue(java.writeItem(item).isPresent(), id + " " + name);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "264,0,diamond", "17,2,birch_log", "44,3,cobblestone_slab", "35,7,gray_wool", "351,4,lapis_lazuli",
            "351,15,bone_meal", "325,0,bucket", "325,1,milk_bucket", "325,8,water_bucket", "325,10,lava_bucket",
            "383,22,ocelot_spawn_egg", "2,0,grass_block", "355,14,red_bed", "397,1,wither_skeleton_skull",
            // These are different to the number used by Java
            "125,0,dropper", "126,0,activator_rail", "158,0,oak_slab", "335,0,kelp", "457,0,beetroot",
            // Invalid variants use the default
            "388,32767,emerald"
    })
    public void testItems(int id, int damage, String expected) {
        CompoundTag output = java.writeItem(bedrock.readItem(item(id, damage))).orElseThrow();
        assertEquals("minecraft:" + expected, output.getString("id"));
        assertEquals(3, output.getInt("count"));
    }

    @Test
    public void testDamageAndEnchantments() {
        CompoundTag enchantment = new CompoundTag();
        enchantment.put("id", (short) 9);
        enchantment.put("lvl", (short) 3);
        CompoundTag tag = new CompoundTag();
        tag.put("ench", new ListTag<>(TagType.COMPOUND, List.of(enchantment)));
        CompoundTag input = item(276, 115);
        input.put("tag", tag);
        CompoundTag output = java.writeItem(bedrock.readItem(input)).orElseThrow();
        assertEquals("minecraft:diamond_sword", output.getString("id"));
        CompoundTag components = output.getCompound("components");
        assertEquals(115, components.getInt("minecraft:damage"));
        assertEquals(3, components.getCompound("minecraft:enchantments").getInt("minecraft:sharpness"));
    }

    @Test
    public void testUnknownIsAir() {
        assertTrue(bedrock.readItem(item(9999, 0)).getIdentifier().isAir());
    }
}
