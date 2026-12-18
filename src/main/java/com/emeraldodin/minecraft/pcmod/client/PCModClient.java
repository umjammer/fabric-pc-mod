package com.emeraldodin.minecraft.pcmod.client;

import com.emeraldodin.minecraft.pcmod.client.entities.render.FlatScreenRender;
import com.emeraldodin.minecraft.pcmod.client.entities.render.ItemPreviewRender;
import com.emeraldodin.minecraft.pcmod.client.gui.FocusPCScreen;
import com.emeraldodin.minecraft.pcmod.entities.FlatScreenEntity;
import com.emeraldodin.minecraft.pcmod.entities.ItemPreviewEntity;
import com.emeraldodin.minecraft.pcmod.entities.EntityList;
import com.emeraldodin.minecraft.pcmod.main.PCMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.SystemUtils;
import org.lwjgl.sdl.SDLKeyboard;

import static com.emeraldodin.minecraft.pcmod.main.PCMod.logger;

public class PCModClient implements ClientModInitializer {
    public static ItemPreviewEntity thePreviewEntity;
    /** Texture of this client's VNC screen, or null until the first frame has been uploaded. */
    public static Identifier screenTexture;

    // SDL scancodes, as in InputConstants.KEY_* and KeyEvent#key
    public static int unfocusKey1;
    public static int unfocusKey2;
    public static int unfocusKey3;
    public static int unfocusKey4;

    public static boolean releaseKeys = false;
    public static double mouseLastX = 0;
    public static double mouseLastY = 0;
    public static double mouseCurX = 0;
    public static double mouseCurY = 0;
    public static int mouseDeltaScroll;
    public static boolean leftMouseButton;
    public static boolean middleMouseButton;
    public static boolean rightMouseButton;
    public static boolean isOnClient = false;

    public static VNCReceiver vnc;

    static {
        // TODO properties
        if (SystemUtils.IS_OS_MAC) {
            logger.info("on mac");
            unfocusKey1 = InputConstants.KEY_LCONTROL;
            unfocusKey2 = InputConstants.KEY_LALT;
            unfocusKey3 = InputConstants.KEY_DELETE;
        } else {
            logger.info("on windows");
            unfocusKey1 = InputConstants.KEY_LCONTROL;
            unfocusKey2 = InputConstants.KEY_RCONTROL;
            unfocusKey3 = InputConstants.KEY_BACKSPACE;
        }
        unfocusKey4 = -1;
    }

    public static void openPCFocusGUI() {
        Minecraft.getInstance().gui.setScreen(new FocusPCScreen());
    }

    public static String getKeyName(int key) {
        if (key < 0) {
            return "None";
        } else {
            return scancodeName(key);
        }
    }

    private static String scancodeName(int key) {
        switch (key) {
        case InputConstants.KEY_LCONTROL:
            return "L Control";
        case InputConstants.KEY_RCONTROL:
            return "R Control";
        case InputConstants.KEY_RALT:
            return "R Alt";
        case InputConstants.KEY_LALT:
            return "L Alt";
        case InputConstants.KEY_LSHIFT:
            return "L Shift";
        case InputConstants.KEY_RSHIFT:
            return "R Shift";
        case InputConstants.KEY_RETURN:
            return "Enter";
        case InputConstants.KEY_ESCAPE:
            return "Escape";
        case InputConstants.KEY_BACKSPACE:
            return "Backspace";
        case InputConstants.KEY_DELETE:
            return "Delete";
        case InputConstants.KEY_CAPSLOCK:
            return "Caps Lock";
        case InputConstants.KEY_TAB:
            return "Tab";
        default:
            return SDLKeyboard.SDL_GetScancodeName(key);
        }
    }

    @Override
    public void onInitializeClient() {
        isOnClient = true;

        // renderers are looked up under the id of their entity type
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityList.FLATSCREEN_KEY.identifier(),
                (EntityRendererProvider<FlatScreenEntity>) FlatScreenRender::new);

        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityList.ITEM_PREVIEW_KEY.identifier(),
                (EntityRendererProvider<ItemPreviewEntity>) ItemPreviewRender::new);

        // vnc
        logger.info("vnc start connecting");
        vnc = new VNCReceiver(PCMod.host, PCMod.port);
        vnc.connect();
        logger.info("vnc connected: " + vnc.client.isRunning());
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> vnc.disconnect());
    }
}
