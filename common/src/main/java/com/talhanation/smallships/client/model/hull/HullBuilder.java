package com.talhanation.smallships.client.model.hull;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Builds a hull out of timbers instead of out of a Blockbench export: every
 * method takes blocks in the {@link ShipFrame}, so the model reads like the
 * plan of the ship it was drawn from.
 */
public class HullBuilder {
    /**
     * One frame of the hull.
     *
     * @param x    where it stands along the keel
     * @param low  half the width at the keel
     * @param top  half the width at the rail
     * @param rail height of the rail
     */
    public record Section(float x, float low, float top, float rail) {
    }

    /** A point of a deck outline: position along the keel and half the width there. */
    public record Edge(float x, float half) {
    }

    /**
     * An opening for a cannon in both sides of the hull.
     *
     * @param x    its middle along the keel
     * @param sill height of its lower edge
     * @param head height of its upper edge; above the rail it is an embrasure, open to the sky
     */
    public record GunPort(float x, float sill, float head) {
        /** Half the width, enough for the barrel to be trained fore and aft. */
        private static final float HALF = 0.27F;

        private float aft() {
            return this.x - HALF;
        }

        private float fore() {
            return this.x + HALF;
        }
    }

    private final PartDefinition parent;
    private final Vector3f pivot;
    private int count;

    public HullBuilder(PartDefinition parent) {
        this(parent, new Vector3f());
    }

    private HullBuilder(PartDefinition parent, Vector3f pivot) {
        this.parent = parent;
        this.pivot = pivot;
    }

