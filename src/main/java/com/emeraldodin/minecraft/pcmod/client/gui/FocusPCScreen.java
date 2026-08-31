package com.emeraldodin.minecraft.pcmod.client.gui;

import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.client.VNCReceiver;
import com.emeraldodin.minecraft.pcmod.client.utils.VNCControlRunnable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;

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

		int[] unfocusKeys = new int[] {PCModClient.glfwUnfocusKey1,
										PCModClient.glfwUnfocusKey2,
										PCModClient.glfwUnfocusKey3,
										PCModClient.glfwUnfocusKey4};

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

		Timer ServerAddress = new Timer();
		class CheckAddress extends TimerTask {
			public void run() {
				long window = mc.getWindow().handle();
				if (mc.getCurrentServer() == null) {
					GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
					ServerAddress.cancel();
				}
			}
		}
		ServerAddress.schedule(new CheckAddress(), 0, 1000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor extractor, int wmouseX, int wmouseY, float delta) {
		// the backdrop goes down first, so the desktop and the hint land on top of it
		super.extractRenderState(extractor, wmouseX, wmouseY, delta);

		long window = mc.getWindow().handle();
		DoubleBuffer mX = BufferUtils.createDoubleBuffer(1);
		DoubleBuffer mY = BufferUtils.createDoubleBuffer(1);
		GLFW.glfwGetCursorPos(window, mX, mY);
		double mouseX = mX.get();
		double mouseY = mY.get();
		mX.clear();
		mY.clear();
		PCModClient.mouseCurX = mouseX;
		PCModClient.mouseCurY = mouseY;
		PCModClient.leftMouseButton = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		PCModClient.middleMouseButton = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
		PCModClient.rightMouseButton = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

		drawRemoteScreen(extractor);

		extractor.text(this.getFont(), lang.getOrDefault("pcmod.focus.lose").replace("%s", keyString), 4, 4, -1);
		GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);

		boolean pressed = true;
		for (int key : keys) {
			if(GLFW.glfwGetKey(window, key) == GLFW.GLFW_RELEASE) {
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
