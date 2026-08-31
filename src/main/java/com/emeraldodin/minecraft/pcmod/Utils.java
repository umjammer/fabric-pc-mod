package com.emeraldodin.minecraft.pcmod;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class Utils {
    public static Quaternionf lookAt(Vec3 src, Vec3 dest) {
        Vec3 forward = new Vec3(0, 0, 1);
        Vec3 fwd = src.subtract(dest).normalize();
        double dot = forward.dot(fwd);
        Vec3 up = new Vec3(0, 1, 0);
        if (Math.abs(dot - (-1.0f)) < 0.000001f) {
            return new Quaternionf((float) up.x, (float) up.y, (float) up.z, 3.1415926535897932f);
        }
        if (Math.abs(dot - (1.0f)) < 0.000001f) {
            return new Quaternionf();
        }

        double rotAngle = Math.acos(dot);
        Vec3 rotAxis = forward.cross(fwd).normalize();
        return createFromAxisAngle(rotAxis, rotAngle);
    }

    public static Quaternionf createFromAxisAngle(Vec3 axis, double angle) {
        double halfAngle = angle * .5;
        float s = (float) Math.sin(halfAngle);
        return new Quaternionf((float) axis.x * s, (float) axis.y * s, (float) axis.z * s, (float) Math.cos(halfAngle));
    }
}
