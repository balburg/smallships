package com.talhanation.smallships.client.model.hull;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Builds a hull out of timbers instead of out of a Blockbench export: every
 * method takes blocks in the {@link ShipFrame}, so the model reads like the
 * plan of the ship it was drawn from.
 */
public class HullBuilder {
    /** Name of the part with everything made of {@link HullMaterial#LIGHT}. */
    public static final String LAMPS = "lamps";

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

    /**
     * One frame of a hull whose ends are raked.
     *
     * @param rake how much further along the keel the rail lies than the foot
     */
    public record Frame(float x, float low, float top, float rail, float rake) {
        public Frame(float x, float low, float top, float rail) {
            this(x, low, top, rail, 0.0F);
        }

        /** The point of the frame at a share of its height, 0 at the keel and 1 at the rail. */
        private Vector3f at(float keel, float share) {
            return new Vector3f(this.x + this.rake * share, keel + (this.rail - keel) * share,
                    this.low + (this.top - this.low) * (float) Math.pow(Math.max(0.0F, share), 0.6D));
        }
    }

    /** A row of planks in another material than the rest, counted from the keel. */
    public record Band(int row, HullMaterial material) {
    }

    private final PartDefinition parent;
    private final Vector3f pivot;
    private final Vector3f scale;
    /** Everything that shines lies in one part of its own, so that it can be drawn bright at night. */
    private final Lamps lamps;
    private int count;

    private static final class Lamps {
        private final PartDefinition part;
        private int count;

        private Lamps(PartDefinition part) {
            this.part = part;
        }
    }

    public HullBuilder(PartDefinition parent) {
        this(parent, new Vector3f(), new Vector3f(1.0F), new Lamps(parent.addOrReplaceChild(LAMPS, CubeListBuilder.create(), PartPose.ZERO)));
    }

    private HullBuilder(PartDefinition parent, Vector3f pivot, Vector3f scale, Lamps lamps) {
        this.parent = parent;
        this.pivot = pivot;
        this.scale = scale;
        this.lamps = lamps;
    }

    /** The same plan drawn at another size: all points and thicknesses are multiplied. */
    public HullBuilder scaled(float x, float y, float z) {
        return new HullBuilder(this.parent, this.pivot, new Vector3f(x, y, z).mul(this.scale), this.lamps);
    }

