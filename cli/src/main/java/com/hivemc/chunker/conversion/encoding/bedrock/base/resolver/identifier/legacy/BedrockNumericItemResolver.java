package com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.legacy;

import com.hivemc.chunker.conversion.encoding.base.Converter;
import com.hivemc.chunker.conversion.encoding.base.Version;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.entity.BedrockEntityTypeIDResolver;
import com.hivemc.chunker.conversion.encoding.bedrock.base.resolver.identifier.BedrockItemIdentifierResolver;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemProperty;
import com.hivemc.chunker.conversion.intermediate.column.chunk.itemstack.ChunkerItemStack;
import com.hivemc.chunker.mapping.identifier.Identifier;
import com.hivemc.chunker.nbt.tags.collection.CompoundTag;
import com.hivemc.chunker.nbt.tags.primitive.ShortTag;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Reader for items from early versions of Bedrock which use a number as the identifier. These can still be present in
 * worlds using newer versions, as chunks are only updated by the game when they're loaded.
 * <p>
 * The numbers don't always match the ones used by Java, so the two can't be shared.
 */
public class BedrockNumericItemResolver {
    /**
     * The last version with items using data values, the names used for each ID are from this version.
     */
    private static final Version NAME_VERSION = new Version(1, 12, 0);
    /**
     * Items which used the data value for the damage which has been taken.
     */
    private static final Pattern DAMAGEABLE = Pattern.compile(
            "minecraft:(.+_(sword|shovel|pickaxe|axe|hoe|helmet|chestplate|leggings|boots)"
                    + "|bow|fishing_rod|shears|flint_and_steel|carrotonastick|elytra|trident|crossbow|shield)"
    );
    private static final Map<Integer, String> NAMES = new HashMap<>();

