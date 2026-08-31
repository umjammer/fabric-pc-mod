package com.emeraldodin.minecraft.pcmod.main.mixin;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
	@Shadow
	private boolean isLeftPressed;

	@Shadow
	private boolean isMiddlePressed;

	@Shadow
	private boolean isRightPressed;

	@Inject(at = @At("TAIL"), method = "onScroll")
	private void onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		PCModClient.mouseDeltaScroll = (int) vertical;
	}

	@Inject(at = @At("TAIL"), method = "onButton")
	private void onButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
		PCModClient.leftMouseButton = isLeftPressed;
		PCModClient.middleMouseButton = isMiddlePressed;
		PCModClient.rightMouseButton = isRightPressed;
	}
}
