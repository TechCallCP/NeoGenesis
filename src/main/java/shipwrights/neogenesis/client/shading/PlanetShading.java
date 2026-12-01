package shipwrights.neogenesis.client.shading;

import com.mojang.logging.LogUtils;

import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3d;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector2d;
import org.joml.Vector2dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3i;
import org.slf4j.Logger;

import shipwrights.neogenesis.math.AAPlane;
import shipwrights.neogenesis.math.OBB;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class PlanetShading {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Transform world points into the local space of an OBB - manual implementation */
    public static Vector3d worldToLocal(Vector3dc worldPoint, OBB obb) {
        // Step 1: Translate to move OBB center to origin
        Vector3d translated = new Vector3d(worldPoint).sub(obb.center());

        // Step 2: Rotate by inverse of OBB orientation using MATRIX instead of quaternion
        Quaterniond inverseOrientation = new Quaterniond(obb.orientation()).invert();
        Matrix3d rotMatrix = new Matrix3d().set(inverseOrientation);

        Vector3d result = new Vector3d();
        rotMatrix.transform(translated, result);

        return result;
    }

    /** Transform world points into the local space of an OBB */
    public static Matrix4dc obbToLocal(OBB obb) {
        return new Matrix4d()
                .translate(new Vector3d(obb.center()).negate())
                .rotate(new Quaterniond(obb.orientation()).conjugate());
    }

    /** Get OBB1 planes facing the reference point in local space */
    public static List<AAPlane> getFacingPlanes(OBB obb, Vector3dc referencePoint) {
        List<AAPlane> planes = new ArrayList<>();
        Vector3d refLocal = worldToLocal(referencePoint, obb);

        Object aabb = obb.localAabb();

        for (int axis = 0; axis < 3; axis++) {
            // Check min face
            {
                double pos = getMinAxis(aabb, axis);
                Vector3d normal = new Vector3d();
                normal.setComponent(axis, -1);

                Vector3d faceCenter = new Vector3d(0, 0, 0);
                faceCenter.setComponent(axis, pos);

                Vector3d toRef = new Vector3d(refLocal).sub(faceCenter);

                double dot = normal.dot(toRef);
                if (dot > 0) {
                    planes.add(new AAPlane(new Vector3i(
                            (int) normal.x, (int) normal.y, (int) normal.z), pos));
                }
            }

            // Check max face
            {
                double pos = getMaxAxis(aabb, axis);
                Vector3d normal = new Vector3d();
                normal.setComponent(axis, 1);

                Vector3d faceCenter = new Vector3d(0, 0, 0);
                faceCenter.setComponent(axis, pos);

                Vector3d toRef = new Vector3d(refLocal).sub(faceCenter);

                double dot = normal.dot(toRef);
                if (dot > 0) {
                    planes.add(new AAPlane(new Vector3i(
                            (int) normal.x, (int) normal.y, (int) normal.z), pos));
                }
            }
        }
        return planes;
    }

    /** Project a ray from rayOrigin->rayTarget onto a plane in OBB1 local space, return Vector2dc (plane-space coordinates) */
    @SuppressWarnings("SuspiciousNameCombination")
    public static @Nullable Vector2dc intersectRayWithPlane(Vector3dc rayOrigin, Vector3dc rayTarget, AAPlane plane) {
        Vector3d origin = new Vector3d(rayOrigin);
        Vector3d target = new Vector3d(rayTarget);
        Vector3d dir = target.sub(origin, new Vector3d()).normalize();

        Vector3d normal = new Vector3d(plane.normal().x(), plane.normal().y(), plane.normal().z());
        double denom = normal.dot(dir);

        if (Math.abs(denom) < 1e-8) return null;

        double t = (plane.position() - normal.dot(origin)) / denom;
        if (t < 0) return null;

        Vector3d hit = origin.add(dir.mul(t, new Vector3d()));

        if (plane.normal().x() != 0) return new Vector2d(hit.y, hit.z);
        if (plane.normal().y() != 0) return new Vector2d(hit.x, hit.z);
        return new Vector2d(hit.x, hit.y);
    }

    /** Transform a local plane to world space */
    private static class WorldPlane {
        final Vector3d normal;
        final Vector3d point;

        WorldPlane(Vector3d normal, Vector3d point) {
            this.normal = normal;
            this.point = point;
        }
    }

    private static WorldPlane planeToWorld(AAPlane localPlane, OBB obb) {
        Vector3d localNormal = new Vector3d(localPlane.normal().x(), localPlane.normal().y(), localPlane.normal().z());
        Vector3d worldNormal = new Vector3d(localNormal).rotate(obb.orientation()).normalize();

        Vector3d localPoint = new Vector3d();
        if (localPlane.normal().x() != 0) {
            localPoint.x = localPlane.position();
        } else if (localPlane.normal().y() != 0) {
            localPoint.y = localPlane.position();
        } else {
            localPoint.z = localPlane.position();
        }

        Vector3d worldPoint = new Vector3d(localPoint).rotate(obb.orientation()).add(obb.center());

        return new WorldPlane(worldNormal, worldPoint);
    }

    /** Intersect ray with plane in WORLD space, return world intersection point */
    private static Vector3d intersectRayWithPlaneWorld(Vector3dc rayOrigin, Vector3dc rayTarget, WorldPlane plane) {
        Vector3d origin = new Vector3d(rayOrigin);
        Vector3d target = new Vector3d(rayTarget);
        Vector3d dir = new Vector3d(target).sub(origin).normalize();

        double denom = plane.normal.dot(dir);
        if (Math.abs(denom) < 1e-8) return null;

        Vector3d toPlane = new Vector3d(plane.point).sub(origin);
        double t = toPlane.dot(plane.normal) / denom;

        if (t < 0) return null;

        return origin.add(new Vector3d(dir).mul(t));
    }

    /** Main function: project OBB2 onto OBB1 planes - WORLD SPACE VERSION */
    public static Map<AAPlane, List<Vector2dc>> projectOBB2OntoOBB1Planes(OBB obb1, OBB obb2, Vector3dc referencePoint) {
        Map<AAPlane, List<Vector2dc>> result = new HashMap<>();
        Vector3dc[] obb2Corners = obb2.getCorners();

        List<AAPlane> facingPlanes = getFacingPlanes(obb1, referencePoint);

        for (AAPlane localPlane : facingPlanes) {
            WorldPlane worldPlane = planeToWorld(localPlane, obb1);

            List<Vector2dc> hits = new ArrayList<>();

            for (Vector3dc cornerWorld : obb2Corners) {
                Vector3d hitWorld = intersectRayWithPlaneWorld(referencePoint, cornerWorld, worldPlane);

                if (hitWorld != null) {
                    Vector3d hitLocal = worldToLocal(hitWorld, obb1);

                    Vector2dc hit2d = localPoint3DToPlane2D(hitLocal, localPlane);
                    if (hit2d != null) {
                        hits.add(hit2d);
                    }
                }
            }

            result.put(localPlane, hits);
        }

        return result;
    }

    /** Convert a 3D point in local space to 2D coordinates on a plane */
    private static Vector2dc localPoint3DToPlane2D(Vector3d point3D, AAPlane plane) {
        if (plane.normal().x() != 0) {
            return new Vector2d(point3D.y, point3D.z);
        } else if (plane.normal().y() != 0) {
            return new Vector2d(point3D.x, point3D.z);
        } else {
            return new Vector2d(point3D.x, point3D.y);
        }
    }

    private static double getMinAxis(Object aabb, int axis) {
        if (aabb instanceof AABB mBox) {
            return switch (axis) {
                case 0 -> mBox.minX;
                case 1 -> mBox.minY;
                case 2 -> mBox.minZ;
                default -> 0.0;
            };
        }
        if (aabb != null) {
            try {
                Method m = aabb.getClass().getMethod("getMin", int.class);
                return (double) m.invoke(aabb, axis);
            } catch (Exception e) {
                try {
                    Method m = aabb.getClass().getMethod("min", int.class);
                    return (double) m.invoke(aabb, axis);
                } catch (Exception ignored) {
                }
            }
        }
        return 0.0;
    }

    private static double getMaxAxis(Object aabb, int axis) {
        if (aabb instanceof AABB mBox) {
            return switch (axis) {
                case 0 -> mBox.maxX;
                case 1 -> mBox.maxY;
                case 2 -> mBox.maxZ;
                default -> 0.0;
            };
        }
        if (aabb != null) {
            try {
                Method m = aabb.getClass().getMethod("getMax", int.class);
                return (double) m.invoke(aabb, axis);
            } catch (Exception e) {
                try {
                    Method m = aabb.getClass().getMethod("max", int.class);
                    return (double) m.invoke(aabb, axis);
                } catch (Exception ignored) {
                }
            }
        }
        return 0.0;
    }
}
