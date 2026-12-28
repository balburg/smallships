package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Carrack: square sails on the main and fore mast, a lateen on the mizzen. */
public class CarrackSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Square(0.2F, 10.1F, 4.2F, 3.3F, 3.5F, 1.55F);
    private static final ClothSail FORE = new ClothSail.Square(4.9F, 9.2F, 5.1F, 2.0F, 2.2F, 1.0F);
    private static final ClothSail MIZZEN = new ClothSail.Lateen(
            new Vector3f(-3.0F, 5.9F, 0.2F), new Vector3f(-6.9F, 10.6F, 0.2F), new Vector3f(-7.1F, 6.6F, 0.2F), 0.4F);

    public CarrackSailModel() {
        super(MAIN, FORE, MIZZEN);
    }
}
