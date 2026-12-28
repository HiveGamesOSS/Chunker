package com.hivemc.chunker.conversion.encoding.bedrock.base.reader;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockEncoders;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.legacy.BedrockNumericBlockResolver;
import com.hivemc.chunker.conversion.encoding.bedrock.util.LevelDBChunkType;
import com.hivemc.chunker.conversion.encoding.bedrock.util.LevelDBKey;
import com.hivemc.chunker.conversion.encoding.bedrock.v1_26_70.reader.ColumnReader;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.biome.ChunkerBiome;
import com.hivemc.chunker.conversion.intermediate.column.biome.layout.ChunkerColumnBasedBiomes;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkCoordPair;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkerChunk;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerVanillaBlockType;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import com.hivemc.chunker.conversion.intermediate.world.Dimension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for reading terrain from early versions of Bedrock which use numeric blocks.
 */
public class BedrockNumericTerrainTests {
    private final WorldConverter converter = new WorldConverter(UUID.randomUUID()) {
        {
            level = new ChunkerLevel();
        }
    };
    private final BedrockResolvers resolvers = BedrockEncoders.latest().writerConstructor()
            .construct(null, BedrockDataVersion.latest().getVersion(), converter)
            .buildResolvers(converter).build();

    private static void setLegacy(byte[] terrain, int x, int y, int z, int id, int data) {
        int index = x << 11 | z << 7 | y;
        terrain[index] = (byte) id;
        terrain[32768 + (index >> 1)] |= (byte) (data << ((index & 1) * 4));
    }

    @Test
    public void testEveryIdIsKnown() {
        for (int id : BedrockNumericBlockResolver.getNames().keySet()) {
            if (id == 0) assertTrue(resolvers.readNumericBlock(id, 0).isAir());
            else assertNotEquals(ChunkerBlockIdentifier.AIR, resolvers.readNumericBlock(id, 0), "ID " + id);
        }
        assertTrue(resolvers.readNumericBlock(255, 0).isAir());
        assertEquals(ChunkerVanillaBlockType.OAK_PLANKS, resolvers.readNumericBlock(5, 15).getType()); // Invalid data
    }

    @Test
    public void testSubChunk() {
        // Blocks are ordered by X, Z then Y
        ByteBuffer buffer = ByteBuffer.allocate(1 + 4096 + 2048);
        buffer.put(1 + (3 << 8 | 5 << 4 | 7), (byte) 17);
        buffer.put(1 + 4096 + ((3 << 8 | 5 << 4 | 7) >> 1), (byte) (2 << 4)); // Birch
        buffer.put(1 + (15 << 8 | 14), (byte) 243);
        for (byte version : new byte[]{0, 2, 7}) {
            buffer.put(0, version);
            buffer.position(0);
            ChunkerChunk chunk = new ChunkerChunk((byte) 0);
            new BedrockChunkReader(resolvers, converter, Dimension.OVERWORLD, chunk).readPalette(buffer);
            assertEquals(ChunkerVanillaBlockType.BIRCH_LOG, chunk.getPalette().get(3, 7, 5, ChunkerBlockIdentifier.AIR).getType());
            assertEquals(ChunkerVanillaBlockType.PODZOL, chunk.getPalette().get(15, 14, 0, ChunkerBlockIdentifier.AIR).getType());
            assertTrue(chunk.getPalette().get(5, 7, 3, ChunkerBlockIdentifier.AIR).isAir());
        }
    }

    @Test
    public void testLegacyTerrain(@TempDir Path directory) throws Exception {
        byte[] terrain = new byte[83200];
        setLegacy(terrain, 1, 0, 2, 7, 0);
        setLegacy(terrain, 1, 100, 2, 35, 14);
        setLegacy(terrain, 1, 101, 2, 35, 11);
        setLegacy(terrain, 15, 127, 0, 89, 0);
        // Desert for one column and plains for the rest, with a grass color following the biome
        for (int i = 0; i < 256; i++) {
            terrain[82176 + i * 4] = 1;
            terrain[82176 + i * 4 + 1] = 99;
        }
        terrain[82176 + (2 << 4 | 1) * 4] = 2;

        assertTrue(new File(directory.toFile(), "db").mkdirs());
        BedrockLevelReader reader = new BedrockLevelReader(directory.toFile(), BedrockDataVersion.latest().getVersion(), converter);
        reader.openDatabase();
        ChunkerColumn column = new ChunkerColumn(new ChunkCoordPair(4, -5));
        try {
            reader.database.put(LevelDBKey.key(Dimension.OVERWORLD, column.getPosition(), LevelDBChunkType.LEGACY_TERRAIN), terrain);
            ColumnReader columnReader = new ColumnReader(resolvers, converter, reader.database, Dimension.OVERWORLD, column.getPosition());
            ((BedrockColumnReader) columnReader).readChunks(column);
            ((BedrockColumnReader) columnReader).readBiomeHeightMap(column);
        } finally {
            reader.free();
        }

        // Empty chunks aren't added
        assertEquals(Set.of((byte) 0, (byte) 6, (byte) 7), column.getChunks().keySet());
        assertEquals(ChunkerVanillaBlockType.BEDROCK, column.getBlock(1, 0, 2).getType());
        assertEquals(ChunkerVanillaBlockType.RED_WOOL, column.getBlock(1, 100, 2).getType());
        assertEquals(ChunkerVanillaBlockType.BLUE_WOOL, column.getBlock(1, 101, 2).getType());
        assertEquals(ChunkerVanillaBlockType.GLOWSTONE, column.getBlock(15, 127, 0).getType());
        assertTrue(column.getBlock(2, 100, 1).isAir());

        ChunkerBiome[] biomes = assertInstanceOf(ChunkerColumnBasedBiomes.class, column.getBiomes()).asColumn(ChunkerBiome.ChunkerVanillaBiome.OCEAN);
        assertEquals(ChunkerBiome.ChunkerVanillaBiome.DESERT, biomes[2 << 4 | 1]);
        assertEquals(ChunkerBiome.ChunkerVanillaBiome.PLAINS, biomes[1 << 4 | 2]);
    }
}
