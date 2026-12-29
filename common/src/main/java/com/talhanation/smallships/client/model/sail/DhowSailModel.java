package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Dhow: two settee sails, lateens whose front corner is cut off. */
public class DhowSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Quad(
            new Vector3f(5.9F, 4.3F, 0.24F), new Vector3f(-1.0F, 11.4F, 0.24F), new Vector3f(-1.4F, 3.9F, 0.24F), new Vector3f(5.6F, 3.3F, 0.24F), 0.8F);
    private static final ClothSail MIZZEN = new ClothSail.Quad(
            new Vector3f(0.2F, 4.9F, 0.22F), new Vector3f(-5.2F, 10.2F, 0.22F), new Vector3f(-5.6F, 5.0F, 0.22F), new Vector3f(-0.1F, 4.2F, 0.22F), 0.55F);

    public DhowSailModel() {
        super(MAIN, MIZZEN);
    }
}
