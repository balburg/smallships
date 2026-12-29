package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Galleon: two square sails on the main and fore mast, a lateen on the mizzen. */
public class GalleonSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Square(0.0F, 9.9F, 5.06F, 3.96F, 4.18F, 1.9F);
    public static final ClothSail FORE = new ClothSail.Square(5.64F, 9.35F, 5.61F, 3.08F, 3.3F, 1.55F);
    private static final ClothSail MAIN_TOP = new ClothSail.Square(0.0F, 14.3F, 11.44F, 2.53F, 3.3F, 1.2F);
    private static final ClothSail FORE_TOP = new ClothSail.Square(5.64F, 12.65F, 10.67F, 1.98F, 2.64F, 0.95F);
    private static final ClothSail MIZZEN = new ClothSail.Lateen(
            new Vector3f(-3.84F, 7.26F, 0.24F), new Vector3f(-9.12F, 13.42F, 0.24F), new Vector3f(-9.48F, 8.36F, 0.24F), 0.44F);

    public GalleonSailModel() {
        super(MAIN, FORE, MAIN_TOP, FORE_TOP, MIZZEN);
    }
}
