package com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.legacy;

import com.hivemc.chunker.conversion.encoding.base.Converter;
import com.hivemc.chunker.conversion.encoding.base.Version;
import com.hivemc.chunker.conversion.intermediate.column.chunk.identifier.ChunkerBlockIdentifier;
import com.hivemc.chunker.mapping.identifier.Identifier;

import java.util.*;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Reader for blocks from early versions of Bedrock (before 1.2.13) which use a number and a data value. The numbers
 * don't always match the ones used by Java or by items.
 */
public class BedrockNumericBlockResolver {
    /**
     * The last version with blocks using data values, the names used for each ID are from this version.
     */
    private static final Version NAME_VERSION = new Version(1, 12, 0);
    private static final Map<Integer, String> NAMES = new HashMap<>();

    static {
        // Blocks which no longer exist (such as the nether reactor) are either missing or use the nearest block
        NAMES.put(0, "minecraft:air");
        NAMES.put(1, "minecraft:stone");
        NAMES.put(2, "minecraft:grass");
        NAMES.put(3, "minecraft:dirt");
        NAMES.put(4, "minecraft:cobblestone");
        NAMES.put(5, "minecraft:planks");
        NAMES.put(6, "minecraft:sapling");
        NAMES.put(7, "minecraft:bedrock");
        NAMES.put(8, "minecraft:flowing_water");
        NAMES.put(9, "minecraft:water");
        NAMES.put(10, "minecraft:flowing_lava");
        NAMES.put(11, "minecraft:lava");
        NAMES.put(12, "minecraft:sand");
        NAMES.put(13, "minecraft:gravel");
        NAMES.put(14, "minecraft:gold_ore");
        NAMES.put(15, "minecraft:iron_ore");
        NAMES.put(16, "minecraft:coal_ore");
        NAMES.put(17, "minecraft:log");
        NAMES.put(18, "minecraft:leaves");
        NAMES.put(19, "minecraft:sponge");
        NAMES.put(20, "minecraft:glass");
        NAMES.put(21, "minecraft:lapis_ore");
        NAMES.put(22, "minecraft:lapis_block");
        NAMES.put(23, "minecraft:dispenser");
        NAMES.put(24, "minecraft:sandstone");
        NAMES.put(25, "minecraft:noteblock");
        NAMES.put(26, "minecraft:bed");
        NAMES.put(27, "minecraft:golden_rail");
        NAMES.put(28, "minecraft:detector_rail");
        NAMES.put(29, "minecraft:sticky_piston");
        NAMES.put(30, "minecraft:web");
        NAMES.put(31, "minecraft:tallgrass");
        NAMES.put(32, "minecraft:deadbush");
        NAMES.put(33, "minecraft:piston");
        NAMES.put(34, "minecraft:pistonArmCollision");
        NAMES.put(35, "minecraft:wool");
        NAMES.put(37, "minecraft:yellow_flower");
        NAMES.put(38, "minecraft:red_flower");
        NAMES.put(39, "minecraft:brown_mushroom");
        NAMES.put(40, "minecraft:red_mushroom");
        NAMES.put(41, "minecraft:gold_block");
        NAMES.put(42, "minecraft:iron_block");
        NAMES.put(43, "minecraft:double_stone_slab");
        NAMES.put(44, "minecraft:stone_slab");
        NAMES.put(45, "minecraft:brick_block");
        NAMES.put(46, "minecraft:tnt");
        NAMES.put(47, "minecraft:bookshelf");
        NAMES.put(48, "minecraft:mossy_cobblestone");
        NAMES.put(49, "minecraft:obsidian");
        NAMES.put(50, "minecraft:torch");
        NAMES.put(51, "minecraft:fire");
        NAMES.put(52, "minecraft:mob_spawner");
        NAMES.put(53, "minecraft:oak_stairs");
        NAMES.put(54, "minecraft:chest");
        NAMES.put(55, "minecraft:redstone_wire");
        NAMES.put(56, "minecraft:diamond_ore");
        NAMES.put(57, "minecraft:diamond_block");
        NAMES.put(58, "minecraft:crafting_table");
        NAMES.put(59, "minecraft:wheat");
        NAMES.put(60, "minecraft:farmland");
        NAMES.put(61, "minecraft:furnace");
        NAMES.put(62, "minecraft:lit_furnace");
        NAMES.put(63, "minecraft:standing_sign");
        NAMES.put(64, "minecraft:wooden_door");
        NAMES.put(65, "minecraft:ladder");
        NAMES.put(66, "minecraft:rail");
        NAMES.put(67, "minecraft:stone_stairs");
        NAMES.put(68, "minecraft:wall_sign");
        NAMES.put(69, "minecraft:lever");
        NAMES.put(70, "minecraft:stone_pressure_plate");
        NAMES.put(71, "minecraft:iron_door");
        NAMES.put(72, "minecraft:wooden_pressure_plate");
        NAMES.put(73, "minecraft:redstone_ore");
        NAMES.put(74, "minecraft:lit_redstone_ore");
        NAMES.put(75, "minecraft:unlit_redstone_torch");
        NAMES.put(76, "minecraft:redstone_torch");
        NAMES.put(77, "minecraft:stone_button");
        NAMES.put(78, "minecraft:snow_layer");
        NAMES.put(79, "minecraft:ice");
        NAMES.put(80, "minecraft:snow");
        NAMES.put(81, "minecraft:cactus");
        NAMES.put(82, "minecraft:clay");
        NAMES.put(83, "minecraft:reeds");
        NAMES.put(84, "minecraft:jukebox");
        NAMES.put(85, "minecraft:fence");
        NAMES.put(86, "minecraft:pumpkin");
        NAMES.put(87, "minecraft:netherrack");
        NAMES.put(88, "minecraft:soul_sand");
        NAMES.put(89, "minecraft:glowstone");
        NAMES.put(90, "minecraft:portal");
        NAMES.put(91, "minecraft:lit_pumpkin");
        NAMES.put(92, "minecraft:cake");
        NAMES.put(93, "minecraft:unpowered_repeater");
        NAMES.put(94, "minecraft:powered_repeater");
        NAMES.put(95, "minecraft:invisibleBedrock");
        NAMES.put(96, "minecraft:trapdoor");
        NAMES.put(97, "minecraft:monster_egg");
        NAMES.put(98, "minecraft:stonebrick");
        NAMES.put(99, "minecraft:brown_mushroom_block");
        NAMES.put(100, "minecraft:red_mushroom_block");
        NAMES.put(101, "minecraft:iron_bars");
        NAMES.put(102, "minecraft:glass_pane");
        NAMES.put(103, "minecraft:melon_block");
        NAMES.put(104, "minecraft:pumpkin_stem");
        NAMES.put(105, "minecraft:melon_stem");
        NAMES.put(106, "minecraft:vine");
        NAMES.put(107, "minecraft:fence_gate");
        NAMES.put(108, "minecraft:brick_stairs");
        NAMES.put(109, "minecraft:stone_brick_stairs");
        NAMES.put(110, "minecraft:mycelium");
        NAMES.put(111, "minecraft:waterlily");
        NAMES.put(112, "minecraft:nether_brick");
        NAMES.put(113, "minecraft:nether_brick_fence");
        NAMES.put(114, "minecraft:nether_brick_stairs");
        NAMES.put(115, "minecraft:nether_wart");
        NAMES.put(116, "minecraft:enchanting_table");
        NAMES.put(117, "minecraft:brewing_stand");
        NAMES.put(118, "minecraft:cauldron");
        NAMES.put(119, "minecraft:end_portal");
        NAMES.put(120, "minecraft:end_portal_frame");
        NAMES.put(121, "minecraft:end_stone");
        NAMES.put(122, "minecraft:dragon_egg");
        NAMES.put(123, "minecraft:redstone_lamp");
        NAMES.put(124, "minecraft:lit_redstone_lamp");
        NAMES.put(125, "minecraft:dropper");
        NAMES.put(126, "minecraft:activator_rail");
        NAMES.put(127, "minecraft:cocoa");
        NAMES.put(128, "minecraft:sandstone_stairs");
        NAMES.put(129, "minecraft:emerald_ore");
        NAMES.put(130, "minecraft:ender_chest");
        NAMES.put(131, "minecraft:tripwire_hook");
        NAMES.put(132, "minecraft:tripWire");
        NAMES.put(133, "minecraft:emerald_block");
        NAMES.put(134, "minecraft:spruce_stairs");
        NAMES.put(135, "minecraft:birch_stairs");
        NAMES.put(136, "minecraft:jungle_stairs");
        NAMES.put(137, "minecraft:command_block");
        NAMES.put(138, "minecraft:beacon");
        NAMES.put(139, "minecraft:cobblestone_wall");
        NAMES.put(140, "minecraft:flower_pot");
        NAMES.put(141, "minecraft:carrots");
        NAMES.put(142, "minecraft:potatoes");
        NAMES.put(143, "minecraft:wooden_button");
        NAMES.put(144, "minecraft:skull");
        NAMES.put(145, "minecraft:anvil");
        NAMES.put(146, "minecraft:trapped_chest");
        NAMES.put(147, "minecraft:light_weighted_pressure_plate");
        NAMES.put(148, "minecraft:heavy_weighted_pressure_plate");
        NAMES.put(149, "minecraft:unpowered_comparator");
        NAMES.put(150, "minecraft:powered_comparator");
        NAMES.put(151, "minecraft:daylight_detector");
        NAMES.put(152, "minecraft:redstone_block");
        NAMES.put(153, "minecraft:quartz_ore");
        NAMES.put(154, "minecraft:hopper");
        NAMES.put(155, "minecraft:quartz_block");
        NAMES.put(156, "minecraft:quartz_stairs");
        NAMES.put(157, "minecraft:double_wooden_slab");
        NAMES.put(158, "minecraft:wooden_slab");
        NAMES.put(159, "minecraft:stained_hardened_clay");
        NAMES.put(160, "minecraft:stained_glass_pane");
        NAMES.put(161, "minecraft:leaves2");
        NAMES.put(162, "minecraft:log2");
        NAMES.put(163, "minecraft:acacia_stairs");
        NAMES.put(164, "minecraft:dark_oak_stairs");
        NAMES.put(165, "minecraft:slime");
        NAMES.put(167, "minecraft:iron_trapdoor");
        NAMES.put(168, "minecraft:prismarine");
        NAMES.put(169, "minecraft:seaLantern");
        NAMES.put(170, "minecraft:hay_block");
        NAMES.put(171, "minecraft:carpet");
        NAMES.put(172, "minecraft:hardened_clay");
        NAMES.put(173, "minecraft:coal_block");
        NAMES.put(174, "minecraft:packed_ice");
        NAMES.put(175, "minecraft:double_plant");
        NAMES.put(176, "minecraft:standing_banner");
        NAMES.put(177, "minecraft:wall_banner");
        NAMES.put(178, "minecraft:daylight_detector_inverted");
        NAMES.put(179, "minecraft:red_sandstone");
        NAMES.put(180, "minecraft:red_sandstone_stairs");
        NAMES.put(181, "minecraft:double_stone_slab2");
        NAMES.put(182, "minecraft:stone_slab2");
        NAMES.put(183, "minecraft:spruce_fence_gate");
        NAMES.put(184, "minecraft:birch_fence_gate");
        NAMES.put(185, "minecraft:jungle_fence_gate");
        NAMES.put(186, "minecraft:dark_oak_fence_gate");
        NAMES.put(187, "minecraft:acacia_fence_gate");
        NAMES.put(188, "minecraft:repeating_command_block");
        NAMES.put(189, "minecraft:chain_command_block");
        NAMES.put(193, "minecraft:spruce_door");
        NAMES.put(194, "minecraft:birch_door");
        NAMES.put(195, "minecraft:jungle_door");
        NAMES.put(196, "minecraft:acacia_door");
        NAMES.put(197, "minecraft:dark_oak_door");
        NAMES.put(198, "minecraft:grass_path");
        NAMES.put(199, "minecraft:frame");
        NAMES.put(200, "minecraft:chorus_flower");
        NAMES.put(201, "minecraft:purpur_block");
        NAMES.put(203, "minecraft:purpur_stairs");
        NAMES.put(205, "minecraft:undyed_shulker_box");
        NAMES.put(206, "minecraft:end_bricks");
        NAMES.put(207, "minecraft:frosted_ice");
        NAMES.put(208, "minecraft:end_rod");
        NAMES.put(209, "minecraft:end_gateway");
        NAMES.put(213, "minecraft:magma");
        NAMES.put(214, "minecraft:nether_wart_block");
        NAMES.put(215, "minecraft:red_nether_brick");
        NAMES.put(216, "minecraft:bone_block");
        NAMES.put(218, "minecraft:shulker_box");
        NAMES.put(219, "minecraft:purple_glazed_terracotta");
        NAMES.put(220, "minecraft:white_glazed_terracotta");
        NAMES.put(221, "minecraft:orange_glazed_terracotta");
        NAMES.put(222, "minecraft:magenta_glazed_terracotta");
        NAMES.put(223, "minecraft:light_blue_glazed_terracotta");
        NAMES.put(224, "minecraft:yellow_glazed_terracotta");
        NAMES.put(225, "minecraft:lime_glazed_terracotta");
        NAMES.put(226, "minecraft:pink_glazed_terracotta");
        NAMES.put(227, "minecraft:gray_glazed_terracotta");
        NAMES.put(228, "minecraft:silver_glazed_terracotta");
        NAMES.put(229, "minecraft:cyan_glazed_terracotta");
        NAMES.put(231, "minecraft:blue_glazed_terracotta");
        NAMES.put(232, "minecraft:brown_glazed_terracotta");
        NAMES.put(233, "minecraft:green_glazed_terracotta");
        NAMES.put(234, "minecraft:red_glazed_terracotta");
        NAMES.put(235, "minecraft:black_glazed_terracotta");
        NAMES.put(236, "minecraft:concrete");
        NAMES.put(237, "minecraft:concretePowder");
        NAMES.put(240, "minecraft:chorus_plant");
        NAMES.put(241, "minecraft:stained_glass");
        NAMES.put(243, "minecraft:podzol");
        NAMES.put(244, "minecraft:beetroot");
        NAMES.put(246, "minecraft:obsidian");
        NAMES.put(250, "minecraft:movingBlock");
        NAMES.put(251, "minecraft:observer");
        NAMES.put(252, "minecraft:structure_block");
    }

