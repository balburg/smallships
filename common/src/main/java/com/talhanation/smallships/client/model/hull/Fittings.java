package com.talhanation.smallships.client.model.hull;

import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;

/** What stands on the decks of the timber built ships. Points are the foot of each piece, in the {@link ShipFrame}. */
public final class Fittings {
    private Fittings() {
    }

    /** A gilded lantern on a post; y is the foot of the lamp. */
    public static void lantern(HullBuilder group, float x, float y, float z, float post) {
        group.box(HullMaterial.DARK, x - 0.05F, y - post, z - 0.05F, x + 0.05F, y, z + 0.05F);
        group.box(HullMaterial.LIGHT, x - 0.18F, y, z - 0.18F, x + 0.18F, y + 0.42F, z + 0.18F);
        group.box(HullMaterial.GOLD, x - 0.23F, y + 0.4F, z - 0.23F, x + 0.23F, y + 0.52F, z + 0.23F);
        group.box(HullMaterial.GOLD, x - 0.23F, y - 0.05F, z - 0.23F, x + 0.23F, y + 0.03F, z + 0.23F);
    }

    /** A window in a stern that faces aft. */
    public static void window(HullBuilder group, float x, float y, float z, float half, float height) {
        group.box(HullMaterial.DARK, x - 0.05F, y, z - half - 0.07F, x + 0.03F, y + height, z + half + 0.07F);
        group.box(HullMaterial.LIGHT, x - 0.08F, y + 0.07F, z - half, x, y + height - 0.07F, z + half);
    }

    public static void barrel(HullBuilder group, float x, float y, float z) {
        group.box(HullMaterial.MAST, x - 0.27F, y, z - 0.27F, x + 0.27F, y + 0.75F, z + 0.27F);
        group.box(HullMaterial.IRON, x - 0.3F, y + 0.12F, z - 0.3F, x + 0.3F, y + 0.19F, z + 0.3F);
        group.box(HullMaterial.IRON, x - 0.3F, y + 0.55F, z - 0.3F, x + 0.3F, y + 0.62F, z + 0.3F);
    }

    /** A bale of cloth with a rope around it, from its corner. */
    public static void bale(HullBuilder group, float x, float y, float z, float length, float height, float width) {
        float middle = x + length / 2.0F;
        group.box(HullMaterial.DECK, x, y, z, x + length, y + height, z + width);
        group.box(HullMaterial.ROPE, middle - 0.05F, y, z - 0.02F, middle + 0.05F, y + height + 0.03F, z + width + 0.02F);
    }

    /** A sea chest, from its corner. */
    public static void chest(HullBuilder group, float x, float y, float z) {
        group.box(HullMaterial.MAST, x, y, z, x + 0.5F, y + 0.42F, z + 0.8F);
        group.box(HullMaterial.DARK, x - 0.04F, y + 0.4F, z - 0.04F, x + 0.54F, y + 0.58F, z + 0.84F);
        group.box(HullMaterial.GOLD, x + 0.5F, y + 0.28F, z + 0.33F, x + 0.56F, y + 0.48F, z + 0.47F);
    }

    public static void hatch(HullBuilder group, float aft, float fore, float half, float y) {
        group.box(HullMaterial.DARK, aft, y, -half, fore, y + 0.12F, half);
        for (float x = aft + 0.12F; x < fore - 0.15F; x += 0.3F) {
            group.box(HullMaterial.MAST, x, y + 0.1F, -half + 0.1F, x + 0.15F, y + 0.17F, half - 0.1F);
        }
    }

    public static void anchors(HullBuilder group, float x, float y, float z) {
        group.boxes(HullMaterial.IRON, x - 0.05F, y, z - 0.05F, x + 0.05F, y + 1.3F, z + 0.05F);
        group.boxes(HullMaterial.IRON, x - 0.38F, y - 0.05F, z - 0.06F, x + 0.38F, y + 0.07F, z + 0.06F);
        group.boxes(HullMaterial.DARK, x - 0.2F, y + 1.12F, z - 0.05F, x + 0.2F, y + 1.2F, z + 0.05F);
    }

    /** The lid of a gun port, hauled up. */
    public static void portLid(HullBuilder group, float x, float y, float half) {
        group.beams(HullMaterial.PAINT, x - 0.3F, y + 0.13F, half + 0.3F, x + 0.3F, y + 0.13F, half + 0.3F, 0.5F, 0.07F);
    }

    /** Boards, a rail and merlons along both sides of a wooden castle. */
    public static void battlement(HullBuilder castle, Edge[] outline, float y) {
        castle.walls(HullMaterial.PLANK, outline, y, y + 0.72F, 0.0F, 0.12F);
        castle.walls(HullMaterial.DARK, outline, y + 0.68F, y + 0.82F, 0.0F, 0.17F);
        for (int i = 0; i < outline.length - 1; i++) {
            Edge a = outline[i];
            Edge b = outline[i + 1];
            int merlons = Math.max(1, Math.round((b.x() - a.x()) / 0.8F));
            for (int merlon = 0; merlon < merlons; merlon++) {
                float from = (merlon + 0.2F) / merlons;
                float to = (merlon + 0.75F) / merlons;
                castle.beams(HullMaterial.PLANK,
                        a.x() + (b.x() - a.x()) * from, y + 1.02F, a.half() + (b.half() - a.half()) * from,
                        a.x() + (b.x() - a.x()) * to, y + 1.02F, a.half() + (b.half() - a.half()) * to, 0.12F, 0.42F);
            }
        }
    }

    /** The same across the end of a castle. */
    public static void breastwork(HullBuilder castle, float x, float half, float y) {
        castle.box(HullMaterial.PLANK, x - 0.06F, y, -half, x + 0.06F, y + 0.72F, half);
        castle.box(HullMaterial.DARK, x - 0.09F, y + 0.68F, -half, x + 0.09F, y + 0.82F, half);
        int merlons = Math.max(2, Math.round(half * 2.0F / 0.8F));
        float width = 2.0F * half / merlons;
        for (int merlon = 0; merlon < merlons; merlon++) {
            castle.box(HullMaterial.PLANK, x - 0.06F, y + 0.8F, -half + width * (merlon + 0.22F), x + 0.06F, y + 1.23F, -half + width * (merlon + 0.78F));
        }
    }

    /** A pole for the mast banner, which is drawn on its own. */
    public static void flagPole(HullBuilder rigging, float x, float y0, float y1) {
        rigging.box(HullMaterial.DARK, x - 0.05F, y0, -0.05F, x + 0.05F, y1, 0.05F);
    }

    /** The yard of a square sail; half is that of the head of the sail. */
    public static void yard(HullBuilder rigging, float x, float y, float half) {
        rigging.box(HullMaterial.MAST, x + 0.1F, y - 0.1F, -half - 0.35F, x + 0.3F, y + 0.1F, half + 0.35F);
    }
}