    static {
        NAMES.put(-213, "minecraft:composter");
        NAMES.put(-212, "minecraft:wood");
        NAMES.put(-208, "minecraft:lantern");
        NAMES.put(-206, "minecraft:bell");
        NAMES.put(-204, "minecraft:loom");
        NAMES.put(-203, "minecraft:barrel");
        NAMES.put(-202, "minecraft:smithing_table");
        NAMES.put(-201, "minecraft:fletching_table");
        NAMES.put(-200, "minecraft:cartography_table");
        NAMES.put(-198, "minecraft:smoker");
        NAMES.put(-197, "minecraft:stonecutter_block");
        NAMES.put(-196, "minecraft:blast_furnace");
        NAMES.put(-195, "minecraft:grindstone");
        NAMES.put(-194, "minecraft:lectern");
        NAMES.put(-185, "minecraft:smooth_quartz_stairs");
        NAMES.put(-184, "minecraft:red_nether_brick_stairs");
        NAMES.put(-183, "minecraft:smooth_stone");
        NAMES.put(-180, "minecraft:normal_stone_stairs");
        NAMES.put(-179, "minecraft:mossy_cobblestone_stairs");
        NAMES.put(-178, "minecraft:end_brick_stairs");
        NAMES.put(-177, "minecraft:smooth_sandstone_stairs");
        NAMES.put(-176, "minecraft:smooth_red_sandstone_stairs");
        NAMES.put(-175, "minecraft:mossy_stone_brick_stairs");
        NAMES.put(-174, "minecraft:polished_andesite_stairs");
        NAMES.put(-173, "minecraft:polished_diorite_stairs");
        NAMES.put(-172, "minecraft:polished_granite_stairs");
        NAMES.put(-171, "minecraft:andesite_stairs");
        NAMES.put(-170, "minecraft:diorite_stairs");
        NAMES.put(-169, "minecraft:granite_stairs");
        NAMES.put(-166, "minecraft:stone_slab4");
        NAMES.put(-165, "minecraft:scaffolding");
        NAMES.put(-163, "minecraft:bamboo");
        NAMES.put(-162, "minecraft:stone_slab3");
        NAMES.put(-161, "minecraft:barrier");
        NAMES.put(-159, "minecraft:turtle_egg");
        NAMES.put(-158, "minecraft:air");
        NAMES.put(-157, "minecraft:conduit");
        NAMES.put(-156, "minecraft:sea_pickle");
        NAMES.put(-155, "minecraft:carved_pumpkin");
        NAMES.put(-154, "minecraft:spruce_pressure_plate");
        NAMES.put(-153, "minecraft:jungle_pressure_plate");
        NAMES.put(-152, "minecraft:dark_oak_pressure_plate");
        NAMES.put(-151, "minecraft:birch_pressure_plate");
        NAMES.put(-150, "minecraft:acacia_pressure_plate");
        NAMES.put(-149, "minecraft:spruce_trapdoor");
        NAMES.put(-148, "minecraft:jungle_trapdoor");
        NAMES.put(-147, "minecraft:dark_oak_trapdoor");
        NAMES.put(-146, "minecraft:birch_trapdoor");
        NAMES.put(-145, "minecraft:acacia_trapdoor");
        NAMES.put(-144, "minecraft:spruce_button");
        NAMES.put(-143, "minecraft:jungle_button");
        NAMES.put(-142, "minecraft:dark_oak_button");
        NAMES.put(-141, "minecraft:birch_button");
        NAMES.put(-140, "minecraft:acacia_button");
        NAMES.put(-139, "minecraft:dried_kelp_block");
        NAMES.put(-134, "minecraft:coral_fan_dead");
        NAMES.put(-133, "minecraft:coral_fan");
        NAMES.put(-132, "minecraft:coral_block");
        NAMES.put(-131, "minecraft:coral");
        NAMES.put(-130, "minecraft:seagrass");
        NAMES.put(-11, "minecraft:blue_ice");
        NAMES.put(-10, "minecraft:stripped_oak_log");
        NAMES.put(-9, "minecraft:stripped_dark_oak_log");
        NAMES.put(-8, "minecraft:stripped_acacia_log");
        NAMES.put(-7, "minecraft:stripped_jungle_log");
        NAMES.put(-6, "minecraft:stripped_birch_log");
        NAMES.put(-5, "minecraft:stripped_spruce_log");
        NAMES.put(-4, "minecraft:prismarine_bricks_stairs");
        NAMES.put(-3, "minecraft:dark_prismarine_stairs");
        NAMES.put(-2, "minecraft:prismarine_stairs");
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
        NAMES.put(55, "minecraft:redstone");
        NAMES.put(56, "minecraft:diamond_ore");
        NAMES.put(57, "minecraft:diamond_block");
        NAMES.put(58, "minecraft:crafting_table");
        NAMES.put(59, "minecraft:wheat_seeds");
        NAMES.put(60, "minecraft:farmland");
        NAMES.put(61, "minecraft:furnace");
        NAMES.put(62, "minecraft:lit_furnace");
        NAMES.put(63, "minecraft:sign");
        NAMES.put(64, "minecraft:wooden_door");
        NAMES.put(65, "minecraft:ladder");
        NAMES.put(66, "minecraft:rail");
        NAMES.put(67, "minecraft:stone_stairs");
        NAMES.put(68, "minecraft:sign");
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
        NAMES.put(93, "minecraft:repeater");
        NAMES.put(94, "minecraft:repeater");
        NAMES.put(95, "minecraft:invisibleBedrock");
        NAMES.put(96, "minecraft:trapdoor");
        NAMES.put(97, "minecraft:monster_egg");
        NAMES.put(98, "minecraft:stonebrick");
        NAMES.put(99, "minecraft:brown_mushroom_block");
        NAMES.put(100, "minecraft:red_mushroom_block");
        NAMES.put(101, "minecraft:iron_bars");
        NAMES.put(102, "minecraft:glass_pane");
        NAMES.put(103, "minecraft:melon_block");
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
        NAMES.put(120, "minecraft:end_portal_frame");
        NAMES.put(121, "minecraft:end_stone");
        NAMES.put(122, "minecraft:dragon_egg");
        NAMES.put(123, "minecraft:redstone_lamp");
        NAMES.put(124, "minecraft:lit_redstone_lamp");
        NAMES.put(125, "minecraft:dropper");
        NAMES.put(126, "minecraft:activator_rail");
        NAMES.put(128, "minecraft:sandstone_stairs");
        NAMES.put(129, "minecraft:emerald_ore");
        NAMES.put(130, "minecraft:ender_chest");
        NAMES.put(131, "minecraft:tripwire_hook");
        NAMES.put(133, "minecraft:emerald_block");
        NAMES.put(134, "minecraft:spruce_stairs");
        NAMES.put(135, "minecraft:birch_stairs");
        NAMES.put(136, "minecraft:jungle_stairs");
        NAMES.put(137, "minecraft:command_block");
        NAMES.put(138, "minecraft:beacon");
        NAMES.put(139, "minecraft:cobblestone_wall");
        NAMES.put(140, "minecraft:flower_pot");
        NAMES.put(141, "minecraft:carrot");
        NAMES.put(142, "minecraft:potato");
        NAMES.put(143, "minecraft:wooden_button");
        NAMES.put(144, "minecraft:skull");
        NAMES.put(145, "minecraft:anvil");
        NAMES.put(146, "minecraft:trapped_chest");
        NAMES.put(147, "minecraft:light_weighted_pressure_plate");
        NAMES.put(148, "minecraft:heavy_weighted_pressure_plate");
        NAMES.put(149, "minecraft:comparator");
        NAMES.put(150, "minecraft:comparator");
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
        NAMES.put(178, "minecraft:daylight_detector");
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
        NAMES.put(245, "minecraft:stonecutter_block");
        NAMES.put(251, "minecraft:observer");
        NAMES.put(252, "minecraft:structure_block");
        NAMES.put(256, "minecraft:iron_shovel");
        NAMES.put(257, "minecraft:iron_pickaxe");
        NAMES.put(258, "minecraft:iron_axe");
        NAMES.put(259, "minecraft:flint_and_steel");
        NAMES.put(260, "minecraft:apple");
        NAMES.put(261, "minecraft:bow");
        NAMES.put(262, "minecraft:arrow");
        NAMES.put(263, "minecraft:coal");
        NAMES.put(264, "minecraft:diamond");
        NAMES.put(265, "minecraft:iron_ingot");
        NAMES.put(266, "minecraft:gold_ingot");
        NAMES.put(267, "minecraft:iron_sword");
        NAMES.put(268, "minecraft:wooden_sword");
        NAMES.put(269, "minecraft:wooden_shovel");
        NAMES.put(270, "minecraft:wooden_pickaxe");
        NAMES.put(271, "minecraft:wooden_axe");
        NAMES.put(272, "minecraft:stone_sword");
        NAMES.put(273, "minecraft:stone_shovel");
        NAMES.put(274, "minecraft:stone_pickaxe");
        NAMES.put(275, "minecraft:stone_axe");
        NAMES.put(276, "minecraft:diamond_sword");
        NAMES.put(277, "minecraft:diamond_shovel");
        NAMES.put(278, "minecraft:diamond_pickaxe");
        NAMES.put(279, "minecraft:diamond_axe");
        NAMES.put(280, "minecraft:stick");
        NAMES.put(281, "minecraft:bowl");
        NAMES.put(282, "minecraft:mushroom_stew");
        NAMES.put(283, "minecraft:golden_sword");
        NAMES.put(284, "minecraft:golden_shovel");
        NAMES.put(285, "minecraft:golden_pickaxe");
        NAMES.put(286, "minecraft:golden_axe");
        NAMES.put(287, "minecraft:string");
        NAMES.put(288, "minecraft:feather");
        NAMES.put(289, "minecraft:gunpowder");
        NAMES.put(290, "minecraft:wooden_hoe");
        NAMES.put(291, "minecraft:stone_hoe");
        NAMES.put(292, "minecraft:iron_hoe");
        NAMES.put(293, "minecraft:diamond_hoe");
        NAMES.put(294, "minecraft:golden_hoe");
        NAMES.put(295, "minecraft:wheat_seeds");
        NAMES.put(296, "minecraft:wheat");
        NAMES.put(297, "minecraft:bread");
        NAMES.put(298, "minecraft:leather_helmet");
        NAMES.put(299, "minecraft:leather_chestplate");
        NAMES.put(300, "minecraft:leather_leggings");
        NAMES.put(301, "minecraft:leather_boots");
        NAMES.put(302, "minecraft:chainmail_helmet");
        NAMES.put(303, "minecraft:chainmail_chestplate");
        NAMES.put(304, "minecraft:chainmail_leggings");
        NAMES.put(305, "minecraft:chainmail_boots");
        NAMES.put(306, "minecraft:iron_helmet");
        NAMES.put(307, "minecraft:iron_chestplate");
        NAMES.put(308, "minecraft:iron_leggings");
        NAMES.put(309, "minecraft:iron_boots");
        NAMES.put(310, "minecraft:diamond_helmet");
        NAMES.put(311, "minecraft:diamond_chestplate");
        NAMES.put(312, "minecraft:diamond_leggings");
        NAMES.put(313, "minecraft:diamond_boots");
        NAMES.put(314, "minecraft:golden_helmet");
        NAMES.put(315, "minecraft:golden_chestplate");
        NAMES.put(316, "minecraft:golden_leggings");
        NAMES.put(317, "minecraft:golden_boots");
        NAMES.put(318, "minecraft:flint");
        NAMES.put(319, "minecraft:porkchop");
        NAMES.put(320, "minecraft:cooked_porkchop");
        NAMES.put(321, "minecraft:painting");
        NAMES.put(322, "minecraft:golden_apple");
        NAMES.put(323, "minecraft:sign");
        NAMES.put(324, "minecraft:wooden_door");
        NAMES.put(325, "minecraft:bucket");
        NAMES.put(328, "minecraft:minecart");
        NAMES.put(329, "minecraft:saddle");
        NAMES.put(330, "minecraft:iron_door");
        NAMES.put(331, "minecraft:redstone");
        NAMES.put(332, "minecraft:snowball");
        NAMES.put(333, "minecraft:boat");
        NAMES.put(334, "minecraft:leather");
        NAMES.put(335, "minecraft:kelp");
        NAMES.put(336, "minecraft:brick");
        NAMES.put(337, "minecraft:clay_ball");
        NAMES.put(338, "minecraft:reeds");
        NAMES.put(339, "minecraft:paper");
        NAMES.put(340, "minecraft:book");
        NAMES.put(341, "minecraft:slime_ball");
        NAMES.put(342, "minecraft:chest_minecart");
        NAMES.put(344, "minecraft:egg");
        NAMES.put(345, "minecraft:compass");
        NAMES.put(346, "minecraft:fishing_rod");
        NAMES.put(347, "minecraft:clock");
        NAMES.put(348, "minecraft:glowstone_dust");
        NAMES.put(349, "minecraft:fish");
        NAMES.put(350, "minecraft:cooked_fish");
        NAMES.put(351, "minecraft:dye");
        NAMES.put(352, "minecraft:bone");
        NAMES.put(353, "minecraft:sugar");
        NAMES.put(354, "minecraft:cake");
        NAMES.put(355, "minecraft:bed");
        NAMES.put(356, "minecraft:repeater");
        NAMES.put(357, "minecraft:cookie");
        NAMES.put(358, "minecraft:map");
        NAMES.put(359, "minecraft:shears");
        NAMES.put(360, "minecraft:melon");
        NAMES.put(361, "minecraft:pumpkin_seeds");
        NAMES.put(362, "minecraft:melon_seeds");
        NAMES.put(363, "minecraft:beef");
        NAMES.put(364, "minecraft:cooked_beef");
        NAMES.put(365, "minecraft:chicken");
        NAMES.put(366, "minecraft:cooked_chicken");
        NAMES.put(367, "minecraft:rotten_flesh");
        NAMES.put(368, "minecraft:ender_pearl");
        NAMES.put(369, "minecraft:blaze_rod");
        NAMES.put(370, "minecraft:ghast_tear");
        NAMES.put(371, "minecraft:gold_nugget");
        NAMES.put(372, "minecraft:nether_wart");
        NAMES.put(373, "minecraft:potion");
        NAMES.put(374, "minecraft:glass_bottle");
        NAMES.put(375, "minecraft:spider_eye");
        NAMES.put(376, "minecraft:fermented_spider_eye");
        NAMES.put(377, "minecraft:blaze_powder");
        NAMES.put(378, "minecraft:magma_cream");
        NAMES.put(379, "minecraft:brewing_stand");
        NAMES.put(380, "minecraft:cauldron");
        NAMES.put(381, "minecraft:ender_eye");
        NAMES.put(382, "minecraft:speckled_melon");
        NAMES.put(383, "minecraft:spawn_egg");
        NAMES.put(384, "minecraft:experience_bottle");
        NAMES.put(385, "minecraft:fireball");
        NAMES.put(386, "minecraft:writable_book");
        NAMES.put(387, "minecraft:written_book");
        NAMES.put(388, "minecraft:emerald");
        NAMES.put(389, "minecraft:frame");
        NAMES.put(390, "minecraft:flower_pot");
        NAMES.put(391, "minecraft:carrot");
        NAMES.put(392, "minecraft:potato");
        NAMES.put(393, "minecraft:baked_potato");
        NAMES.put(394, "minecraft:poisonous_potato");
        NAMES.put(395, "minecraft:emptymap");
        NAMES.put(396, "minecraft:golden_carrot");
        NAMES.put(397, "minecraft:skull");
        NAMES.put(398, "minecraft:carrotonastick");
        NAMES.put(399, "minecraft:netherstar");
        NAMES.put(400, "minecraft:pumpkin_pie");
        NAMES.put(401, "minecraft:fireworks");
        NAMES.put(402, "minecraft:fireworkscharge");
        NAMES.put(403, "minecraft:enchanted_book");
        NAMES.put(404, "minecraft:comparator");
        NAMES.put(405, "minecraft:netherbrick");
        NAMES.put(406, "minecraft:quartz");
        NAMES.put(407, "minecraft:tnt_minecart");
        NAMES.put(408, "minecraft:hopper_minecart");
        NAMES.put(409, "minecraft:prismarine_shard");
        NAMES.put(410, "minecraft:hopper");
        NAMES.put(411, "minecraft:rabbit");
        NAMES.put(412, "minecraft:cooked_rabbit");
        NAMES.put(413, "minecraft:rabbit_stew");
        NAMES.put(414, "minecraft:rabbit_foot");
        NAMES.put(415, "minecraft:rabbit_hide");
        NAMES.put(416, "minecraft:horsearmorleather");
        NAMES.put(417, "minecraft:horsearmoriron");
        NAMES.put(418, "minecraft:horsearmorgold");
        NAMES.put(419, "minecraft:horsearmordiamond");
        NAMES.put(420, "minecraft:lead");
        NAMES.put(421, "minecraft:name_tag");
        NAMES.put(422, "minecraft:prismarine_crystals");
        NAMES.put(423, "minecraft:muttonraw");
        NAMES.put(424, "minecraft:muttoncooked");
        NAMES.put(425, "minecraft:armor_stand");
        NAMES.put(426, "minecraft:end_crystal");
        NAMES.put(427, "minecraft:spruce_door");
        NAMES.put(428, "minecraft:birch_door");
        NAMES.put(429, "minecraft:jungle_door");
        NAMES.put(430, "minecraft:acacia_door");
        NAMES.put(431, "minecraft:dark_oak_door");
        NAMES.put(432, "minecraft:chorus_fruit");
        NAMES.put(433, "minecraft:chorus_fruit_popped");
        NAMES.put(434, "minecraft:banner_pattern");
        NAMES.put(437, "minecraft:dragon_breath");
        NAMES.put(438, "minecraft:splash_potion");
        NAMES.put(441, "minecraft:lingering_potion");
        NAMES.put(443, "minecraft:command_block_minecart");
        NAMES.put(444, "minecraft:elytra");
        NAMES.put(445, "minecraft:shulker_shell");
        NAMES.put(446, "minecraft:banner");
        NAMES.put(450, "minecraft:totem");
        NAMES.put(452, "minecraft:iron_nugget");
        NAMES.put(455, "minecraft:trident");
        NAMES.put(457, "minecraft:beetroot");
        NAMES.put(458, "minecraft:beetroot_seeds");
        NAMES.put(459, "minecraft:beetroot_soup");
        NAMES.put(460, "minecraft:salmon");
        NAMES.put(461, "minecraft:clownfish");
        NAMES.put(462, "minecraft:pufferfish");
        NAMES.put(463, "minecraft:cooked_salmon");
        NAMES.put(464, "minecraft:dried_kelp");
        NAMES.put(465, "minecraft:nautilus_shell");
        NAMES.put(466, "minecraft:appleenchanted");
        NAMES.put(467, "minecraft:heart_of_the_sea");
        NAMES.put(468, "minecraft:turtle_shell_piece");
        NAMES.put(469, "minecraft:turtle_helmet");
        NAMES.put(470, "minecraft:phantom_membrane");
        NAMES.put(471, "minecraft:crossbow");
        NAMES.put(472, "minecraft:spruce_sign");
        NAMES.put(473, "minecraft:birch_sign");
        NAMES.put(474, "minecraft:jungle_sign");
        NAMES.put(475, "minecraft:acacia_sign");
        NAMES.put(476, "minecraft:darkoak_sign");
        NAMES.put(477, "minecraft:sweet_berries");
        NAMES.put(500, "minecraft:record_13");
        NAMES.put(501, "minecraft:record_cat");
        NAMES.put(502, "minecraft:record_blocks");
        NAMES.put(503, "minecraft:record_chirp");
        NAMES.put(504, "minecraft:record_far");
        NAMES.put(505, "minecraft:record_mall");
        NAMES.put(506, "minecraft:record_mellohi");
        NAMES.put(507, "minecraft:record_stal");
        NAMES.put(508, "minecraft:record_strad");
        NAMES.put(509, "minecraft:record_ward");
        NAMES.put(510, "minecraft:record_11");
        NAMES.put(511, "minecraft:record_wait");
        NAMES.put(513, "minecraft:shield");
        NAMES.put(720, "minecraft:campfire");
    }

