package com.emeraldodin.minecraft.pcmod.main.mixin;

import com.emeraldodin.minecraft.pcmod.entities.ItemPreviewEntity;
import com.emeraldodin.minecraft.pcmod.item.FlatScreenItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.emeraldodin.minecraft.pcmod.client.PCModClient.thePreviewEntity;

@Mixin(Minecraft.class)
public class GameloopMixin {
    /** Client-side id for the preview entity; it never travels over the network. */
    private static final int PREVIEW_ENTITY_ID = Integer.MAX_VALUE - 20;

    @Shadow
    public LocalPlayer player;

    @Shadow
    public HitResult hitResult;

    @Shadow
    public ClientLevel level;

    @Inject(at = @At("HEAD"), method = "renderFrame")
    private void renderFrame(boolean tick, CallbackInfo info) {
        if (player == null || level == null) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof FlatScreenItem && hitResult != null) {
            Vec3 hit = hitResult.getLocation();
            if (thePreviewEntity != null) {
                thePreviewEntity.setItem(held);
                thePreviewEntity.setPos(hit.x, hit.y, hit.z);
            } else {
                thePreviewEntity = new ItemPreviewEntity(level, hit.x, hit.y, hit.z, held);
                thePreviewEntity.setId(PREVIEW_ENTITY_ID);
                this.level.addEntity(thePreviewEntity);
            }
        } else if (thePreviewEntity != null) {
            thePreviewEntity.discard();
            thePreviewEntity = null;
        }
    }
}
