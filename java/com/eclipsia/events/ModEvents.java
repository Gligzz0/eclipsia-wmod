package com.eclipsia.events;

import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.registry.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * Eventos do mod.
 *
 * <p>No NeoForge isto era feito com {@code @EventBusSubscriber}. No Fabric:
 * <ul>
 *   <li>Atributos e spawn: {@link com.eclipsia.registry.ModEntities#registerAttributesAndSpawns()}</li>
 *   <li>Redução de dano do Sol Negro e do Besouro: sobrescrita de {@code getDamageAfterMagicAbsorb}
 *       nas próprias entidades (equivale ao antigo LivingDamageEvent.Pre)</li>
 *   <li>Efeitos pós-dano, cura da foice e armadura completa: abaixo</li>
 * </ul>
 */
public class ModEvents {
	private ModEvents() {
	}

	public static void register() {
		// LivingDamageEvent.Post -> efeitos aplicados pelo atacante (dano não fatal)
		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, baseDamageTaken, damageTaken, blocked) -> {
			if (blocked) {
				return;
			}
			Entity attacker = source.getEntity();
			if (attacker instanceof ShadowStalker) {
				victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
			} else if (attacker instanceof BlackSun) {
				victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
			} else {
				scytheHeal(attacker);
			}
		});

		// No NeoForge o evento Post também disparava no golpe fatal; o Fabric tem um evento separado.
		ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> scytheHeal(source.getEntity()));

		// PlayerTickEvent.Post -> bônus de armadura completa de Lunarita
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				if (p.tickCount % 40 != 0) {
					continue;
				}
				if (p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LUNARITE_HELMET)
					&& p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LUNARITE_CHESTPLATE)
					&& p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LUNARITE_LEGGINGS)
					&& p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LUNARITE_BOOTS)) {
					p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
					p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
					p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 0, true, false));
				}
			}
		});
	}

	/** A Foice Umbral cura 1,5 de vida (0,75 coração) de quem a empunha a cada golpe. */
	private static void scytheHeal(Entity attacker) {
		if (attacker instanceof LivingEntity a && a.getMainHandItem().is(ModItems.UMBRAL_SCYTHE)) {
			a.heal(1.5F);
		}
	}
}
