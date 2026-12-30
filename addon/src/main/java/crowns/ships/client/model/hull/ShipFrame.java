package crowns.ships.client.model.hull;

import crowns.ships.entity.CrownShip;
import org.joml.Vector3f;

/**
 * The frame the timber built ships are measured in, and the way from
 * there into the model space of the {@code ShipRenderer}.
 *
 * Ship frame: blocks. x runs along the keel and is positive towards the bow,
 * y is the height above the WATERLINE, z is positive to starboard. Hull, sails
 * and banners all share it, so a sail can hang exactly on the yard that belongs
 * to the hull model.
 */
public final class ShipFrame {
    /** Height of the waterline above the entity position of a floating ship with the usual 1.25 box. */
    public static final float WATERLINE = 0.81F;
    /** What the renderer lifts the model by, see the {@code render} of the ship renderers. */
    public static final float RENDER_LIFT = CrownShip.RENDER_LIFT;
    /** Model units per block: 16, less the 1.3 the ShipRenderer scales the model up by. */
    public static final float UNITS = 16.0F / 1.3F;

    private ShipFrame() {
    }

    /** A point of the ship frame in model units. */
    public static Vector3f toModel(float x, float y, float z) {
        return new Vector3f(-x * UNITS, (RENDER_LIFT - WATERLINE - y) * UNITS, z * UNITS);
    }

    public static Vector3f toModel(Vector3f point) {
        return toModel(point.x, point.y, point.z);
    }

    /**
     * Angles for a ModelPart whose axes shall point along the given directions
     * of model space. ModelPart turns around z, then y, then x.
     *
     * @return the x, y and z rotation
     */
    public static Vector3f angles(Vector3f axisX, Vector3f axisY, Vector3f axisZ) {
        float sinY = -axisX.z;
        if (Math.abs(sinY) > 0.99999F) {
            return new Vector3f(0.0F, (float) Math.copySign(Math.PI / 2.0D, sinY), (float) Math.atan2(-axisY.x, axisY.y));
        }
        return new Vector3f(
                (float) Math.atan2(axisY.z, axisZ.z),
                (float) Math.asin(sinY),
                (float) Math.atan2(axisX.y, axisX.x));
    }
}