    private final Converter converter;
    private final BedrockLegacyBlockIdentifierResolver blockResolver;
    // Cache for each combination of block ID (8 bits) and data (4 bits)
    private final AtomicReferenceArray<ChunkerBlockIdentifier> cache = new AtomicReferenceArray<>(256 << 4);

    /**
     * Create a new numeric block resolver.
     *
     * @param converter the converter instance.
     */
    public BedrockNumericBlockResolver(Converter converter) {
        this.converter = converter;
        blockResolver = new BedrockLegacyBlockIdentifierResolver(converter, NAME_VERSION, true, false);
    }

    /**
     * Get all the numeric IDs which have a name.
     *
     * @return an unmodifiable map of the ID to the name.
     */
    public static Map<Integer, String> getNames() {
        return Collections.unmodifiableMap(NAMES);
    }

    /**
     * Read a block, any blocks which can't be read are logged.
     *
     * @param id   the block ID (0-255).
     * @param data the data value (0-15).
     * @return the block or air if the ID isn't known.
     */
    public ChunkerBlockIdentifier to(int id, int data) {
        int index = (id & 0xFF) << 4 | (data & 0xF);
        ChunkerBlockIdentifier result = cache.get(index);
        if (result == null) {
            result = resolve(id & 0xFF, data & 0xF);
            cache.set(index, result);
        }
        return result;
    }

    private ChunkerBlockIdentifier resolve(int id, int data) {
        String name = NAMES.get(id);
        if (id == 0) return ChunkerBlockIdentifier.AIR;
        if (name != null) {
            Optional<ChunkerBlockIdentifier> result = blockResolver.to(Identifier.fromData(name, OptionalInt.of(data)));
            if (result.isPresent()) return result.get();
        }

        // Fallback to the default variant if it's not valid
        converter.logMissingMapping(Converter.MissingMappingType.BLOCK, (name == null ? id : name) + "[data=" + data + "]");
        if (name == null || data == 0) return ChunkerBlockIdentifier.AIR;
        return to(id, 0);
    }
}
