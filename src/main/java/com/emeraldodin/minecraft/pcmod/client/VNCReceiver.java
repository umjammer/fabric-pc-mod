package com.emeraldodin.minecraft.pcmod.client;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import java.io.EOFException;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.emeraldodin.minecraft.pcmod.main.PCMod;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.shinyhut.vernacular.client.VernacularClient;
import com.shinyhut.vernacular.client.VernacularConfig;
import com.shinyhut.vernacular.client.rendering.ColorDepth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import static com.emeraldodin.minecraft.pcmod.main.PCMod.logger;


public class VNCReceiver {

    private String host;
    private int port;

    private int width = 800, height = 800;

    public BufferedImage image;
    private Graphics g;
    ColorModel colorModel;
    Raster raster;

    private NativeImage ni;
    private TextureResources lastTexture;

    /** Size of the remote desktop reported by the last frame, 0 until one has arrived. */
    public volatile int remoteWidth;
    public volatile int remoteHeight;

    /** Guards {@link #ni}, which the VNC thread fills and the render thread uploads. */
    private final Object frameLock = new Object();
    /** True while an upload is already queued, so a fast server cannot flood the render thread. */
    private final AtomicBoolean uploadScheduled = new AtomicBoolean();

    public VernacularClient client;

    private int connectionTrial = 0;

    /** Set once the game is shutting down: no more reconnects, no more frames. */
    private volatile boolean stopping;

    public VNCReceiver(String host, int port) {
        this.host = host;
        this.port = port;
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        this.colorModel = image.getColorModel();
        this.raster = image.getRaster();
        this.g = image.createGraphics();
        // We need to use ABGR otherwise we can't set a custom pixel color
        this.ni = new NativeImage(NativeImage.Format.RGBA, width, height, true);
logger.info("image: " + width + ", " + height);
    }

    public void connect() {
        Minecraft mcc = Minecraft.getInstance();
        VernacularConfig config = new VernacularConfig();
        this.client = new VernacularClient(config);

        // Apple Remote Desktop authentication (macOS Screen Sharing) needs a username.
        // Only offer the supplier when one is configured, otherwise plain VNC auth is preferred.
        if (PCMod.getUsername() != null) {
            config.setUsernameSupplier(PCMod::getUsername);
        }
        config.setPasswordSupplier(PCMod::getPassword);

        // Select 8-bits per pixel indexed color, or 8/16/24 bits per pixel true color
        // mac server doesn't accept 8_index ???
        // TODO property
        config.setColorDepth(ColorDepth.BPP_16_TRUE);

        // Set up callbacks for the various events that can happen in a VNC session

        // Exception handler
        config.setErrorListener(e -> {
            if (stopping) {
                return;
            }
            if (e.getCause() instanceof EOFException || e.getCause() instanceof SocketException) {
                if (connectionTrial < 3) {
                    connectionTrial++;
                    logger.info("connection trial: " + connectionTrial);
                    if (client.isRunning())
                        client.stop();
                    client.start(host, port);
                    return;
                }
            }
            e.printStackTrace();
        });

        // Handle system bell events from the remote host
        config.setBellListener(v -> System.out.println("DING!"));

        // Called on the VNC network thread: only touch the CPU-side images here.
        // Creating or uploading a texture talks to the GPU and must happen on the render
        // thread, so it is handed to Minecraft's main-thread queue instead.
        config.setScreenUpdateListener(i -> {
            if (stopping) {
                return;
            }
            remoteWidth = i.getWidth(null);
            remoteHeight = i.getHeight(null);
            synchronized (frameLock) {
                g.drawImage(i, 0, 0, width, height, 0, 0, remoteWidth, remoteHeight, null);
                drawNI();
            }
            if (uploadScheduled.compareAndSet(false, true)) {
                mcc.execute(() -> {
                    uploadScheduled.set(false);
                    try {
                        synchronized (frameLock) {
                            uploadFrame(mcc);
                        }
                    } catch (Exception e) {
                        logger.error("could not upload the vnc frame", e);
                    }
                });
            }
        });

        while (retry < 10) {
            try {
                logger.info("vnc try to connect: " + retry);
                client.start(host, port);
                logger.info("vnc started : " + retry);
                break;
            } catch (IllegalArgumentException e) {
                logger.info("error: " + e);
                retry++;
                if (client.isRunning())
                    client.stop();
            }
        }
    }

    int retry;

    /**
     * Closes the VNC session. Vernacular runs its two event loops on threads that are not
     * daemons, so leaving them behind keeps the JVM alive after Minecraft's main loop ends
     * until the client shutdown watchdog gives up and kills the process.
     */
    public void disconnect() {
        stopping = true;
        try {
            if (client != null && client.isRunning()) {
                logger.info("stopping vnc client");
                client.stop();
            }
        } catch (Exception e) {
            logger.error("could not stop the vnc client", e);
        }
    }

    /**
     * Publishes the latest frame to the GPU. There is one VNC session per client, so the
     * texture is registered under a single fixed id rather than one per player: the id has
     * to stay valid across re-logins, and the player's uuid does not.
     * <p>
     * Must run on the render thread.
     */
    private void uploadFrame(Minecraft mcc) {
        if (lastTexture == null) {
            // creates the texture and uploads the first frame
            lastTexture = TextureResources.from2dImage(() -> "pc_screen", ni);
            Identifier id = Identifier.fromNamespaceAndPath(PCMod.MODID, "pc_screen");
            mcc.getTextureManager().registerProvider(id, new ExternalTextureProvider(lastTexture));
            PCModClient.screenTexture = id;
logger.info("screen texture registered: " + id);
        } else {
            ni.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), lastTexture.texture());
        }
    }

    private void drawNI() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Object elements = raster.getDataElements(x, y, (Object) null);

                int red = colorModel.getRed(elements);
                int green = colorModel.getGreen(elements);
                int blue = colorModel.getBlue(elements);
                int out = 255 << 24 | blue << 16 | green << 8 | red;

                ni.setPixelABGR(x, y, out);
            }
        }
    }
}
