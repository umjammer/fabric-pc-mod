package com.emeraldodin.minecraft.pcmod.client.entities.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Per-frame snapshot of a {@code FlatScreenEntity}, extracted on the main thread and
 * consumed later by {@link FlatScreenRender#submit}.
 */
public class FlatScreenRenderState extends EntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();
    public Vec3 pos = Vec3.ZERO;
    public Vec3 lookAt = Vec3.ZERO;
    /** Texture of the owner's VNC screen, or null while no frame has arrived yet. */
    public Identifier screenTexture;
}
