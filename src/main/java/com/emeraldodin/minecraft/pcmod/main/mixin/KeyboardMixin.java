package com.emeraldodin.minecraft.pcmod.main.mixin;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.client.gui.FocusPCScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.shinyhut.vernacular.utils.KeySyms;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import org.apache.commons.lang3.SystemUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    private static final Map<Character, Integer> CONTROL_CHARACTERS = new ConcurrentHashMap<>();
    static {
        CONTROL_CHARACTERS.put((char) 0x00, 0x0040); // @
        CONTROL_CHARACTERS.put((char) 0x01, 0x0061); // a
        CONTROL_CHARACTERS.put((char) 0x02, 0x0062); //
        CONTROL_CHARACTERS.put((char) 0x03, 0x0063);
        CONTROL_CHARACTERS.put((char) 0x04, 0x0064);
        CONTROL_CHARACTERS.put((char) 0x05, 0x0065);
        CONTROL_CHARACTERS.put((char) 0x06, 0x0066);
        CONTROL_CHARACTERS.put((char) 0x07, 0x0067);
        CONTROL_CHARACTERS.put((char) 0x08, 0x0068);
        CONTROL_CHARACTERS.put((char) 0x09, 0x0069);
        CONTROL_CHARACTERS.put((char) 0x0a, 0x006a); // LF, j
        CONTROL_CHARACTERS.put((char) 0x0b, 0x006b);
        CONTROL_CHARACTERS.put((char) 0x0c, 0x006c);
        CONTROL_CHARACTERS.put((char) 0x0d, 0x006d); // CR, m
        CONTROL_CHARACTERS.put((char) 0x0e, 0x006e);
        CONTROL_CHARACTERS.put((char) 0x0f, 0x006f);
        CONTROL_CHARACTERS.put((char) 0x10, 0x0070);
        CONTROL_CHARACTERS.put((char) 0x11, 0x0071);
        CONTROL_CHARACTERS.put((char) 0x12, 0x0072);
        CONTROL_CHARACTERS.put((char) 0x13, 0x0073);
        CONTROL_CHARACTERS.put((char) 0x14, 0x0074);
        CONTROL_CHARACTERS.put((char) 0x15, 0x0075);
        CONTROL_CHARACTERS.put((char) 0x16, 0x0076);
        CONTROL_CHARACTERS.put((char) 0x17, 0x0077);
        CONTROL_CHARACTERS.put((char) 0x18, 0x0078);
        CONTROL_CHARACTERS.put((char) 0x19, 0x0079);
        CONTROL_CHARACTERS.put((char) 0x1a, 0x007a); // z
        CONTROL_CHARACTERS.put((char) 0x1b, 0x005b); // [
        CONTROL_CHARACTERS.put((char) 0x1c, 0x005c); // \
        CONTROL_CHARACTERS.put((char) 0x1d, 0x005d); // ]
        CONTROL_CHARACTERS.put((char) 0x1e, 0x005e); // ^
        CONTROL_CHARACTERS.put((char) 0x1f, 0x005f); // _
    }

    private void keyCheckAndPress(int key, int expectedKey, int vk, boolean pressed) {
        try {
            if (key == expectedKey) {
                int keySymCode = 0;
                if (isCtrlPressed) {
                    keySymCode = CONTROL_CHARACTERS.getOrDefault(vk, 0);
                } else {
                    keySymCode = KeySyms.forKeyCode(vk).get();
                }
                PCModClient.vnc.client.updateKey(keySymCode, pressed);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isCtrlPressed = false;

    @Inject(at = @At("HEAD"), method = "keyPress")
    public void onKeyPress(long window, int action, KeyEvent keyEvent, CallbackInfo ci) {
        Minecraft mcc = Minecraft.getInstance();
        if (window == mcc.getWindow().handle()) {
            if (mcc.gui.screen() instanceof FocusPCScreen) {
                if (action != InputConstants.REPEAT) {
                    boolean pressed = action == InputConstants.PRESS;
                    int key = keyEvent.key();
                    if (SystemUtils.IS_OS_MAC) {
                        if (key == InputConstants.KEY_LALT || key == InputConstants.KEY_RALT) {
                            isCtrlPressed = pressed;
                        }
                    } else {
                        if (key == InputConstants.KEY_LCONTROL || key == InputConstants.KEY_RCONTROL) {
                            isCtrlPressed = pressed;
                        }
                    }
                    keyCheckAndPress(key, InputConstants.KEY_BACKSPACE, java.awt.event.KeyEvent.VK_BACK_SPACE, pressed);
                }
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "charTyped")
    public void onCharTyped(long window, CharacterEvent characterEvent, CallbackInfo ci) {
        Minecraft mcc = Minecraft.getInstance();
        if (window == mcc.getWindow().handle()) {
            if (mcc.gui.screen() instanceof FocusPCScreen) {
                try {
                    PCModClient.vnc.client.type(characterEvent.codepoint());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
