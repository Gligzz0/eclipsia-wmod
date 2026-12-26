package com.eclipsia.registry;

import com.eclipsia.Eclipsia;
import com.eclipsia.item.AstrolabeItem;
import com.eclipsia.item.ModFoodItem;
import com.eclipsia.item.SigilItem;
import com.eclipsia.item.StolenSunItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;

public class ModItems {
	/** Todos os itens registrados, na ordem de registro (usado pela aba criativa). */
	private static final List<Item> ALL = new ArrayList<>();

	public static final TagKey<Item> LUNARITE_REPAIR = TagKey.create(Registries.ITEM, Eclipsia.id("lunarite_repair"));

	public static final ToolMaterial LUNARITE_TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 9.0F, 3.5F, 18, LUNARITE_REPAIR);

	public static final ResourceKey<EquipmentAsset> LUNARITE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Eclipsia.id("lunarite"));

	public static final ArmorMaterial LUNARITE_ARMOR = new ArmorMaterial(
		38, armorDefense(), 20, SoundEvents.ARMOR_EQUIP_DIAMOND, 3.0F, 0.1F, LUNARITE_REPAIR, LUNARITE_ASSET
	);

	private static Map<ArmorType, Integer> armorDefense() {
		Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
		map.put(ArmorType.BOOTS, 3);
		map.put(ArmorType.LEGGINGS, 6);
		map.put(ArmorType.CHESTPLATE, 8);
		map.put(ArmorType.HELMET, 3);
		map.put(ArmorType.BODY, 11);
		return map;
	}

	// ----- Materiais -----
	public static final Item LUNARITE_SHARD = register("lunarite_shard", Item::new);
	public static final Item MOON_TEAR = register("moon_tear", Item::new);
	public static final Item UMBRAL_THREAD = register("umbral_thread", Item::new);
	public static final Item BEETLE_SHELL = register("beetle_shell", Item::new);
	public static final Item BLACK_SUN_CORE = register(
		"black_sun_core", p -> new Item(p.rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))
	);

	// ----- Ferramentas e armas -----
	public static final Item LUNARITE_SWORD = register("lunarite_sword", p -> new Item(p.sword(LUNARITE_TOOLS, 3.0F, -2.4F)));
	public static final Item LUNARITE_PICKAXE = register("lunarite_pickaxe", p -> new Item(p.pickaxe(LUNARITE_TOOLS, 1.0F, -2.8F)));
	public static final Item UMBRAL_SCYTHE = register(
		"umbral_scythe",
		p -> new Item(
			p.sword(LUNARITE_TOOLS, 5.0F, -2.8F)
				.rarity(Rarity.RARE)
				.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.eclipsia.umbral_scythe.lore"))))
		)
	);

	// ----- Armadura -----
	public static final Item LUNARITE_HELMET = register("lunarite_helmet", p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.HELMET)));
	public static final Item LUNARITE_CHESTPLATE = register("lunarite_chestplate", p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.CHESTPLATE)));
	public static final Item LUNARITE_LEGGINGS = register("lunarite_leggings", p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.LEGGINGS)));
	public static final Item LUNARITE_BOOTS = register("lunarite_boots", p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.BOOTS)));

	// ----- Comidas -----
	public static final Item MOON_CAKE = register(
		"moon_cake",
		p -> new ModFoodItem(
			p.food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).alwaysEdible().build()),
			new MobEffectInstance(MobEffects.NIGHT_VISION, 1800, 0),
			new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0)
		)
	);
	public static final Item UMBRAL_JERKY = register(
		"umbral_jerky",
		p -> new ModFoodItem(
			p.food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.0F).build()),
			new MobEffectInstance(MobEffects.STRENGTH, 600, 0),
			new MobEffectInstance(MobEffects.DARKNESS, 80, 0)
		)
	);
	public static final Item JELLY_CANDY = register(
		"jelly_candy",
		p -> new ModFoodItem(
			p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).alwaysEdible().build()),
			new MobEffectInstance(MobEffects.LEVITATION, 60, 0),
			new MobEffectInstance(MobEffects.REGENERATION, 160, 1)
		)
	);

	// ----- Itens especiais -----
	public static final Item ECLIPSE_ASTROLABE = register("eclipse_astrolabe", p -> new AstrolabeItem(p.stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final Item BLACK_SUN_SIGIL = register(
		"black_sun_sigil", p -> new SigilItem(p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))
	);
	public static final Item STOLEN_SUN = register(
		"stolen_sun",
		p -> new StolenSunItem(
			p.stacksTo(1)
				.rarity(Rarity.EPIC)
				.fireResistant()
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
				.component(
					DataComponents.LORE,
					new ItemLore(List.of(Component.translatable("item.eclipsia.stolen_sun.lore1"), Component.translatable("item.eclipsia.stolen_sun.lore2")))
				)
		)
	);

	// ----- Ovos de spawn -----
	public static final Item LUNAR_JELLY_SPAWN_EGG = register("lunar_jelly_spawn_egg", p -> new SpawnEggItem(p.spawns(ModEntities.LUNAR_JELLY)));
	public static final Item SHADOW_STALKER_SPAWN_EGG = register("shadow_stalker_spawn_egg", p -> new SpawnEggItem(p.spawns(ModEntities.SHADOW_STALKER)));
	public static final Item SHELL_BEETLE_SPAWN_EGG = register("shell_beetle_spawn_egg", p -> new SpawnEggItem(p.spawns(ModEntities.SHELL_BEETLE)));
	public static final Item BLACK_SUN_SPAWN_EGG = register("black_sun_spawn_egg", p -> new SpawnEggItem(p.spawns(ModEntities.BLACK_SUN)));

	// ----- Itens de bloco -----
	public static final Item UMBRAL_STONE = registerBlockItem("umbral_stone", ModBlocks.UMBRAL_STONE);
	public static final Item UMBRAL_BRICKS = registerBlockItem("umbral_bricks", ModBlocks.UMBRAL_BRICKS);
	public static final Item LUNAR_STONE = registerBlockItem("lunar_stone", ModBlocks.LUNAR_STONE);
	public static final Item LUNARITE_ORE = registerBlockItem("lunarite_ore", ModBlocks.LUNARITE_ORE);
	public static final Item LUNARITE_BLOCK = registerBlockItem("lunarite_block", ModBlocks.LUNARITE_BLOCK);
	public static final Item MOON_LANTERN = registerBlockItem("moon_lantern", ModBlocks.MOON_LANTERN);

	public static List<Item> all() {
		return ALL;
	}

	/** Equivalente ao DeferredRegister.Items#registerItem do NeoForge (define o id antes de construir o item). */
	private static Item register(String name, Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Eclipsia.id(name));
		Item item = factory.apply(new Item.Properties().setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		ALL.add(item);
		return item;
	}

	/** Equivalente ao DeferredRegister.Items#registerSimpleBlockItem do NeoForge. */
	private static Item registerBlockItem(String name, Block block) {
		return register(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()));
	}

	/** Força o carregamento da classe (e, portanto, o registro dos itens). */
	public static void init() {
	}
}
