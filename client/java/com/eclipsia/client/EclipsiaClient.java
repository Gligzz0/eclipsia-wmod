package com.eclipsia.client;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.LunarJelly;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.entity.ShellBeetle;
import com.eclipsia.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Lado do cliente: modelos e renderers das quatro criaturas.
 *
 * <p>No NeoForge isto usava {@code DependentDeferredRegister} e {@code RegisterLayerDefinitions}.
 * No Fabric 26.4 usamos o registro de cliente do próprio Minecraft ({@code BuiltInClientRegistries})
 * e o {@link ModelLayerRegistry}.
 */
public class EclipsiaClient implements ClientModInitializer {
	static final ModelLayerLocation JELLY = layer("lunar_jelly");
	static final ModelLayerLocation STALKER = layer("shadow_stalker");
	static final ModelLayerLocation BEETLE = layer("shell_beetle");
	static final ModelLayerLocation SUN = layer("black_sun");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(Eclipsia.id(name), "main");
	}

	private static Identifier tex(String name) {
		return Eclipsia.id("textures/entity/" + name + ".png");
	}

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(JELLY, JellyModel::createLayer);
		ModelLayerRegistry.registerModelLayer(STALKER, StalkerModel::createLayer);
		ModelLayerRegistry.registerModelLayer(BEETLE, BeetleModel::createLayer);
		ModelLayerRegistry.registerModelLayer(SUN, SunModel::createLayer);

		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LUNAR_JELLY, JellyRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SHADOW_STALKER, StalkerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SHELL_BEETLE, BeetleRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BLACK_SUN, SunRenderer::new);
	}

	static class BeetleModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head;
		private final ModelPart[] legs = new ModelPart[6];

		BeetleModel(ModelPart root) {
			super(root);
			this.head = root.getChild("head");

			for (int i = 0; i < 6; i++) {
				this.legs[i] = root.getChild("leg" + i);
			}
		}

		static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild(
				"body",
				CubeListBuilder.create()
					.texOffs(0, 0)
					.addBox(-7.0F, -8.0F, -8.0F, 14.0F, 6.0F, 16.0F)
					.texOffs(0, 22)
					.addBox(-6.0F, -2.0F, -7.0F, 12.0F, 4.0F, 14.0F),
				PartPose.offset(0.0F, 18.0F, 0.0F)
			);
			root.addOrReplaceChild(
				"head",
				CubeListBuilder.create()
					.texOffs(0, 40)
					.addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 5.0F)
					.texOffs(24, 40)
					.addBox(-4.0F, 0.0F, -8.0F, 2.0F, 1.0F, 3.0F)
					.texOffs(24, 44)
					.addBox(2.0F, 0.0F, -8.0F, 2.0F, 1.0F, 3.0F),
				PartPose.offset(0.0F, 18.0F, -8.0F)
			);

			for (int i = 0; i < 6; i++) {
				float x = i % 2 == 0 ? -7.0F : 7.0F;
				float z = -5 + i / 2 * 5;
				root.addOrReplaceChild(
					"leg" + i, CubeListBuilder.create().texOffs(44, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(x, 19.0F, z)
				);
			}

			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			this.head.yRot = state.yRot * (float) (Math.PI / 180.0) * 0.5F;
			float pos = state.walkAnimationPos;
			float spd = state.walkAnimationSpeed;

			for (int i = 0; i < 6; i++) {
				float phase = (i % 2 == 0 ? 0.0F : (float) Math.PI) + i / 2 * 1.0F;
				this.legs[i].xRot = Mth.cos(pos * 0.8F + phase) * 0.8F * spd;
				this.legs[i].zRot = i % 2 == 0 ? 0.3F : -0.3F;
			}
		}
	}

	static class BeetleRenderer extends LivingEntityRenderer<ShellBeetle, LivingEntityRenderState, BeetleModel> {
		BeetleRenderer(Context ctx) {
			super(ctx, new BeetleModel(ctx.bakeLayer(BEETLE)), 0.8F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return tex("shell_beetle");
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}
	}

	static class JellyModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart bell;
		private final ModelPart[] tentacles = new ModelPart[4];

		JellyModel(ModelPart root) {
			super(root);
			this.bell = root.getChild("bell");

			for (int i = 0; i < 4; i++) {
				this.tentacles[i] = this.bell.getChild("t" + i);
			}
		}

		static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition bell = root.addOrReplaceChild(
				"bell",
				CubeListBuilder.create()
					.texOffs(0, 0)
					.addBox(-6.0F, -8.0F, -6.0F, 12.0F, 8.0F, 12.0F)
					.texOffs(0, 20)
					.addBox(-4.0F, -11.0F, -4.0F, 8.0F, 3.0F, 8.0F),
				PartPose.offset(0.0F, 18.0F, 0.0F)
			);
			float[][] pos = new float[][]{{-4.0F, -4.0F}, {4.0F, -4.0F}, {-4.0F, 4.0F}, {4.0F, 4.0F}};

			for (int i = 0; i < 4; i++) {
				bell.addOrReplaceChild(
					"t" + i, CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offset(pos[i][0], 0.0F, pos[i][1])
				);
			}

			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			float t = state.ageInTicks;
			this.bell.y = 18.0F + Mth.sin(t * 0.1F) * 1.5F;
			this.bell.xRot = Mth.sin(t * 0.07F) * 0.08F;

			for (int i = 0; i < 4; i++) {
				this.tentacles[i].xRot = Mth.sin(t * 0.15F + i) * 0.35F;
				this.tentacles[i].zRot = Mth.cos(t * 0.13F + i * 1.7F) * 0.3F;
			}
		}
	}

	static class JellyRenderer extends LivingEntityRenderer<LunarJelly, LivingEntityRenderState, JellyModel> {
		JellyRenderer(Context ctx) {
			super(ctx, new JellyModel(ctx.bakeLayer(JELLY)), 0.4F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return tex("lunar_jelly");
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}
	}

	static class StalkerModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head;
		private final ModelPart rightArm;
		private final ModelPart leftArm;
		private final ModelPart rightLeg;
		private final ModelPart leftLeg;

		StalkerModel(ModelPart root) {
			super(root);
			this.head = root.getChild("head");
			this.rightArm = root.getChild("right_arm");
			this.leftArm = root.getChild("left_arm");
			this.rightLeg = root.getChild("right_leg");
			this.leftLeg = root.getChild("left_leg");
		}

		static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild(
				"head",
				CubeListBuilder.create()
					.texOffs(0, 0)
					.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
					.texOffs(32, 0)
					.addBox(-5.0F, -13.0F, -1.0F, 1.0F, 6.0F, 1.0F)
					.texOffs(32, 8)
					.addBox(4.0F, -13.0F, -1.0F, 1.0F, 6.0F, 1.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F)
			);
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 12.0F, 4.0F), PartPose.ZERO);
			root.addOrReplaceChild(
				"right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F), PartPose.offset(-3.0F, 1.0F, 0.0F)
			);
			root.addOrReplaceChild(
				"left_arm", CubeListBuilder.create().texOffs(48, 16).addBox(0.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F), PartPose.offset(3.0F, 1.0F, 0.0F)
			);
			root.addOrReplaceChild(
				"right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 12.0F, 2.0F), PartPose.offset(-1.5F, 12.0F, 0.0F)
			);
			root.addOrReplaceChild(
				"left_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 12.0F, 2.0F), PartPose.offset(1.5F, 12.0F, 0.0F)
			);
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
			this.head.xRot = state.xRot * (float) (Math.PI / 180.0);
			float pos = state.walkAnimationPos;
			float spd = state.walkAnimationSpeed;
			this.rightArm.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.2F * spd;
			this.leftArm.xRot = Mth.cos(pos * 0.6662F) * 1.2F * spd;
			this.rightLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * spd;
			this.leftLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * spd;
			this.rightArm.zRot = 0.05F + Mth.sin(state.ageInTicks * 0.09F) * 0.04F;
			this.leftArm.zRot = -0.05F - Mth.sin(state.ageInTicks * 0.09F) * 0.04F;
		}
	}

	static class StalkerRenderer extends LivingEntityRenderer<ShadowStalker, LivingEntityRenderState, StalkerModel> {
		StalkerRenderer(Context ctx) {
			super(ctx, new StalkerModel(ctx.bakeLayer(STALKER)), 0.4F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return tex("shadow_stalker");
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}
	}

	static class SunModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart corona;
		private final ModelPart orbs;

		SunModel(ModelPart root) {
			super(root);
			this.corona = root.getChild("corona");
			this.orbs = root.getChild("orbs");
		}

		static LayerDefinition createLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, -16.0F, -16.0F, 32.0F, 32.0F, 32.0F), PartPose.ZERO);
			PartDefinition corona = root.addOrReplaceChild("corona", CubeListBuilder.create(), PartPose.ZERO);

			for (int k = 0; k < 8; k++) {
				corona.addOrReplaceChild(
					"s" + k,
					CubeListBuilder.create().texOffs(0, 64).addBox(-2.0F, -30.0F, -2.0F, 4.0F, 12.0F, 4.0F),
					PartPose.rotation(0.0F, 0.0F, k * (float) Math.PI / 4.0F)
				);
			}

			PartDefinition orbs = root.addOrReplaceChild("orbs", CubeListBuilder.create(), PartPose.ZERO);
			float[][] p = new float[][]{{26.0F, 0.0F, 0.0F}, {-26.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 26.0F}, {0.0F, 0.0F, -26.0F}};

			for (int i = 0; i < 4; i++) {
				orbs.addOrReplaceChild(
					"o" + i, CubeListBuilder.create().texOffs(0, 96).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(p[i][0], p[i][1], p[i][2])
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			this.corona.zRot = state.ageInTicks * 0.02F;
			this.orbs.yRot = state.ageInTicks * 0.06F;
		}
	}

	static class SunRenderer extends LivingEntityRenderer<BlackSun, LivingEntityRenderState, SunModel> {
		SunRenderer(Context ctx) {
			super(ctx, new SunModel(ctx.bakeLayer(SUN)), 1.5F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return tex("black_sun");
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}
	}
}