    /** A named part of the model, for whatever has to be hidden on its own. */
    public HullBuilder group(String name) {
        return new HullBuilder(this.parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO), this.pivot);
    }

    /** A named part that turns around the given point; coordinates stay those of the ship. */
    public HullBuilder group(String name, float x, float y, float z) {
        Vector3f point = ShipFrame.toModel(x, y, z);
        PartPose pose = PartPose.offset(point.x - this.pivot.x, point.y - this.pivot.y, point.z - this.pivot.z);
        return new HullBuilder(this.parent.addOrReplaceChild(name, CubeListBuilder.create(), pose), point);
    }

    /** An upright box between two corners. */
    public void box(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1) {
        float lengthX = Math.abs(x1 - x0);
        float lengthY = Math.abs(y1 - y0);
        float lengthZ = Math.abs(z1 - z0);
        Vector3f center = new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F);
        Vector3f alongX = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f alongY = new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f alongZ = new Vector3f(0.0F, 0.0F, 1.0F);
        // the grain runs along the longest edge
        if (lengthX >= lengthY && lengthX >= lengthZ) {
            this.timber(material, center, alongX, alongY, lengthX, lengthY, lengthZ);
        } else if (lengthY >= lengthZ) {
            this.timber(material, center, alongY, alongX, lengthY, lengthX, lengthZ);
        } else {
            this.timber(material, center, alongZ, alongY, lengthZ, lengthY, lengthX);
        }
    }

    /** The same box to port and to starboard, z measured outwards from the keel. */
    public void boxes(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1) {
        this.box(material, x0, y0, z0, x1, y1, z1);
        this.box(material, x0, y0, -z1, x1, y1, -z0);
    }

    /** A beam from one point to another, its height kept as upright as the slope allows. */
    public void beam(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1, float thickness, float height) {
        Vector3f along = new Vector3f(x1 - x0, y1 - y0, z1 - z0);
        float length = along.length();
        along.normalize();
        Vector3f up = Math.abs(along.y) > 0.98F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
        up.sub(new Vector3f(along).mul(up.dot(along))).normalize();
        this.timber(material, new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F), along, up, length, height, thickness);
    }

    /** The same beam to port and to starboard. */
    public void beams(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1, float thickness, float height) {
        this.beam(material, x0, y0, z0, x1, y1, z1, thickness, height);
        this.beam(material, x0, y0, -z0, x1, y1, -z1, thickness, height);
    }

    /** Beams of the hull's sides, sawn off wherever a gun port is in their way. */
    public void siding(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1, float thickness, float height, GunPort... ports) {
        for (GunPort port : ports) {
            float from = Math.max(x0, port.aft());
            float to = Math.min(x1, port.fore());
            if (from >= to) continue;
            float yFrom = Mth.lerp((from - x0) / (x1 - x0), y0, y1);
            float yTo = Mth.lerp((to - x0) / (x1 - x0), y0, y1);
            float bottom = (yFrom + yTo - height) / 2.0F;
            float top = bottom + height;
            if (bottom >= port.head || top <= port.sill) continue;
            float zFrom = Mth.lerp((from - x0) / (x1 - x0), z0, z1);
            float zTo = Mth.lerp((to - x0) / (x1 - x0), z0, z1);

            if (from - x0 > 0.01F) this.siding(material, x0, y0, z0, from, yFrom, zFrom, thickness, height, ports);
            if (x1 - to > 0.01F) this.siding(material, to, yTo, zTo, x1, y1, z1, thickness, height, ports);
            // what is left of the plank below and above the opening
            if (port.sill - bottom > 0.02F) {
                this.beams(material, from, (bottom + port.sill) / 2.0F, zFrom, to, (bottom + port.sill) / 2.0F, zTo, thickness, port.sill - bottom);
            }
            if (top - port.head > 0.02F) {
                this.beams(material, from, (port.head + top) / 2.0F, zFrom, to, (port.head + top) / 2.0F, zTo, thickness, top - port.head);
            }
            return;
        }
        this.beams(material, x0, y0, z0, x1, y1, z1, thickness, height);
    }

    /**
     * The timber frame of a gun port.
     *
     * @param aft  half the width of the hull at its aft edge
     * @param fore half the width of the hull at its fore edge
     * @param rail height of the rail, where the posts of an embrasure end
     */
    public void portFrame(GunPort port, float aft, float fore, float rail) {
        final float width = 0.09F;
        // a hair into the opening, so that the sawn planks do not flicker through
        final float lip = 0.012F;
        final float depth = 0.3F;
        boolean open = port.head > rail;
        float top = open ? rail + 0.06F : port.head + width;
        this.beams(HullMaterial.DARK, port.aft() - width, port.sill + lip - width / 2.0F, aft, port.fore() + width, port.sill + lip - width / 2.0F, fore, depth, width);
        if (!open) {
            this.beams(HullMaterial.DARK, port.aft() - width, port.head - lip + width / 2.0F, aft, port.fore() + width, port.head - lip + width / 2.0F, fore, depth, width);
        }
        this.boxes(HullMaterial.DARK, port.aft() - width, port.sill, aft - depth / 2.0F, port.aft() + lip, top, aft + depth / 2.0F);
        this.boxes(HullMaterial.DARK, port.fore() - lip, port.sill, fore - depth / 2.0F, port.fore() + width, top, fore + depth / 2.0F);
    }

    public void rope(float x0, float y0, float z0, float x1, float y1, float z1) {
        this.beam(HullMaterial.ROPE, x0, y0, z0, x1, y1, z1, 0.06F, 0.06F);
    }

    /** Four rows of planks a side from the keel up to the rail, with darker wales over them. */
    public void strakes(Section[] sections, float keel, float... wales) {
        this.strakes(sections, keel, new GunPort[0], wales);
    }

    /** The same with framed gun ports in both sides. */
    public void strakes(Section[] sections, float keel, GunPort[] ports, float... wales) {
        final int rows = 4;
        for (int i = 0; i < sections.length - 1; i++) {
            Section a = sections[i];
            Section b = sections[i + 1];
            for (int row = 0; row < rows; row++) {
                float share = (row + 0.5F) / rows;
                float height = (Math.max(a.rail, b.rail) - keel) / rows + 0.03F;
                this.siding(HullMaterial.PLANK, a.x, level(a, keel, share), half(a, share), b.x, level(b, keel, share), half(b, share), 0.15F, height, ports);
            }
            for (float wale : wales) {
                this.siding(HullMaterial.DARK, a.x, level(a, keel, wale), half(a, wale) + 0.09F, b.x, level(b, keel, wale), half(b, wale) + 0.09F, 0.16F, 0.2F, ports);
            }
        }
        for (GunPort port : ports) {
            this.portFrame(port, halfAt(sections, keel, port.aft(), port.sill), halfAt(sections, keel, port.fore(), port.sill), railAt(sections, port.x));
        }
    }

    private static float level(Section section, float keel, float share) {
        return keel + (section.rail - keel) * share;
    }

    private static float half(Section section, float share) {
        return section.low + (section.top - section.low) * share;
    }

    private static float railAt(Section[] sections, float x) {
        for (int i = 0; i < sections.length - 1; i++) {
            Section a = sections[i];
            Section b = sections[i + 1];
            if (x <= b.x) return Mth.lerp((x - a.x) / (b.x - a.x), a.rail, b.rail);
        }
        return sections[sections.length - 1].rail;
    }

    private static float halfAt(Section[] sections, float keel, float x, float y) {
        float share = (y - keel) / (railAt(sections, x) - keel);
        for (int i = 0; i < sections.length - 1; i++) {
            Section a = sections[i];
            Section b = sections[i + 1];
            if (x <= b.x) return Mth.lerp((x - a.x) / (b.x - a.x), half(a, share), half(b, share));
        }
        return half(sections[sections.length - 1], share);
    }

    /** Deck planks laid across the ship, following the outline; y is their top. */
    public void deck(HullMaterial material, Edge[] outline, float y, float inset) {
        for (int i = 0; i < outline.length - 1; i++) {
            Edge a = outline[i];
            Edge b = outline[i + 1];
            int planks = Math.max(1, Math.round((b.x - a.x) / 0.4F));
            for (int plank = 0; plank < planks; plank++) {
                float half = a.half + (b.half - a.half) * (plank + 0.5F) / planks - inset;
                if (half <= 0.05F) continue;
                this.box(material, a.x + (b.x - a.x) * plank / planks, y - 0.14F, -half, a.x + (b.x - a.x) * (plank + 1) / planks, y, half);
            }
        }
    }

    /** A wall along both sides of an outline. */
    public void walls(HullMaterial material, Edge[] outline, float y0, float y1, float outwards, float thickness) {
        for (int i = 0; i < outline.length - 1; i++) {
            Edge a = outline[i];
            Edge b = outline[i + 1];
            this.beams(material, a.x, (y0 + y1) / 2.0F, a.half + outwards, b.x, (y0 + y1) / 2.0F, b.half + outwards, thickness, y1 - y0);
        }
    }

    /** Painted boards, posts and a handrail along both sides of a deck. */
    public void railing(Edge[] outline, float y, float height) {
        this.walls(HullMaterial.DARK, outline, y + height - 0.14F, y + height, 0.0F, 0.18F);
        this.walls(HullMaterial.PAINT, outline, y, y + 0.32F, 0.0F, 0.1F);
        for (int i = 0; i < outline.length - 1; i++) {
            Edge a = outline[i];
            Edge b = outline[i + 1];
            int posts = Math.max(1, Math.round((b.x - a.x) / 0.6F));
            for (int post = i == 0 ? 0 : 1; post <= posts; post++) {
                float x = a.x + (b.x - a.x) * post / posts;
                float z = a.half + (b.half - a.half) * post / posts;
                this.boxes(HullMaterial.DARK, x - 0.06F, y, z - 0.06F, x + 0.06F, y + height, z + 0.06F);
            }
        }
    }

    /** A flight of steps between two stringers, from the head down to the foot. */
    public void ladder(int steps, float headX, float headY, float footX, float footY, float z0, float z1) {
        for (int step = 0; step < steps; step++) {
            float share = (step + 0.5F) / steps;
            float x = headX + (footX - headX) * share;
            float y = headY + (footY - headY) * share;
            this.box(HullMaterial.DARK, x - 0.12F, y - 0.05F, z0, x + 0.12F, y + 0.05F, z1);
        }
        this.beam(HullMaterial.DARK, headX, headY, z0, footX, footY, z0, 0.08F, 0.2F);
        this.beam(HullMaterial.DARK, headX, headY, z1, footX, footY, z1, 0.08F, 0.2F);
    }

    /** Cloth stretched lengthwise between two heights, one facet of an awning. */
    public void sheet(HullMaterial material, float x0, float x1, float y0, float z0, float y1, float z1, float thickness) {
        Vector3f width = new Vector3f(0.0F, y1 - y0, z1 - z0);
        Vector3f center = new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F);
        this.timber(material, center, new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(width).normalize(), Math.abs(x1 - x0), width.length() + 0.03F, thickness);
    }

    /** A mast with rope lashings. */
    public void mast(float x, float y0, float y1, float width) {
        float half = width / 2.0F;
        this.box(HullMaterial.MAST, x - half, y0, -half, x + half, y1, half);
        for (float y = y0 + 1.6F; y < y1 - 0.9F; y += 2.0F) {
            this.box(HullMaterial.ROPE, x - half - 0.04F, y, -half - 0.04F, x + half + 0.04F, y + 0.14F, half + 0.04F);
        }
    }

    /** The round lookout basket of a mast. */
    public void crowsNest(float x, float y) {
        for (int i = 0; i < 8; i++) {
            double from = i * Math.PI / 4.0D;
            double to = from + Math.PI / 4.0D;
            this.beam(HullMaterial.MAST,
                    x + (float) Math.cos(from) * 0.62F, y + 0.35F, (float) Math.sin(from) * 0.62F,
                    x + (float) Math.cos(to) * 0.62F, y + 0.35F, (float) Math.sin(to) * 0.62F, 0.08F, 0.7F);
        }
        this.box(HullMaterial.MAST, x - 0.5F, y - 0.05F, -0.5F, x + 0.5F, y + 0.05F, 0.5F);
    }

    /** Rope ladders on both sides from the rail up to the head of a mast. */
    public void shrouds(float x, float headY, float railZ, float railY, float span) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                this.rope(x - 0.2F - i * span / 3.0F, railY, railZ * side, x, headY, 0.12F * side);
            }
            for (int rung = 1; rung < 9; rung++) {
                float share = rung / 10.0F;
                float fore = x - 0.2F;
                float aft = x - 0.2F - span;
                float y = railY + (headY - railY) * share;
                float z = (railZ + (0.12F - railZ) * share) * side;
                this.rope(fore + (x - fore) * share, y, z, aft + (x - aft) * share, y, z);
            }
        }
    }

    /**
     * One timber. The box is modeled along the x axis of its own part and turned
     * into place, so that the grain always follows it.
     */
    private void timber(HullMaterial material, Vector3f center, Vector3f along, Vector3f up, float length, float height, float depth) {
        Vector3f axisX = new Vector3f(-along.x, -along.y, along.z);
        // y points down in model space
        Vector3f axisY = new Vector3f(up.x, up.y, -up.z);
        Vector3f axisZ = new Vector3f(axisX).cross(axisY);
        Vector3f angles = ShipFrame.angles(axisX, axisY, axisZ);
        Vector3f offset = ShipFrame.toModel(center).sub(this.pivot);

        float sizeX = length * ShipFrame.UNITS;
        float sizeY = height * ShipFrame.UNITS;
        float sizeZ = depth * ShipFrame.UNITS;
        // every timber starts somewhere else in the band, or all seams would line
        // up - the stripes of the awning have to
        int u = material == HullMaterial.AWNING ? 0 : (this.count * 37) % HullMaterial.TEXTURE_SIZE;
        this.parent.addOrReplaceChild("timber_" + this.count++,
                CubeListBuilder.create().texOffs(u, material.bandStart()).addBox(-sizeX / 2.0F, -sizeY / 2.0F, -sizeZ / 2.0F, sizeX, sizeY, sizeZ),
                PartPose.offsetAndRotation(offset.x, offset.y, offset.z, angles.x, angles.y, angles.z));
    }
}
