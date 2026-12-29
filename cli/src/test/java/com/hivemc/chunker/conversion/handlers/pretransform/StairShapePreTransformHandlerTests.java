package com.hivemc.chunker.conversion.handlers.pretransform;

import com.hivemc.chunker.conversion.encoding.bedrock.base.reader.pretransform.handlers.BedrockStairShapePreTransformHandler;
import com.hivemc.chunker.conversion.encoding.java.base.reader.pretransform.legacy.handlers.JavaLegacyStairShapePreTransformHandler;
import com.hivemc.chunker.conversion.handlers.pretransform.manager.handler.block.BlockPreTransformHandler;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkCoordPair;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerVanillaBlockType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.VanillaBlockStates;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.FacingDirectionHorizontal;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.StairShape;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StairShapePreTransformHandlerTests {
    static Stream<Arguments> cornerCases() {
        return Stream.of(new BedrockStairShapePreTransformHandler(), new JavaLegacyStairShapePreTransformHandler())
                .flatMap(handler -> Stream.of(
                        Arguments.of(handler, 7, 7, FacingDirectionHorizontal.NORTH, StairShape.STRAIGHT),
                        Arguments.of(handler, 7, 7, FacingDirectionHorizontal.EAST, StairShape.OUTER_RIGHT),
                        Arguments.of(handler, 7, 9, FacingDirectionHorizontal.EAST, StairShape.OUTER_RIGHT),
                        Arguments.of(handler, 9, 9, FacingDirectionHorizontal.NORTH, StairShape.STRAIGHT),
                        Arguments.of(handler, 9, 9, FacingDirectionHorizontal.EAST, StairShape.INNER_RIGHT),
                        Arguments.of(handler, 9, 7, FacingDirectionHorizontal.EAST, StairShape.INNER_RIGHT)
                ));
    }

    @ParameterizedTest
    @MethodSource("cornerCases")
    void checkContinuationOfTheCenterStair(BlockPreTransformHandler handler, int turnZ, int sideX,
                                           FacingDirectionHorizontal sideFacing, StairShape expected) {
        ChunkerColumn column = new ChunkerColumn(new ChunkCoordPair(0, 0));
        ChunkerBlockIdentifier center = new ChunkerBlockIdentifier(ChunkerVanillaBlockType.OAK_STAIRS)
                .copyWith(VanillaBlockStates.FACING_HORIZONTAL, FacingDirectionHorizontal.NORTH);
        column.setBlock(8, 0, 8, center);
        column.setBlock(8, 0, turnZ, center.copyWith(VanillaBlockStates.FACING_HORIZONTAL, FacingDirectionHorizontal.EAST));
        column.setBlock(sideX, 0, 8, center.copyWith(VanillaBlockStates.FACING_HORIZONTAL, sideFacing));

        ChunkerBlockIdentifier result = handler.handle(column, Map.of(), 8, 0, 8, center);
        assertEquals(expected, result.getState(VanillaBlockStates.STAIR_SHAPE));
    }
}
