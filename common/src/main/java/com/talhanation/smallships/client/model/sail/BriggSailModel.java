package com.talhanation.smallships.client.model.sail;

import org.joml.Vector3f;

/** Brigg: two square sails on each mast, a gaff sail behind them and a jib before. */
public class BriggSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Square(-1.5F, 8.1F, 4.2F, 2.7F, 2.9F, 1.2F);
    public static final ClothSail FORE = new ClothSail.Square(2.7F, 8.1F, 4.2F, 2.7F, 2.9F, 1.2F);
    private static final ClothSail MAIN_TOP = new ClothSail.Square(-1.5F, 11.6F, 8.7F, 1.9F, 2.4F, 0.85F);
    private static final ClothSail FORE_TOP = new ClothSail.Square(2.7F, 11.0F, 8.7F, 1.9F, 2.4F, 0.85F);
    private static final ClothSail SPANKER = new ClothSail.Quad(
            new Vector3f(-1.75F, 7.1F, 0.0F), new Vector3f(-5.1F, 8.85F, 0.0F), new Vector3f(-6.2F, 3.6F, 0.0F), new Vector3f(-1.75F, 3.35F, 0.0F), 0.45F);
    private static final ClothSail JIB = new ClothSail.Lateen(
            new Vector3f(9.3F, 4.6F, 0.0F), new Vector3f(3.4F, 9.6F, 0.0F), new Vector3f(4.9F, 4.1F, 0.1F), 0.3F);

    public BriggSailModel() {
        super(MAIN, FORE, MAIN_TOP, FORE_TOP, SPANKER, JIB);
    }
}
