package com.daworld.hollowvoid.rift;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * A chain of segments (a tentacle), posed by per-segment rotations: the same maths as tools/unmade_mock.py, so the
 * server's hit boxes and attacks line up with what the client draws.
 *
 * Model frame = the bedrock/mock frame: y up, the front is -z, units are texels (1/16 block at scale 1).
 * A rotation (rx, ry, rz) in degrees applies x first, then y, then z, about the segment's base.
 */
public final class Chain {
    public final Vector3f[] joints;     // joints[i] = base of segment i; joints[n] = the tip
    public final Matrix3f[] frames;     // the orientation of each segment

    private Chain(int n) { joints = new Vector3f[n + 1]; frames = new Matrix3f[n]; }

    public static Chain of(float[] rx, float[] ry, float[] rz, float segLen) {
        int n = rx.length;
        Chain c = new Chain(n);
        Matrix3f m = new Matrix3f();
        Vector3f p = new Vector3f();
        for (int i = 0; i < n; i++) {
            m.mul(new Matrix3f().rotateZ(rad(rz[i])).rotateY(rad(ry == null ? 0 : ry[i])).rotateX(rad(rx[i])));
            c.frames[i] = new Matrix3f(m);
            c.joints[i] = new Vector3f(p);
            p.add(m.transform(new Vector3f(0, segLen, 0)));
        }
        c.joints[n] = new Vector3f(p);
        return c;
    }

    /** the point a fraction f (0..1) along segment i */
    public Vector3f along(int i, float f) { return new Vector3f(joints[i]).lerp(joints[i + 1], f); }

    static float rad(float deg) { return deg * (float) Math.PI / 180f; }

    /**
     * A model-frame point (texels) to a world offset (blocks) from an entity drawn with body yaw `yawDeg` at `scale`,
     * the way GeoEntityRenderer draws it (turned by 180 - yaw; the model's front, -z, looks where the entity looks).
     */
    public static Vec3 toWorld(Vector3f b, float yawDeg, float scale) {
        double t = Math.toRadians(yawDeg), c = Math.cos(t), s = Math.sin(t), k = scale / 16.0;
        return new Vec3((b.x * c + b.z * s) * k, b.y * k, (b.x * s - b.z * c) * k);
    }

    /** the world direction an entity with body yaw `yawDeg` faces (the model's -z) */
    public static Vec3 front(float yawDeg) {
        double t = Math.toRadians(yawDeg);
        return new Vec3(-Math.sin(t), 0, Math.cos(t));
    }

    /** body yaw that makes an entity at `from` face `to` */
    public static float yawTo(Vec3 from, Vec3 to) {
        return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
    }

    public static float ease(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }
    public static float lerp(float a, float b, float k) { return a + (b - a) * k; }
}
