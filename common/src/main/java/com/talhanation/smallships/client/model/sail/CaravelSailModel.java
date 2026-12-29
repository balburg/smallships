package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Caravel: two tall lateen sails. */
public class CaravelSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Lateen(
            new Vector3f(5.6F, 3.4F, 0.25F), new Vector3f(-1.6F, 12.0F, 0.25F), new Vector3f(-1.9F, 4.2F, 0.25F), 0.8F);
    private static final ClothSail MIZZEN = new ClothSail.Lateen(
            new Vector3f(-1.5F, 4.5F, 0.22F), new Vector3f(-6.2F, 9.8F, 0.22F), new Vector3f(-6.5F, 5.2F, 0.22F), 0.4F);

    public CaravelSailModel() {
        super(MAIN, MIZZEN);
    }
}
