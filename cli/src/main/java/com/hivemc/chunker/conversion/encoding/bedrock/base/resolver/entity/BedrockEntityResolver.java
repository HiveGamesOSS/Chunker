package com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity;

import com.hivemc.chunker.conversion.encoding.base.Version;
import com.hivemc.chunker.conversion.encoding.base.resolver.entity.EmptyEntityHandler;
import com.hivemc.chunker.conversion.encoding.base.resolver.entity.EntityResolver;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.BedrockResolvers;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockCushionEntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockEntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockHangingEntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockItemFrameEntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockPaintingEntityHandler;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.handlers.BedrockVanillaEntityHandler;
import com.hivemc.chunker.conversion.intermediate.column.ChunkerColumn;
import com.hivemc.chunker.conversion.intermediate.column.entity.Entity;
import com.hivemc.chunker.conversion.intermediate.column.entity.GlowItemFrameEntity;
import com.hivemc.chunker.conversion.intermediate.column.entity.VanillaEntity;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerEntityType;
import com.hivemc.chunker.conversion.intermediate.column.entity.type.ChunkerVanillaEntityType;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.primitive.IntTag;

import java.util.Optional;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolver for converting Bedrock entities between Chunker and NBT.
 */
public class BedrockEntityResolver extends EntityResolver<BedrockResolvers, CompoundTag> {
    // The IDs of entities which have been read, as an entity can be incorrectly listed by more than one chunk
    private final Map<Long, String> readEntities = new ConcurrentHashMap<>();
    private final BedrockEntityTypeIDResolver entityTypeIDResolver;

    /**
     * Create a new bedrock entity resolver.
     *
     * @param version   the bedrock version.
     * @param resolvers the resolvers to use.
     */
    public BedrockEntityResolver(Version version, BedrockResolvers resolvers) {
        super(version, resolvers, resolvers.converter().shouldAllowNBTCopying());
        entityTypeIDResolver = new BedrockEntityTypeIDResolver(version);
    }

    @Override
    protected void registerTypeHandlers(Version version) {
        // Handlers which write/read abstract types which others use
        register(new BedrockEntityHandler());
        register(new BedrockHangingEntityHandler());
        register(new BedrockVanillaEntityHandler());

        // Entities with dedicated handlers
        register(new BedrockPaintingEntityHandler());
        register(new BedrockItemFrameEntityHandler());
        register(new EmptyEntityHandler<>(ChunkerVanillaEntityType.GLOW_ITEM_FRAME, GlowItemFrameEntity.class, () -> {
            throw new IllegalArgumentException("Glow item frames cannot be read from Bedrock.");
        }));

        if (version.isGreaterThanOrEqual(1, 26, 40)) {
            register(new BedrockCushionEntityHandler());
        }
    }

    @Override
    protected CompoundTag constructDataType(ChunkerEntityType type) {
        Optional<String> key = resolvers.entityTypeResolver().from(type);
        if (key.isEmpty()) return null; // Can't write the type

        // Create a new compoundTag with the ID
        CompoundTag compoundTag = new CompoundTag(4);
        compoundTag.put("identifier", key.get());
        return compoundTag;
    }

    @Override
    public Optional<ChunkerEntityType> getKey(CompoundTag input) {
        Optional<String> identifier = input.getOptionalValue("identifier", String.class);
        if (identifier.isPresent()) return identifier.flatMap(resolvers.entityTypeResolver()::to);

        // Old versions used a number, where the higher bits are the category of the entity
        return input.get("id") instanceof IntTag id ? entityTypeIDResolver.to(id.getValue() & 0xFF) : Optional.empty();
    }

    @Override
    public Optional<Entity> to(CompoundTag input) {
        // Entities with dedicated handlers or which are being preserved take priority
        Optional<Entity> result = super.to(input);
        if (result.isPresent()) return result;

        // Use the generic entity if it's supported
        VanillaEntity entity = getKey(input).map(type -> BedrockVanillaEntityHandler.create(type, input)).orElse(null);
        if (entity == null) return Optional.empty();
        getFromClassTypeHandler(Entity.class).orElseThrow().read(resolvers, input, entity);
        getFromClassTypeHandler(VanillaEntity.class).orElseThrow().read(resolvers, input, entity);
        return Optional.of(entity);
    }

    @Override
    public Optional<CompoundTag> from(Entity input) {
        if (input instanceof VanillaEntity) return Optional.empty(); // Writing isn't supported
        return super.from(input);
    }

    @Override
    public <T extends Entity> boolean shouldRemoveBeforeProcess(ChunkerColumn column, T entity) {
        if (entity instanceof VanillaEntity vanillaEntity) {
            // Fence leashes are stored on the entity which is leashed
            if (vanillaEntity.getEntityType() == ChunkerVanillaEntityType.LEASH_KNOT) return true;
            if (vanillaEntity.getUniqueId() != null && isDuplicate(vanillaEntity)) return true;
        }
        return super.shouldRemoveBeforeProcess(column, entity);
    }

    /**
     * Check if an entity has already been read, unrelated entities which share an ID are given a new one.
     *
     * @param entity the entity to check.
     * @return true if the entity is a copy of one which has already been read.
     */
    private boolean isDuplicate(VanillaEntity entity) {
        String signature = entity.getEntityType() + " " + entity.getPositionX() + " " + entity.getPositionY() + " " + entity.getPositionZ();
        while (true) {
            String existing = readEntities.putIfAbsent(entity.getUniqueId(), signature);
            if (existing == null) return false;
            if (existing.equals(signature)) return true;
            entity.setUniqueId(entity.getUniqueId() * 31 + signature.hashCode());
        }
    }

    @Override
    public <T extends Entity> T updateBeforeProcess(ChunkerColumn column, T entity) {
        // Java stores the position of the fence rather than using a separate entity
        if (entity instanceof VanillaEntity leashed && leashed.getLeashHolderId() != null) {
            for (Entity other : column.getEntities()) {
                if (other instanceof VanillaEntity knot && knot.getEntityType() == ChunkerVanillaEntityType.LEASH_KNOT
                        && leashed.getLeashHolderId().equals(knot.getUniqueId())) {
                    leashed.setLeashPosition(new VanillaEntity.BlockPosition(
                            (int) Math.floor(knot.getPositionX()),
                            (int) Math.floor(knot.getPositionY()),
                            (int) Math.floor(knot.getPositionZ())
                    ));
                    break;
                }
            }
        }
        return super.updateBeforeProcess(column, entity);
    }
}
