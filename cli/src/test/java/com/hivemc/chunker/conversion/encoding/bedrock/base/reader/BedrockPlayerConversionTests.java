package com.hivemc.chunker.conversion.encoding.bedrock.base.reader;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.util.LevelDBKey;
import com.hivemc.chunker.conversion.encoding.java.JavaDataVersion;
import com.hivemc.chunker.conversion.encoding.java.v26_1.writer.LevelWriter;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevelPlayer;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevelSettings;
import com.hivemc.chunker.nbt.TagType;
import com.hivemc.chunker.nbt.tags.Tag;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.collection.ListTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that every player is converted from Bedrock to Java.
 */
public class BedrockPlayerConversionTests {
    private static final UUID JAVA_UUID = UUID.fromString("11111111-2222-3333-4444-555555555555");

    private static ListTag<CompoundTag, Map<String, Tag<?>>> item(String name, int slot) {
        CompoundTag item = new CompoundTag();
        item.put("Name", name);
        item.put("Count", (byte) 3);
        item.put("Damage", (short) 0);
        item.put("Slot", (byte) slot);
        return new ListTag<>(TagType.COMPOUND, List.of(item));
    }

    private static byte[] player(long uniqueId, String item) throws Exception {
        CompoundTag hunger = new CompoundTag();
        hunger.put("Name", "minecraft:player.hunger");
        hunger.put("Base", 20F);
        hunger.put("Current", 12F);
        CompoundTag player = new CompoundTag();
        player.put("UniqueID", uniqueId);
        player.put("Inventory", item(item, 5));
        player.put("EnderChestInventory", item("minecraft:emerald", 26));
        player.put("PlayerLevel", 30);
        player.put("PlayerLevelProgress", 0.5F);
        player.put("Attributes", new ListTag<>(TagType.COMPOUND, List.of(hunger)));
        return Tag.writeBedrockNBT(player);
    }

    @Test
    public void testEveryPlayerIsConverted(@TempDir Path directory) throws Exception {
        WorldConverter converter = new WorldConverter(UUID.randomUUID());
        converter.setPlayerUUIDs(Map.of(-2L, JAVA_UUID));

        // Create a world with the owner, an outdated copy of the owner and two other players
        BedrockLevelReader reader = new BedrockLevelReader(directory.toFile(), BedrockDataVersion.latest().getVersion(), converter);
        assertTrue(new File(directory.toFile(), "db").mkdirs());
        reader.openDatabase();
        ChunkerLevel level = new ChunkerLevel();
        try {
            reader.database.put(LevelDBKey.LOCAL_PLAYER, player(-1L, "minecraft:diamond"));
            reader.database.put("player_server_a".getBytes(StandardCharsets.UTF_8), player(-1L, "minecraft:dirt"));
            reader.database.put("player_server_b".getBytes(StandardCharsets.UTF_8), player(-2L, "minecraft:apple"));
            reader.database.put("player_server_c".getBytes(StandardCharsets.UTF_8), player(-3L, "minecraft:stick"));
            reader.parsePlayers(level);
        } finally {
            reader.free();
        }
        assertEquals(-1L, level.getPlayer().getUniqueId());
        assertEquals(List.of(-2L, -3L), level.getOtherPlayers().stream().map(ChunkerLevelPlayer::getUniqueId).toList());

        // Write the players
        level.setSettings(new ChunkerLevelSettings());
        File output = new File(directory.toFile(), "output");
        new LevelWriter(output, JavaDataVersion.latest().getVersion(), converter) {
            void write() throws Exception {
                for (ChunkerLevelPlayer player : level.getOtherPlayers()) writePlayerFile(level, player);
            }
        }.write();
        File players = new File(new File(output, "players"), "data");
        assertEquals(2, players.list().length);
        assertTrue(new File(players, "4368756e-6b65-4000-ffff-fffffffffffd.dat").isFile()); // Unknown UUID

        CompoundTag player = Tag.readGZipJavaNBT(new File(players, JAVA_UUID + ".dat"));
        CompoundTag item = player.getList("Inventory", CompoundTag.class).get(0);
        assertEquals("minecraft:apple", item.getString("id"));
        assertEquals(5, item.getByte("Slot"));
        CompoundTag enderItem = player.getList("EnderItems", CompoundTag.class).get(0);
        assertEquals("minecraft:emerald", enderItem.getString("id"));
        assertEquals(26, enderItem.getByte("Slot"));
        assertEquals(30, player.getInt("XpLevel"));
        assertEquals(0.5F, player.getFloat("XpP"));
        assertEquals(12, player.getInt("foodLevel"));
    }
}
