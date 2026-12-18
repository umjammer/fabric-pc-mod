package com.emeraldodin.minecraft.pcmod.main.mixin;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.client.gui.FocusPCScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
	/**
	 * While the screen holds the cursor SDL is in relative mode: the position stays put and
	 * only dx/dy carry the movement, so add them up into an unbounded virtual position.
	 */
	@Inject(at = @At("HEAD"), method = "onMove")
	private void onMove(long window, double x, double y, double dx, double dy, CallbackInfo ci) {
		Minecraft mcc = Minecraft.getInstance();
		if (window == mcc.getWindow().handle() && mcc.gui.screen() instanceof FocusPCScreen) {
			PCModClient.mouseCurX += dx;
			PCModClient.mouseCurY += dy;
		}
	}

	@Inject(at = @At("TAIL"), method = "onScroll")
	private void onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		PCModClient.mouseDeltaScroll = (int) vertical;
	}
}
