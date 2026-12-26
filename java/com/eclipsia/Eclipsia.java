package com.eclipsia;

import com.eclipsia.events.ModEvents;
import com.eclipsia.registry.ModBlocks;
import com.eclipsia.registry.ModEntities;
import com.eclipsia.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Eclipsia implements ModInitializer {
	public static final String MODID = "eclipsia";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	public static final ResourceKey<Level> ECLIPSE = ResourceKey.create(Registries.DIMENSION, id("eclipse"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	@Override
	public void onInitialize() {
		// A ordem importa: itens (ovos de spawn e itens de bloco) dependem de entidades e blocos.
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();

		Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			id("eclipsia"),
			FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.eclipsia"))
				.icon(() -> ModItems.ECLIPSE_ASTROLABE.getDefaultInstance())
				.displayItems((params, output) -> ModItems.all().forEach(output::accept))
				.build()
		);

		ModEntities.registerAttributesAndSpawns();
		ModEvents.register();

		LOGGER.info("Eclipsia carregado (Fabric).");
	}

	/** Executa um comando como o servidor, no nível indicado, sem mostrar a saída. */
	public static void run(ServerLevel level, String command) {
		MinecraftServer server = level.getServer();
		CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withLevel(level);
		server.getCommands().performPrefixedCommand(source, command);
	}
}
