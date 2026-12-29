package com.talhanation.smallships.client.model.sail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;
import org.joml.Vector3f;

/**
 * The surface of one sail as a formula instead of as boxes, in the
 * {@link ShipFrame}. The sail model draws it and the sail banner model lies on
 * it, so heraldry and canvas can never come apart.
 */
public abstract class ClothSail {
    /** The canvas texture is a 64x64 field in the right half of the sail textures. */
    private static final float TEXTURE_U = 0.5F;
    private static final float TEXTURE_WIDTH = 128.0F;
    private static final float TEXTURE_HEIGHT = 64.0F;
    private static final int COLUMNS = 8;
    private static final int ROWS = 8;
    private static final float THICKNESS = 0.03F;

    /**
     * @param set how far the sail is set, 0 (furled) to 1 (full)
     * @param u   0 to 1 across the sail
     * @param v   0 at the yard to 1 at the foot
     */
    public abstract Vector3f point(float set, float u, float v);

    /**
     * Where a point of the sail banner lies on the cloth.
     *
     * @param across 0 to 1 from the side the banner starts on
     * @param down   0 to 1 from the top of the banner
     * @return u and v of the point, or null while that part of the cloth is not set
     */
    @Nullable
    public abstract Vector2f bannerPoint(float set, float across, float down);

    /** Both ends of the yard, where the furled part of the cloth is stowed. */
    protected abstract Vector3f yardEnd(boolean first);

    /** The side of the surface that is lit as its front, for a point on it, in ship frame. */
    public Vector3f normal(float set, float u, float v) {
        final float step = 0.02F;
        Vector3f across = this.point(set, Math.min(1.0F, u + step), v).sub(this.point(set, Math.max(0.0F, u - step), v));
        Vector3f down = this.point(set, u, Math.min(1.0F, v + step)).sub(this.point(set, u, Math.max(0.0F, v - step)));
        return down.cross(across).normalize();
    }

