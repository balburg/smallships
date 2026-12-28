package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** War galley: two lateen sails, the bigger one amidships. */
public class WarGalleySailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Lateen(
            new Vector3f(3.3F, 3.6F, 0.25F), new Vector3f(-3.9F, 11.2F, 0.25F), new Vector3f(-4.1F, 4.1F, 0.25F), 0.9F);
    private static final ClothSail FORE = new ClothSail.Lateen(
            new Vector3f(7.0F, 3.7F, 0.25F), new Vector3f(2.6F, 8.9F, 0.25F), new Vector3f(2.0F, 4.6F, 0.25F), 0.5F);

    public WarGalleySailModel() {
        super(MAIN, FORE);
    }
}
