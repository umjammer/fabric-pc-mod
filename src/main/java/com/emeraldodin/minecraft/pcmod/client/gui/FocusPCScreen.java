package com.emeraldodin.minecraft.pcmod.client.gui;

import java.util.ArrayList;
import java.util.List;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.client.VNCReceiver;
import com.emeraldodin.minecraft.pcmod.client.utils.VNCControlRunnable;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLMouse;

public class FocusPCScreen extends Screen {
	private String keyString;
	private List<Integer> keys;
	private final Language lang = Language.getInstance();
	private final Minecraft mc = Minecraft.getInstance();

	public FocusPCScreen() {
		super(Component.translatable("Focus"));
	}

	@Override
	protected void init() {
		PCModClient.releaseKeys = false;
		VNCControlRunnable.onFocusGained();

		keyString = "";

		int[] unfocusKeys = new int[] {PCModClient.unfocusKey1,
										PCModClient.unfocusKey2,
										PCModClient.unfocusKey3,
										PCModClient.unfocusKey4};

		keys = new ArrayList<>();
		for (int key : unfocusKeys) {
			if (key > 0) {
				keys.add(key);
			}
		}

		boolean plus = false;
		for (int key : keys) {
			if (plus) {
				keyString += " + ";
			}
			keyString += PCModClient.getKeyName(key);
			plus = true;
		}

		// hold the cursor for as long as this screen is open; removed() lets it go again,
		// also when the screen is replaced because the connection was lost
		Window window = mc.getWindow();
		InputConstants.grabMouse(window, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
		// SDL only delivers typed characters while text input is on. Gui#setScreen turns it
		// off again when the screen changes.
		mc.textInputManager().startTextInput(this);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor extractor, int wmouseX, int wmouseY, float delta) {
		// the backdrop goes down first, so the desktop and the hint land on top of it
		super.extractRenderState(extractor, wmouseX, wmouseY, delta);

		// the movement itself is collected by MouseMixin
		int buttons = SDLMouse.SDL_GetMouseState(null, null);
		PCModClient.leftMouseButton = (buttons & SDLMouse.SDL_BUTTON_LMASK) != 0;
		PCModClient.middleMouseButton = (buttons & SDLMouse.SDL_BUTTON_MMASK) != 0;
		PCModClient.rightMouseButton = (buttons & SDLMouse.SDL_BUTTON_RMASK) != 0;

		drawRemoteScreen(extractor);

		extractor.text(this.getFont(), lang.getOrDefault("pcmod.focus.lose").replace("%s", keyString), 4, 4, -1);

		boolean pressed = true;
		for (int key : keys) {
			if (!InputConstants.isKeyDown(key)) {
				pressed = false;
				break;
			}
		}

		if (pressed) {
			mc.gui.setScreen(null);
		}
	}

	/**
	 * Shows the remote desktop close up, letterboxed to fit. The receiver squeezes every frame
	 * into a square image, so drawing it back at the remote aspect ratio is what undoes that.
	 */
	private void drawRemoteScreen(GuiGraphicsExtractor extractor) {
		Identifier texture = PCModClient.screenTexture;
		VNCReceiver vnc = PCModClient.vnc;
		if (texture == null || vnc == null || vnc.remoteWidth <= 0 || vnc.remoteHeight <= 0) {
			return;
		}

		int drawWidth = this.width;
		int drawHeight = Math.round(drawWidth * (float) vnc.remoteHeight / vnc.remoteWidth);
		if (drawHeight > this.height) {
			drawHeight = this.height;
			drawWidth = Math.round(drawHeight * (float) vnc.remoteWidth / vnc.remoteHeight);
		}

		int textureWidth = vnc.image.getWidth();
		int textureHeight = vnc.image.getHeight();
		extractor.blit(RenderPipelines.GUI_TEXTURED, texture,
				(this.width - drawWidth) / 2, (this.height - drawHeight) / 2, 0.0F, 0.0F,
				drawWidth, drawHeight, textureWidth, textureHeight, textureWidth, textureHeight);
	}

	@Override
	public void tick() {
		VNCControlRunnable.tick(mc);
	}

	@Override
	public void removed() {
		PCModClient.releaseKeys = true;
		Window window = mc.getWindow();
		InputConstants.releaseMouse(window, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
