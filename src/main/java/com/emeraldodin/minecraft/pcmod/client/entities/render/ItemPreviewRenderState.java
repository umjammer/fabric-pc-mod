package com.emeraldodin.minecraft.pcmod.client.entities.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;

/**
 * Per-frame snapshot of an {@code ItemPreviewEntity}.
 */
public class ItemPreviewRenderState extends EntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();
    public Vec3 pos = Vec3.ZERO;
    public Vec3 lookAt = Vec3.ZERO;
}
