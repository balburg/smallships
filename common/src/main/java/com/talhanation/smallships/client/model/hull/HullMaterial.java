package com.talhanation.smallships.client.model.hull;

/**
 * The materials of the timber atlas {@code textures/entity/ship/timber/<wood>.png}.
 * Every material is one horizontal band of the 256x256 texture that repeats
 * sideways, so a beam of any length finds its texture as long as its height and
 * depth together stay within the band.
 */
public enum HullMaterial {
    PLANK, DECK, DARK, MAST, PAINT, GOLD, IRON, ROPE, LIGHT, AWNING;

    public static final int TEXTURE_SIZE = 256;
    public static final int BAND_HEIGHT = 25;

    public int bandStart() {
        return this.ordinal() * BAND_HEIGHT;
    }
}
