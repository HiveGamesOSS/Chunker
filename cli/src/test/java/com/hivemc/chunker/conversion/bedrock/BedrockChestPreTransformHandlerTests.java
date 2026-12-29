package com.hivemc.chunker.conversion.bedrock;

import com.hivemc.chunker.conversion.encoding.bedrock.base.reader.pretransform.handlers.BedrockChestPreTransformHandler;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.container.randomizable.ChestBlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkCoordPair;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerVanillaBlockType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.VanillaBlockStates;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.ChestType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.FacingDirectionHorizontal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BedrockChestPreTransformHandlerTests {
    @ParameterizedTest
    @CsvSource({
            "7, CHEST, LEFT, NORTH, RIGHT",
            "9, CHEST, RIGHT, NORTH, LEFT",
            "7, CHEST, LEFT, EAST, SINGLE",
            "9, CHEST, RIGHT, SOUTH, SINGLE",
            "7, TRAPPED_CHEST, LEFT, NORTH, SINGLE"
    })
    void onlyJoinMatchingChestHalves(int neighbourX, ChunkerVanillaBlockType type, ChestType side,
                                    FacingDirectionHorizontal facing, ChestType expected) {
        ChunkerColumn column = new ChunkerColumn(new ChunkCoordPair(0, 0));
        ChestBlockEntity chest = new ChestBlockEntity();
        chest.setX(8);
        chest.setZ(8);
        column.getBlockEntities().add(chest);
        ChunkerBlockIdentifier single = new ChunkerBlockIdentifier(ChunkerVanillaBlockType.CHEST)
                .copyWith(VanillaBlockStates.FACING_HORIZONTAL, FacingDirectionHorizontal.NORTH)
                .copyWith(VanillaBlockStates.CHEST_TYPE, ChestType.SINGLE);
        column.setBlock(8, 0, 8, single);
        column.setBlock(neighbourX, 0, 8, new ChunkerBlockIdentifier(type)
                .copyWith(VanillaBlockStates.FACING_HORIZONTAL, facing)
                .copyWith(VanillaBlockStates.CHEST_TYPE, side));

        ChunkerBlockIdentifier result = new BedrockChestPreTransformHandler().handle(column, Map.of(), 8, 0, 8, single);
        assertEquals(expected, result.getState(VanillaBlockStates.CHEST_TYPE));
    }
}
