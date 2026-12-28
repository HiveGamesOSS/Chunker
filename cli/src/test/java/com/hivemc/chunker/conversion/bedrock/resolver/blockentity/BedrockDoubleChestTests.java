package com.hivemc.chunker.conversion.bedrock.resolver.blockentity;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.bedrock.resolver.MockConverter;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockDataVersion;
import com.hivemc.chunker.conversion.encoding.bedrock.BedrockEncoders;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.blockentity.type.BedrockChestBlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.BlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.blockentity.container.ContainerBlockEntity;
import com.hivemc.chunker.conversion.intermediate.column.chunk.ChunkCoordPair;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.ChunkerVanillaBlockType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.VanillaBlockStates;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.ChestType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.block.states.vanilla.types.FacingDirectionHorizontal;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.type.item.ChunkerVanillaItemType;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.conversion.intermediate.level.ChunkerLevel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests to ensure the lead (top) half of a Bedrock double chest is always the right half, as Java shows the right first.
 */
public class BedrockDoubleChestTests {
    private static final ChunkerItemStack TOP = new ChunkerItemStack(ChunkerVanillaItemType.DIAMOND);
    private static final ChunkerItemStack BOTTOM = new ChunkerItemStack(ChunkerVanillaItemType.EMERALD);

    private static BedrockChestBlockEntity chest(int x, int pairX, boolean lead) {
        BedrockChestBlockEntity chest = new BedrockChestBlockEntity();
        chest.setX(x);
        chest.setY(64);
        chest.setZ(5);
        chest.setPairX(pairX);
        chest.setPairZ(5);
        chest.setLead(lead);
        chest.getItems().put((byte) (lead ? 3 : 7), lead ? TOP : BOTTOM);
        return chest;
    }

    @ParameterizedTest
    @CsvSource({
            "CHEST,NORTH,true", "CHEST,NORTH,false", "CHEST,SOUTH,true", "CHEST,SOUTH,false",
            "TRAPPED_CHEST,NORTH,true", "TRAPPED_CHEST,NORTH,false", "TRAPPED_CHEST,SOUTH,true", "TRAPPED_CHEST,SOUTH,false"
    })
    public void testLeadIsRight(ChunkerVanillaBlockType type, FacingDirectionHorizontal facing, boolean firstIsLead) {
        WorldConverter converter = new MockConverter(new ChunkerLevel());
        BedrockResolvers resolvers = BedrockEncoders.latest().writerConstructor()
                .construct(null, BedrockDataVersion.latest().getVersion(), converter)
                .buildResolvers(converter).build();

        ChunkerColumn column = new ChunkerColumn(new ChunkCoordPair(0, 0));
        ChunkerBlockIdentifier block = new ChunkerBlockIdentifier(type, Map.of(VanillaBlockStates.FACING_HORIZONTAL, facing));
        column.setBlock(4, 64, 5, block);
        column.setBlock(5, 64, 5, block);
        List<BlockEntity> blockEntities = column.getBlockEntities();
        blockEntities.add(chest(4, 5, firstIsLead));
        blockEntities.add(chest(5, 4, !firstIsLead));

        // Process in the same way as the reader
        for (int i = 0; i < blockEntities.size(); i++) {
            BlockEntity entity = blockEntities.get(i);
            blockEntities.set(i, resolvers.blockEntityResolver().updateBeforeProcess(column, entity.getX(), entity.getY(), entity.getZ(), entity));
        }

        for (BlockEntity entity : blockEntities) {
            boolean right = column.getBlock(entity.getX(), 64, 5).getState(VanillaBlockStates.CHEST_TYPE) == ChestType.RIGHT;
            assertEquals(right ? Map.of((byte) 3, TOP) : Map.of((byte) 7, BOTTOM), ((ContainerBlockEntity) entity).getItems());
        }
    }
}
