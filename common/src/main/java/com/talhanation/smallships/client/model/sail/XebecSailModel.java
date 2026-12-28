package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Xebec: three lateen sails, the biggest amidships. */
public class XebecSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Lateen(
            new Vector3f(3.0F, 3.4F, 0.25F), new Vector3f(-3.1F, 11.8F, 0.25F), new Vector3f(-3.3F, 4.4F, 0.25F), 0.8F);
    private static final ClothSail FORE = new ClothSail.Lateen(
            new Vector3f(8.2F, 3.6F, 0.25F), new Vector3f(2.9F, 9.8F, 0.25F), new Vector3f(2.2F, 4.0F, 0.25F), 0.7F);
    private static final ClothSail MIZZEN = new ClothSail.Lateen(
            new Vector3f(-2.6F, 4.2F, 0.22F), new Vector3f(-6.6F, 9.0F, 0.22F), new Vector3f(-6.9F, 5.2F, 0.22F), 0.4F);

    public XebecSailModel() {
        super(MAIN, FORE, MIZZEN);
    }
}
