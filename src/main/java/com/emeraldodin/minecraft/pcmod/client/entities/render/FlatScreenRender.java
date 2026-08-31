package com.emeraldodin.minecraft.pcmod.client.entities.render;

import com.emeraldodin.minecraft.pcmod.Utils;
import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.entities.FlatScreenEntity;
import com.emeraldodin.minecraft.pcmod.item.ItemList;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class FlatScreenRender extends EntityRenderer<FlatScreenEntity, FlatScreenRenderState> {

	// the panel carrying the screen texture in assets/pcmod/models/item/flatscreen.json:
	// from [3, 3.5, 7.5] to [13, 9.5, 7.75], whose north face is the screen we draw over
	private static final float SCREEN_MIN_X = 3.0F;
	private static final float SCREEN_MAX_X = 13.0F;
	private static final float SCREEN_MIN_Y = 3.5F;
	private static final float SCREEN_MAX_Y = 9.5F;
	private static final float SCREEN_Z = 7.5F;
	/** Keeps the VNC quad just in front of the model's placeholder face. */
	private static final float SCREEN_DEPTH_BIAS = 0.001F;

	private final ItemModelResolver itemModelResolver;

	public FlatScreenRender(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.itemModelResolver = ctx.getItemModelResolver();
	}

	@Override
	public FlatScreenRenderState createRenderState() {
		return new FlatScreenRenderState();
	}

	@Override
	public void extractRenderState(FlatScreenEntity entity, FlatScreenRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);

		state.pos = entity.position();
		state.lookAt = entity.getLookAtPos();

		itemModelResolver.updateForNonLiving(state.item, new ItemStack(ItemList.ITEM_FLATSCREEN),
				ItemDisplayContext.NONE, entity);

		// one VNC session per client, so every screen shows this client's own desktop
		state.screenTexture = PCModClient.screenTexture;
	}

	@Override
	public void submit(FlatScreenRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState cameraState) {
		poseStack.pushPose();
		poseStack.translate(0, 0.5, 0);
		poseStack.mulPose(Utils.lookAt(state.pos, state.lookAt));

		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

		if (state.screenTexture != null) {
			// the item model is drawn centred on the pose, so a model coordinate m sits at m / 16 - 0.5
			float x0 = SCREEN_MIN_X / 16f - 0.5f;
			float x1 = SCREEN_MAX_X / 16f - 0.5f;
			float y0 = SCREEN_MIN_Y / 16f - 0.5f;
			float y1 = SCREEN_MAX_Y / 16f - 0.5f;
			float z = SCREEN_Z / 16f - 0.5f - SCREEN_DEPTH_BIAS;

			int light = state.lightCoords;
			collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(state.screenTexture),
					(p, vertexConsumer) -> {
						// v grows downwards in the texture, so v = 0 belongs on the top (+y) edge.
						// the face points at -z, so its +x edge is on the viewer's left and
						// carries u = 0 - mapping u the other way mirrors the desktop
						quadVertex(vertexConsumer, p, x0, y1, z, 1.0F, 0.0F, light);
						quadVertex(vertexConsumer, p, x1, y1, z, 0.0F, 0.0F, light);
						quadVertex(vertexConsumer, p, x1, y0, z, 0.0F, 1.0F, light);
						quadVertex(vertexConsumer, p, x0, y0, z, 1.0F, 1.0F, light);
					});
		}

		poseStack.popPose();
	}

	private static void quadVertex(com.mojang.blaze3d.vertex.VertexConsumer vc, PoseStack.Pose pose,
                                   float x, float y, float z, float u, float v, int light) {
		vc.addVertex(pose, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, 0.0F, 0.0F, -1.0F);
	}
}
