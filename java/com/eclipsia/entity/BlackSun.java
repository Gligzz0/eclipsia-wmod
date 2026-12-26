package com.eclipsia.entity;

import com.eclipsia.Eclipsia;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BlackSun extends Monster {
	private final ServerBossEvent bossBar = new ServerBossEvent(
		UUID.randomUUID(), Component.translatable("entity.eclipsia.black_sun"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10
	);
	private final List<Strike> strikes = new ArrayList<>();
	private int phase = 1;

	public BlackSun(EntityType<? extends BlackSun> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 15, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 1000.0)
			.add(Attributes.ARMOR, 12.0)
			.add(Attributes.ARMOR_TOUGHNESS, 6.0)
			.add(Attributes.ATTACK_DAMAGE, 18.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.MOVEMENT_SPEED, 0.3)
			.add(Attributes.FLYING_SPEED, 0.45)
			.add(Attributes.FOLLOW_RANGE, 64.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	/**
	 * Antes (NeoForge): LivingDamageEvent.Pre. Nenhum golpe tira mais de 30 de vida do Sol Negro
	 * (valor depois de armadura e encantamentos).
	 */
	@Override
	protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
		return Math.min(super.getDamageAfterMagicAbsorb(source, damage), 30.0F);
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		super.remove(reason);
		this.bossBar.removeAllPlayers();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel sl)) {
			return;
		}

		this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());

		// Jogadores válidos (vivos, não espectadores, não criativos) num raio de 64 blocos.
		List<ServerPlayer> targets = new ArrayList<>();
		for (ServerPlayer p : sl.players()) {
			if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < 4096.0) {
				this.bossBar.addPlayer(p);
				if (!p.isCreative()) {
					targets.add(p);
				}
			} else {
				this.bossBar.removePlayer(p);
			}
		}

		if (targets.isEmpty()) {
			if (this.tickCount % 20 == 0) {
				this.heal(25.0F);
			}
			return;
		}

		float frac = this.getHealth() / this.getMaxHealth();
		int newPhase = frac > 0.66F ? 1 : (frac > 0.33F ? 2 : 3);
		if (newPhase != this.phase) {
			this.phase = newPhase;

			for (ServerPlayer p : targets) {
				p.sendSystemMessage(Component.translatable("msg.eclipsia.black_sun.phase" + newPhase));
			}

			if (newPhase == 3) {
				AttributeInstance fly = this.getAttribute(Attributes.FLYING_SPEED);
				if (fly != null) {
					fly.setBaseValue(0.8);
				}
			}

			Eclipsia.run(
				sl,
				"playsound minecraft:entity.wither.break_block hostile @a[distance=..80] " + this.getX() + " " + this.getY() + " " + this.getZ() + " 3 0.5"
			);
		}

		int rayInterval = this.phase == 1 ? 70 : (this.phase == 2 ? 55 : 40);
		if (this.tickCount % rayInterval == 0) {
			ServerPlayer victim = targets.get(this.random.nextInt(targets.size()));
			float dmg = this.phase == 1 ? 10.0F : (this.phase == 2 ? 14.0F : 18.0F);
			this.strikes.add(new Strike(victim.getX(), victim.getY(), victim.getZ(), dmg, 30));
		}

		if (this.phase >= 2 && this.tickCount % 240 == 0) {
			for (ServerPlayer p : targets) {
				p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
			}

			if (sl.getEntitiesOfClass(LunarJelly.class, this.getBoundingBox().inflate(40.0)).size() < 6) {
				for (int i = 0; i < 2; i++) {
					double ox = this.getX() + (this.random.nextDouble() - 0.5) * 10.0;
					double oz = this.getZ() + (this.random.nextDouble() - 0.5) * 10.0;
					Eclipsia.run(sl, "summon eclipsia:lunar_jelly " + ox + " " + this.getY() + " " + oz);
				}
			}
		}

		if (this.phase == 3) {
			if (this.tickCount % 30 == 0) {
				ServerPlayer p = targets.get(this.random.nextInt(targets.size()));
				this.strikes.add(
					new Strike(
						p.getX() + (this.random.nextDouble() - 0.5) * 8.0, p.getY(), p.getZ() + (this.random.nextDouble() - 0.5) * 8.0, 22.0F, 25
					)
				);
			}

			if (this.tickCount % 300 == 0) {
				for (ServerPlayer p : targets) {
					p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 1));
					p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
				}
			}
		}

		Iterator<Strike> it = this.strikes.iterator();
		while (it.hasNext()) {
			Strike s = it.next();
			s.fuse--;
			if (s.fuse % 3 == 0) {
				sl.sendParticles(ParticleTypes.FLAME, s.x, s.y + 0.1, s.z, 10, 1.6, 0.05, 1.6, 0.0);
			}

			if (s.fuse <= 0) {
				sl.sendParticles(ParticleTypes.EXPLOSION, s.x, s.y + 0.5, s.z, 6, 1.2, 0.5, 1.2, 0.0);
				sl.sendParticles(ParticleTypes.LAVA, s.x, s.y + 0.5, s.z, 30, 1.5, 0.5, 1.5, 0.0);
				Eclipsia.run(sl, "playsound minecraft:entity.generic.explode hostile @a[distance=..64] " + s.x + " " + s.y + " " + s.z + " 1.5 0.8");

				for (ServerPlayer p : targets) {
					double dx = p.getX() - s.x;
					double dy = p.getY() - s.y;
					double dz = p.getZ() - s.z;
					if (dx * dx + dy * dy + dz * dz < 12.96) {
						p.hurtServer(sl, sl.damageSources().magic(), s.damage);
					}
				}

				it.remove();
			}
		}
	}

	private static final class Strike {
		final double x;
		final double y;
		final double z;
		final float damage;
		int fuse;

		Strike(double x, double y, double z, float damage, int fuse) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.damage = damage;
			this.fuse = fuse;
		}
	}
}
