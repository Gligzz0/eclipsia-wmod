package com.eclipsia.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ShellBeetle extends Monster {
	public ShellBeetle(EntityType<? extends ShellBeetle> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 50.0)
			.add(Attributes.ARMOR, 10.0)
			.add(Attributes.ATTACK_DAMAGE, 8.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.5)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
			.add(Attributes.MOVEMENT_SPEED, 0.22)
			.add(Attributes.FOLLOW_RANGE, 28.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * Antes (NeoForge): LivingDamageEvent.Pre. O dano de ataques vindos da frente do besouro
	 * (onde fica a carapaça) cai para 15%. Este método roda depois da armadura e dos
	 * encantamentos, exatamente como o antigo evento.
	 */
	@Override
	protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
		float result = super.getDamageAfterMagicAbsorb(source, damage);
		Entity src = source.getDirectEntity();
		if (src != null) {
			Vec3 toSrc = src.position().subtract(this.position());
			if (toSrc.lengthSqr() > 1.0E-6 && this.getLookAngle().dot(toSrc.normalize()) > 0.3) {
				result *= 0.15F;
			}
		}
		return result;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel) {
			LivingEntity target = this.getTarget();
			if (target != null && this.tickCount % 140 == 0) {
				float d = this.distanceTo(target);
				if (d > 4.0F && d < 14.0F) {
					this.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 3));
				}
			}
		}
	}
}