    /** A named part of the model, for whatever has to be hidden on its own. */
    public HullBuilder group(String name) {
        return new HullBuilder(this.parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO), this.pivot, this.scale, this.lamps);
    }

    /** A named part that turns around the given point; coordinates stay those of the ship. */
    public HullBuilder group(String name, float x, float y, float z) {
        Vector3f point = ShipFrame.toModel(new Vector3f(x, y, z).mul(this.scale));
        PartPose pose = PartPose.offset(point.x - this.pivot.x, point.y - this.pivot.y, point.z - this.pivot.z);
        return new HullBuilder(this.parent.addOrReplaceChild(name, CubeListBuilder.create(), pose), point, this.scale, this.lamps);
    }

    /** An upright box between two corners. */
    public void box(HullMaterial material, float x0, float y0, float z0, float x1, float y1, float z1) {
        float lengthX = Math.abs(x1 - x0) * this.scale.x;
        float lengthY = Math.abs(y1 - y0) * this.scale.y;
        float lengthZ = Math.abs(z1 - z0) * this.scale.z;
        Vector3f center = new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F).mul(this.scale);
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
        Vector3f along = new Vector3f(x1 - x0, y1 - y0, z1 - z0).mul(this.scale);
        float length = along.length();
        along.normalize();
        Vector3f up = Math.abs(along.y) > 0.98F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
        up.sub(new Vector3f(along).mul(up.dot(along))).normalize();
        this.timber(material, new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F).mul(this.scale), along, up,
                length, height * this.scale.y, thickness * this.scale.z);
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

    /**
     * A hull of raked frames.
     *
     * @param rows  how many rows of planks a side has
     * @param lap   how far every second row stands proud of its neighbours
     * @param wales heights of the dark wales, as shares of the side
     * @param bands rows that are painted
     */
    public void planking(Frame[] frames, float keel, int rows, float lap, GunPort[] ports, float[] wales, Band... bands) {
        for (int i = 0; i < frames.length - 1; i++) {
            Frame a = frames[i];
            Frame b = frames[i + 1];
            float height = (Math.max(a.rail, b.rail) - keel) / rows + 0.04F;
            for (int row = 0; row < rows; row++) {
                HullMaterial material = HullMaterial.PLANK;
                for (Band band : bands) if (band.row == row) material = band.material;
                float share = (row + 0.5F) / rows;
                this.plank(material, a.at(keel, share), b.at(keel, share), lap * (row % 2), 0.15F, height, ports);
            }
            for (float wale : wales) {
                this.plank(HullMaterial.DARK, a.at(keel, wale), b.at(keel, wale), 0.09F, 0.16F, 0.18F, ports);
            }
            // the bottom, in widths that a timber can have
            float bottom = Math.min(a.low, b.low) * 2.0F + 0.1F;
            if (bottom > 0.3F) {
                int planks = Mth.ceil(bottom / 1.6F);
                for (int plank = 0; plank < planks; plank++) {
                    float z = bottom * ((plank + 0.5F) / planks - 0.5F);
                    this.beam(HullMaterial.DARK, a.x, keel, z, b.x, keel, z, bottom / planks, 0.14F);
                }
            }
        }
        this.cheeks(frames[0], keel, -1);
        this.cheeks(frames[frames.length - 1], keel, 1);
        for (GunPort port : ports) {
            this.portFrame(port, halfAt(frames, keel, port.aft(), port.sill), halfAt(frames, keel, port.fore(), port.sill), Float.MAX_VALUE);
        }
    }

    private void plank(HullMaterial material, Vector3f a, Vector3f b, float outwards, float thickness, float height, GunPort[] ports) {
        this.siding(material, a.x, a.y, a.z + outwards, b.x, b.y, b.z + outwards, thickness, height, ports);
    }

    /** Timbers that cover the ends of the planks where a hull runs out sharp. */
    private void cheeks(Frame frame, float keel, int end) {
        if (frame.low >= 0.3F) return;
        final int pieces = 4;
        for (int i = 0; i < pieces; i++) {
            Vector3f a = frame.at(keel, (float) i / pieces);
            Vector3f b = frame.at(keel, (float) (i + 1) / pieces);
            this.beams(HullMaterial.DARK, a.x - end * 0.1F, a.y - 0.05F, a.z + 0.06F, b.x - end * 0.1F, b.y + 0.05F, b.z + 0.06F, 0.14F, 0.52F);
        }
    }

    /** Half the width of a raked hull at a point of its side. */
    public static float halfAt(Frame[] frames, float keel, float x, float y) {
        for (int i = 0; i < frames.length - 1; i++) {
            Vector3f a = frames[i].at(keel, (y - keel) / (frames[i].rail - keel));
            Vector3f b = frames[i + 1].at(keel, (y - keel) / (frames[i + 1].rail - keel));
            if (x <= b.x || i == frames.length - 2) {
                return Mth.lerp(Mth.clamp((x - a.x) / (b.x - a.x), 0.0F, 1.0F), a.z, b.z);
            }
        }
        return 0.0F;
    }

    /** The outline of a raked hull at one height, for its decks. */
    public static Edge[] outline(Frame[] frames, float keel, float y, float... stations) {
        Edge[] outline = new Edge[stations.length];
        for (int i = 0; i < stations.length; i++) {
            outline[i] = new Edge(stations[i], halfAt(frames, keel, stations[i], y));
        }
        return outline;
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
        this.railing(HullMaterial.PAINT, outline, y, height);
    }

    /** @param boards the material of the boards at the foot, null for an open railing */
    public void railing(@Nullable HullMaterial boards, Edge[] outline, float y, float height) {
        this.walls(HullMaterial.DARK, outline, y + height - 0.14F, y + height, 0.0F, 0.18F);
        if (boards != null) this.walls(boards, outline, y, y + 0.32F, 0.0F, 0.1F);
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

    /** The same railing across the ship. */
    public void crossRailing(@Nullable HullMaterial boards, float x, float half, float y, float height) {
        this.box(HullMaterial.DARK, x - 0.08F, y + height - 0.13F, -half, x + 0.08F, y + height, half);
        if (boards != null) this.box(boards, x - 0.05F, y, -half, x + 0.05F, y + 0.3F, half);
        int posts = Math.max(1, Math.round(half * 2.0F / 0.55F));
        for (int post = 0; post <= posts; post++) {
            float z = -half + 2.0F * half * post / posts;
            this.box(HullMaterial.DARK, x - 0.055F, y, z - 0.055F, x + 0.055F, y + height, z + 0.055F);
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
        Vector3f width = new Vector3f(0.0F, y1 - y0, z1 - z0).mul(this.scale);
        Vector3f center = new Vector3f((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F).mul(this.scale);
        this.timber(material, center, new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(width).normalize(), Math.abs(x1 - x0) * this.scale.x, width.length() + 0.03F, thickness);
    }

    /** A mast that leans, its head further forward than its foot. */
    public void rakedMast(float x, float y0, float y1, float width, float rake) {
        float half = width / 2.0F + 0.04F;
        this.beam(HullMaterial.MAST, x, y0, 0.0F, x + rake, y1, 0.0F, width, width);
        for (float y = y0 + 1.6F; y < y1 - 0.9F; y += 2.0F) {
            float middle = x + rake * (y - y0) / (y1 - y0);
            this.box(HullMaterial.ROPE, middle - half - 0.02F, y, -half, middle + half + 0.02F, y + 0.14F, half);
        }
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
        boolean shines = material == HullMaterial.LIGHT;
        Vector3f offset = ShipFrame.toModel(center);
        if (!shines) offset.sub(this.pivot);

        float sizeX = length * ShipFrame.UNITS;
        float sizeY = height * ShipFrame.UNITS;
        float sizeZ = depth * ShipFrame.UNITS;
        // every timber starts somewhere else in the band, or all seams would line
        // up - the stripes of the awning have to
        int u = material == HullMaterial.AWNING ? 0 : (this.count * 37) % HullMaterial.TEXTURE_SIZE;
        (shines ? this.lamps.part : this.parent).addOrReplaceChild("timber_" + (shines ? this.lamps.count++ : this.count++),
                CubeListBuilder.create().texOffs(u, material.bandStart()).addBox(-sizeX / 2.0F, -sizeY / 2.0F, -sizeZ / 2.0F, sizeX, sizeY, sizeZ),
                PartPose.offsetAndRotation(offset.x, offset.y, offset.z, angles.x, angles.y, angles.z));
    }
}
