package io.wexshuq.spite.utils.render;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldToScreenTest {
    private static final float EPSILON = 0.001f;

    private static Matrix4f perspective() {
        return new Matrix4f().setPerspective((float) Math.toRadians(90), 2f, 100f, Camera.PROJECTION_Z_NEAR);
    }

    private final WorldToScreen projection = new WorldToScreen(Vec3.ZERO, perspective(), 100, 800, 400);

    @Test
    void mapsWorldToTopLeftScreenCoordinates() {
        assertEquals(new WorldToScreen.Point(400, 200), projection.project(new Vec3(0, 0, -2)));
        var point = projection.project(new Vec3(1, 1, -2));
        assertNotNull(point);
        assertEquals(500, point.x(), EPSILON);
        assertEquals(100, point.y(), EPSILON);
    }

    @Test
    void preservesSubBlockOffsetsAtWorldBorderWithRotatedCamera() {
        Vec3 camera = new Vec3(29_000_000, 63, 29_000_000);
        var rotated = new WorldToScreen(camera, perspective().rotateY((float) Math.PI / 2), 100, 800, 400);
        var point = rotated.project(camera.add(2, 0, 0.25));
        assertNotNull(point);
        assertEquals(425, point.x(), EPSILON);
        assertEquals(200, point.y(), EPSILON);
    }

    @Test
    void rejectsPointsOutsideFrustum() {
        assertNull(projection.project(Vec3.ZERO));
        assertNull(projection.project(new Vec3(0, 0, 1)));
        assertNull(projection.project(new Vec3(0, 0, -0.01)));
        assertNull(projection.project(new Vec3(0, 0, -101)));
        assertNull(projection.project(new Vec3(3, 0, -1)));
        assertNull(projection.project(new Vec3(0, 2, -1)));
    }

    @Test
    void projectsBoxAndClipsAtScreenEdge() {
        var bounds = projection.project(new AABB(1, -1, -4, 5, 1, -2));
        assertNotNull(bounds);
        assertEquals(450, bounds.left(), EPSILON);
        assertEquals(100, bounds.top(), EPSILON);
        assertEquals(800, bounds.right(), EPSILON);
        assertEquals(300, bounds.bottom(), EPSILON);
    }

    @Test
    void includesNearPlaneIntersectionsForBoxCrossingCameraPlane() {
        var bounds = projection.project(new AABB(0.01, -0.01, -1, 0.02, 0.01, 1));
        assertNotNull(bounds);
        assertEquals(402, bounds.left(), EPSILON);
        assertEquals(480, bounds.right(), EPSILON);
        assertEquals(160, bounds.top(), EPSILON);
        assertEquals(240, bounds.bottom(), EPSILON);
    }

    @Test
    void skipsBoxesOutsideViewAndAroundCamera() {
        assertNull(projection.project(new AABB(-1, -1, 1, 1, 1, 3)));
        assertNull(projection.project(new AABB(-1, -1, -200, 1, 1, -101)));
        assertNull(projection.project(new AABB(-1, -1, -1, 1, 1, 1)));
        assertNull(projection.project(new AABB(10, -1, -2, 11, 1, -1)));
    }
}
