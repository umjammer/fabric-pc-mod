package com.emeraldodin.minecraft.pcmod.client.entities.render;

import com.emeraldodin.minecraft.pcmod.Utils;
import com.emeraldodin.minecraft.pcmod.entities.ItemPreviewEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class ItemPreviewRender extends EntityRenderer<ItemPreviewEntity, ItemPreviewRenderState> {

	private final ItemModelResolver itemModelResolver;

	public ItemPreviewRender(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.itemModelResolver = ctx.getItemModelResolver();
	}

	@Override
	public ItemPreviewRenderState createRenderState() {
		return new ItemPreviewRenderState();
	}

	@Override
	public void extractRenderState(ItemPreviewEntity entity, ItemPreviewRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);

		state.pos = entity.position();

		// face the local player, but stay upright
		Player player = Minecraft.getInstance().player;
		state.lookAt = player == null
				? state.pos.add(0, 0, 1)
				: new Vec3(player.getX(), entity.getY(), player.getZ());

		itemModelResolver.updateForNonLiving(state.item, entity.getPreviewedItemStack(),
				ItemDisplayContext.NONE, entity);
	}

	@Override
	public void submit(ItemPreviewRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState cameraState) {
		poseStack.pushPose();
		poseStack.translate(0, 0.5, 0);
		poseStack.mulPose(Utils.lookAt(state.pos, state.lookAt));

		state.item.submit(poseStack, collector, 200, OverlayTexture.NO_OVERLAY, 0);

		poseStack.popPose();
	}
}
