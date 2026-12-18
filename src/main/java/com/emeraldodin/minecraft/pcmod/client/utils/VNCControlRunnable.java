package com.emeraldodin.minecraft.pcmod.client.utils;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.client.VNCReceiver;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import static com.emeraldodin.minecraft.pcmod.client.PCModClient.leftMouseButton;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.middleMouseButton;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.mouseCurX;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.mouseCurY;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.mouseLastX;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.mouseLastY;
import static com.emeraldodin.minecraft.pcmod.client.PCModClient.rightMouseButton;

public class VNCControlRunnable {

    /** VNC button numbers: 1 is left, 2 middle, 3 right. */
    private static final int BUTTON_LEFT = 1;
    private static final int BUTTON_MIDDLE = 2;
    private static final int BUTTON_RIGHT = 3;

    private static final boolean[] lastButtons = new boolean[BUTTON_RIGHT + 1];

    /** Where the remote pointer is, in remote framebuffer pixels; negative until seeded. */
    private static double remoteX = -1;
    private static double remoteY = -1;

    private static boolean dropPendingDelta;

    /**
     * Called when the screen takes focus. Grabbing the cursor moves it, and the movement since
     * the last time a screen was open is meaningless, so the next delta is thrown away.
     */
    public static void onFocusGained() {
        dropPendingDelta = true;
    }

    public static void tick(Minecraft mcc) {
        try {
            VNCReceiver vnc = PCModClient.vnc;
            if (vnc == null || vnc.client == null) {
                return;
            }
            int remoteWidth = vnc.remoteWidth;
            int remoteHeight = vnc.remoteHeight;
            if (remoteWidth <= 0 || remoteHeight <= 0) {
                return;
            }
            if (remoteX < 0) {
                remoteX = remoteWidth / 2.0;
                remoteY = remoteHeight / 2.0;
            }

            if (dropPendingDelta) {
                PCModClient.mouseLastX = mouseCurX;
                PCModClient.mouseLastY = mouseCurY;
                dropPendingDelta = false;
            }

            double deltaX = mouseCurX - mouseLastX;
            double deltaY = mouseCurY - mouseLastY;
            PCModClient.mouseLastX = mouseCurX;
            PCModClient.mouseLastY = mouseCurY;

            // The screen captures the cursor, so MouseMixin collects unbounded virtual movement rather
            // than a position inside the window. Take it as relative motion and keep our own
            // pointer, scaled so that sweeping across the window covers the whole remote desktop
            // - passing the raw window coordinates through only ever reached its top left corner.
            Window window = mcc.getWindow();
            double scaleX = (double) remoteWidth / Math.max(1, window.getScreenWidth());
            double scaleY = (double) remoteHeight / Math.max(1, window.getScreenHeight());

            int lastX = (int) remoteX;
            int lastY = (int) remoteY;
            remoteX = Mth.clamp(remoteX + deltaX * scaleX, 0, remoteWidth - 1);
            remoteY = Mth.clamp(remoteY + deltaY * scaleY, 0, remoteHeight - 1);
            if ((int) remoteX != lastX || (int) remoteY != lastY) {
                vnc.client.moveMouse((int) remoteX, (int) remoteY);
            }

            updateButton(vnc, BUTTON_LEFT, leftMouseButton);
            updateButton(vnc, BUTTON_MIDDLE, middleMouseButton);
            updateButton(vnc, BUTTON_RIGHT, rightMouseButton);
        } catch (Throwable ex) {
            ex.printStackTrace();
        }
    }

    private static void updateButton(VNCReceiver vnc, int button, boolean pressed) {
        if (lastButtons[button] != pressed) {
            vnc.client.updateMouseButton(button, pressed);
            lastButtons[button] = pressed;
        }
    }
}
