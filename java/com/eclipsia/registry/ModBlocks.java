package com.eclipsia.registry;

import com.eclipsia.Eclipsia;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
	public static final Block UMBRAL_STONE = register(
		"umbral_stone", p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.5F, 7.0F).requiresCorrectToolForDrops()
	);
	public static final Block UMBRAL_BRICKS = register(
		"umbral_bricks", p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.5F, 7.0F).requiresCorrectToolForDrops()
	);
	public static final Block LUNAR_STONE = register(
		"lunar_stone", p -> p.mapColor(MapColor.SNOW).strength(2.0F, 6.0F).requiresCorrectToolForDrops()
	);
	public static final Block LUNARITE_ORE = register(
		"lunarite_ore", p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 4.0F).requiresCorrectToolForDrops().lightLevel(s -> 4)
	);
	public static final Block LUNARITE_BLOCK = register(
		"lunarite_block", p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0F, 8.0F).requiresCorrectToolForDrops().lightLevel(s -> 7)
	);
	public static final Block MOON_LANTERN = register(
		"moon_lantern", p -> p.mapColor(MapColor.SNOW).strength(1.0F, 1.0F).lightLevel(s -> 15)
	);

	/** Equivalente ao DeferredRegister#registerSimpleBlock do NeoForge. */
	private static Block register(String name, UnaryOperator<BlockBehaviour.Properties> properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Eclipsia.id(name));
		Block block = new Block(properties.apply(BlockBehaviour.Properties.of().setId(key)));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	/** Força o carregamento da classe (e, portanto, o registro dos blocos). */
	public static void init() {
	}
}
