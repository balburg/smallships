package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Hulk: one great square sail, and a small lateen over the stern castle. */
public class HulkSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Square(-0.5F, 10.4F, 4.5F, 3.6F, 3.8F, 1.6F);
    private static final ClothSail MIZZEN = new ClothSail.Lateen(
            new Vector3f(-3.7F, 4.9F, 0.2F), new Vector3f(-7.0F, 8.9F, 0.2F), new Vector3f(-7.2F, 5.5F, 0.2F), 0.35F);

    public HulkSailModel() {
        super(MAIN, MIZZEN);
    }
}
