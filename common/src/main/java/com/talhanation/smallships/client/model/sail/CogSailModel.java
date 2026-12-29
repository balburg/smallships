package com.talhanation.smallships.client.model.sail;

/** Cog: one plain square sail. */
public class CogSailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Square(-0.1F, 9.2F, 4.3F, 2.9F, 3.05F, 1.35F);

    public CogSailModel() {
        super(MAIN);
    }
}