    private final BedrockItemIdentifierResolver itemResolver;
    private final BedrockLegacyBlockIdentifierResolver blockResolver;
    private final BedrockEntityTypeIDResolver entityTypeIDResolver = new BedrockEntityTypeIDResolver(NAME_VERSION);

    /**
     * Create a new numeric item resolver.
     *
     * @param converter the converter instance.
     */
    public BedrockNumericItemResolver(Converter converter) {
        itemResolver = new BedrockItemIdentifierResolver(converter, NAME_VERSION, true);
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
     * Check if an item uses a number as the identifier.
     *
     * @param input the item NBT.
     * @return true if the item can be used with this resolver.
     */
    public static boolean isNumeric(CompoundTag input) {
        return !input.contains("Name") && input.get("id") instanceof ShortTag;
    }

    /**
     * Read the type of an item.
     *
     * @param input the item NBT.
     * @return the item (without any NBT read other than damage) or empty if the ID isn't known.
     */
    public Optional<ChunkerItemStack> to(CompoundTag input) {
        String name = NAMES.get((int) input.getShort("id"));
        if (name == null) return Optional.empty();
        int data = input.getShort("Damage", (short) 0);

        // Damage was moved to the tag in later versions
        if (DAMAGEABLE.matcher(name).matches()) {
            Optional<ChunkerItemStack> result = resolve(name, 0);
            if (data > 0) result.ifPresent(item -> item.put(ChunkerItemProperty.DURABILITY, data));
            return result;
        }

        // Spawn eggs used the numeric ID of the entity
        if (name.equals("minecraft:spawn_egg")) {
            Optional<ChunkerItemStack> result = resolve(name, 0);
            result.ifPresent(item -> entityTypeIDResolver.to(data & 0xFF)
                    .ifPresent(type -> item.put(ChunkerItemProperty.SPAWN_EGG_MOB, type)));
            return result;
        }

        // Fallback to the default variant if it's not valid
        return resolve(name, data).or(() -> data == 0 ? Optional.empty() : resolve(name, 0));
    }

    private Optional<ChunkerItemStack> resolve(String name, int data) {
        Identifier identifier = Identifier.fromData(name, OptionalInt.of(data));
        return itemResolver.to(identifier).or(() -> blockResolver.to(identifier).map(ChunkerItemStack::new));
    }
}
