package com.eclipsia.registry;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.LunarJelly;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.entity.ShellBeetle;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

public class ModEntities {
	public static final EntityType<LunarJelly> LUNAR_JELLY = register(
		"lunar_jelly",
		EntityType.Builder.of(LunarJelly::new, MobCategory.MONSTER).sized(1.0F, 1.0F).clientTrackingRange(8)
	);
	public static final EntityType<ShadowStalker> SHADOW_STALKER = register(
		"shadow_stalker",
		EntityType.Builder.of(ShadowStalker::new, MobCategory.MONSTER).sized(0.6F, 2.2F).clientTrackingRange(10)
	);
	public static final EntityType<ShellBeetle> SHELL_BEETLE = register(
		"shell_beetle",
		EntityType.Builder.of(ShellBeetle::new, MobCategory.MONSTER).sized(1.5F, 1.1F).clientTrackingRange(8)
	);
	public static final EntityType<BlackSun> BLACK_SUN = register(
		"black_sun",
		EntityType.Builder.of(BlackSun::new, MobCategory.MONSTER).sized(3.0F, 3.0F).fireImmune().clientTrackingRange(16)
	);

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Eclipsia.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	/** Atributos padrão e regras de spawn (antes: EntityAttributeCreationEvent e RegisterSpawnPlacementsEvent). */
	public static void registerAttributesAndSpawns() {
		FabricDefaultAttributeRegistry.register(LUNAR_JELLY, LunarJelly.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADOW_STALKER, ShadowStalker.createAttributes());
		FabricDefaultAttributeRegistry.register(SHELL_BEETLE, ShellBeetle.createAttributes());
		FabricDefaultAttributeRegistry.register(BLACK_SUN, BlackSun.createAttributes());

		spawn(LUNAR_JELLY, SpawnPlacementTypes.NO_RESTRICTIONS);
		spawn(SHADOW_STALKER, SpawnPlacementTypes.ON_GROUND);
		spawn(SHELL_BEETLE, SpawnPlacementTypes.ON_GROUND);
	}

	private static <T extends Monster> void spawn(EntityType<T> type, SpawnPlacementType placement) {
		// SpawnPlacements#register é aberto pelo access widener do fabric-object-builder-api.
		SpawnPlacements.register(type, placement, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules);
	}

	/** Força o carregamento da classe (e, portanto, o registro das entidades). */
	public static void init() {
	}
}