    void render(float set, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        Brush brush = new Brush(poseStack.last(), consumer, packedLight, packedOverlay, red, green, blue, alpha);
        if (set < 1.0F) this.renderBundle(set, brush);
        if (set <= 0.0F) return;

        // the cloth keeps its weave: rows that are not set yet are not drawn at all
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                float u0 = (float) column / COLUMNS;
                float u1 = (float) (column + 1) / COLUMNS;
                float v0 = (float) row / ROWS;
                float v1 = (float) (row + 1) / ROWS;
                Vector3f a = this.point(set, u0, v0);
                Vector3f b = this.point(set, u1, v0);
                Vector3f c = this.point(set, u1, v1);
                Vector3f d = this.point(set, u0, v1);
                Vector3f normal = this.normal(set, (u0 + u1) / 2.0F, (v0 + v1) / 2.0F);
                Vector3f lift = new Vector3f(normal).mul(THICKNESS);
                float s0 = TEXTURE_U + u0 * TEXTURE_U;
                float s1 = TEXTURE_U + u1 * TEXTURE_U;
                float t0 = v0 * set;
                float t1 = v1 * set;
                brush.quad(add(a, lift), add(b, lift), add(c, lift), add(d, lift), normal, s0, s1, t0, t1);
                normal.negate();
                lift.negate();
                brush.quad(add(b, lift), add(a, lift), add(d, lift), add(c, lift), normal, s1, s0, t0, t1);
            }
        }
    }

    /** The cloth that is not set, rolled up along the yard and tied in places. */
    private void renderBundle(float set, Brush brush) {
        final int sides = 6;
        final int lengths = 8;
        Vector3f from = this.yardEnd(true);
        Vector3f along = this.yardEnd(false).sub(from);
        Vector3f axis = new Vector3f(along).normalize();
        Vector3f side = Math.abs(axis.z) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 0.0F, 1.0F);
        Vector3f up = new Vector3f(axis).cross(side).normalize();
        float radius = 0.24F * (1.0F - set) + 0.05F;
        for (int i = 0; i < lengths; i++) {
            for (int j = 0; j < sides; j++) {
                float s0 = TEXTURE_U + 0.5F * i / lengths;
                float s1 = TEXTURE_U + 0.5F * (i + 1) / lengths;
                float t0 = (float) j / sides * 0.375F;
                float t1 = (float) (j + 1) / sides * 0.375F;
                double middle = (j + 0.5D) * 2.0D * Math.PI / sides;
                Vector3f normal = new Vector3f(side).mul((float) Math.cos(middle)).add(new Vector3f(up).mul((float) Math.sin(middle)));
                brush.quad(ring(from, along, side, up, radius, i, lengths, j, sides), ring(from, along, side, up, radius, i + 1, lengths, j, sides),
                        ring(from, along, side, up, radius, i + 1, lengths, j + 1, sides), ring(from, along, side, up, radius, i, lengths, j + 1, sides),
                        normal, s0, s1, t0, t1);
            }
        }
    }

    private static Vector3f ring(Vector3f from, Vector3f along, Vector3f side, Vector3f up, float radius, int length, int lengths, int corner, int corners) {
        double angle = corner * 2.0D * Math.PI / corners;
        // tied tight at every second station, and thin at both ends
        float bulge = length == 0 || length == lengths ? 0.35F : length % 2 == 0 ? 0.8F : 1.0F;
        return new Vector3f(along).mul((float) length / lengths).add(from)
                .add(new Vector3f(side).mul((float) Math.cos(angle) * radius * bulge))
                .add(new Vector3f(up).mul((float) Math.sin(angle) * radius * bulge));
    }

    private static Vector3f add(Vector3f a, Vector3f b) {
        return new Vector3f(a).add(b);
    }

    private record Brush(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f normal, float u0, float u1, float v0, float v1) {
            Vector3f turned = this.pose.normal().transform(new Vector3f(-normal.x, -normal.y, normal.z));
            this.vertex(a, turned, u0, v0);
            this.vertex(b, turned, u1, v0);
            this.vertex(c, turned, u1, v1);
            this.vertex(d, turned, u0, v1);
        }

        private void vertex(Vector3f point, Vector3f normal, float u, float v) {
            Vector3f model = ShipFrame.toModel(point).div(16.0F);
            this.pose.pose().transformPosition(model);
            this.consumer.vertex(model.x, model.y, model.z, this.red, this.green, this.blue, this.alpha,
                    // half a texel in, so that no cell samples its neighbour
                    Math.min(1.0F - 0.5F / TEXTURE_WIDTH, u), Math.min(1.0F - 0.5F / TEXTURE_HEIGHT, v), this.overlay, this.light, normal.x, normal.y, normal.z);
        }
    }

    /**
     * A square sail under a yard that lies across the ship, its belly towards
     * the bow. It is set by letting the cloth down from the yard.
     */
    public static class Square extends ClothSail {
        private final float x;
        private final float yard;
        private final float foot;
        private final float halfHead;
        private final float halfFoot;
        private final float belly;

        /**
         * @param x        position of the mast
         * @param yard     height of the yard
         * @param foot     height of the lower edge when fully set
         * @param halfHead half the width at the yard
         * @param halfFoot half the width at the lower edge
         * @param belly    how far the wind pushes the cloth out
         */
        public Square(float x, float yard, float foot, float halfHead, float halfFoot, float belly) {
            this.x = x;
            this.yard = yard;
            this.foot = foot;
            this.halfHead = halfHead;
            this.halfFoot = halfFoot;
            this.belly = belly;
        }

        @Override
        public Vector3f point(float set, float u, float v) {
            float side = u * 2.0F - 1.0F;
            float half = this.halfHead + (this.halfFoot - this.halfHead) * v * set;
            float push = this.belly * set * (float) Math.sin(Math.PI * v * 0.93D) * (1.0F - 0.35F * side * side);
            return new Vector3f(this.x + 0.3F + push, this.yard - 0.08F - (this.yard - this.foot) * v * set, side * half);
        }

        /** In the middle of the sail, twice as high as wide like every banner. */
        @Override
        public Vector2f bannerPoint(float set, float across, float down) {
            final float height = 0.84F;
            float drop = this.yard - this.foot;
            float halfWidth = drop * height / 4.0F / (this.halfHead + this.halfFoot);
            float v = 0.08F + height * down;
            return v > set ? null : new Vector2f(0.5F + (across * 2.0F - 1.0F) * halfWidth, v / set);
        }

        @Override
        protected Vector3f yardEnd(boolean first) {
            return new Vector3f(this.x + 0.3F, this.yard - 0.2F, first ? -this.halfHead : this.halfHead);
        }
    }

    /**
     * A three cornered lateen sail. Its yard rises from the tack at the bow to
     * the peak astern, and the clew is hauled in towards the yard to furl it.
     */
    public static class Lateen extends ClothSail {
        private final Vector3f tack;
        private final Vector3f peak;
        private final Vector3f clew;
        private final float belly;

        public Lateen(Vector3f tack, Vector3f peak, Vector3f clew, float belly) {
            this.tack = tack;
            this.peak = peak;
            this.clew = clew;
            this.belly = belly;
        }

        /** u runs along the yard from tack to peak, v from the yard to the edge that hangs free. */
        @Override
        public Vector3f point(float set, float u, float v) {
            Vector3f clew = new Vector3f(this.tack).lerp(this.peak, 0.5F).lerp(this.clew, set);
            float share = 0.03F + 0.95F * u;
            Vector3f head = new Vector3f(this.tack).lerp(this.peak, share);
            Vector3f foot = new Vector3f(this.tack).lerp(clew, share);
            Vector3f point = head.lerp(foot, v);
            point.z += 0.12F + this.belly * set * 0.8F * u * (float) Math.sin(Math.PI * v);
            point.y -= 0.05F;
            return point;
        }

        /**
         * Upright in the square corner astern, as large as the yard above allows.
         * A half furled lateen is all folds, so the banner only shows on a full one.
         */
        @Override
        public Vector2f bannerPoint(float set, float across, float down) {
            if (set < 1.0F) return null;
            float height = (this.peak.y - this.clew.y) * 0.5F;
            float x = this.clew.x + height * 0.12F + height * 0.5F * across;
            float y = this.clew.y + height * 1.16F - height * down;

            // take the point apart into its shares of the yard and of the foot
            float yardX = this.peak.x - this.tack.x;
            float yardY = this.peak.y - this.tack.y;
            float footX = this.clew.x - this.tack.x;
            float footY = this.clew.y - this.tack.y;
            float determinant = yardX * footY - yardY * footX;
            float alongYard = ((x - this.tack.x) * footY - (y - this.tack.y) * footX) / determinant;
            float alongFoot = (yardX * (y - this.tack.y) - yardY * (x - this.tack.x)) / determinant;
            float share = alongYard + alongFoot;
            return new Vector2f((share - 0.03F) / 0.95F, alongFoot / share);
        }

        @Override
        protected Vector3f yardEnd(boolean first) {
            return new Vector3f(this.tack).lerp(this.peak, first ? 0.04F : 0.96F).add(0.0F, -0.1F, 0.0F);
        }
    }

    /**
     * A four cornered fore-and-aft sail: a settee under its slanting yard, or
     * the sail between a gaff and a boom.
     */
    public static class Quad extends ClothSail {
        private final Vector3f headFore;
        private final Vector3f headAft;
        private final Vector3f footAft;
        private final Vector3f footFore;
        private final float belly;

        public Quad(Vector3f headFore, Vector3f headAft, Vector3f footAft, Vector3f footFore, float belly) {
            this.headFore = headFore;
            this.headAft = headAft;
            this.footAft = footAft;
            this.footFore = footFore;
            this.belly = belly;
        }

        /** u runs along the yard towards the stern, v from the yard to the foot. */
        @Override
        public Vector3f point(float set, float u, float v) {
            Vector3f head = new Vector3f(this.headFore).lerp(this.headAft, 0.02F + 0.96F * u);
            Vector3f foot = new Vector3f(this.footFore).lerp(this.footAft, u);
            Vector3f point = head.lerp(foot, v * set);
            point.z += this.belly * set * (float) Math.sin(Math.PI * v) * (0.35F + 0.65F * u);
            point.y -= 0.05F;
            return point;
        }

        /** Upright before the after edge. Only a full sail hangs flat enough to show it. */
        @Override
        public Vector2f bannerPoint(float set, float across, float down) {
            if (set < 1.0F) return null;
            float height = (this.headAft.y - this.footAft.y) * 0.5F;
            float x = this.footAft.x + height * (0.15F + 0.5F * across);
            float y = this.footAft.y + height * (1.2F - down);
            // the corners span a bilinear patch, which is turned around step by step
            Vector2f place = new Vector2f(0.8F, 0.5F);
            for (int step = 0; step < 6; step++) {
                Vector3f here = this.flat(place.x, place.y);
                final float delta = 0.01F;
                Vector3f alongU = this.flat(place.x + delta, place.y).sub(here).div(delta);
                Vector3f alongV = this.flat(place.x, place.y + delta).sub(here).div(delta);
                float missX = x - here.x;
                float missY = y - here.y;
                float determinant = alongU.x * alongV.y - alongU.y * alongV.x;
                place.x += (missX * alongV.y - missY * alongV.x) / determinant;
                place.y += (alongU.x * missY - alongU.y * missX) / determinant;
            }
            return place;
        }

        private Vector3f flat(float u, float v) {
            Vector3f head = new Vector3f(this.headFore).lerp(this.headAft, 0.02F + 0.96F * u);
            return head.lerp(new Vector3f(this.footFore).lerp(this.footAft, u), v);
        }

        @Override
        protected Vector3f yardEnd(boolean first) {
            return new Vector3f(this.headFore).lerp(this.headAft, first ? 0.04F : 0.96F).add(0.0F, -0.1F, 0.0F);
        }
    }
}
