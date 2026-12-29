package com.talhanation.smallships.world.entity.ship;

import com.talhanation.smallships.world.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Server side: the light blocks that go with the lanterns of one ship from dusk
 * to dawn.
 *
 * Every block that moves makes the clients light and draw the surroundings
 * again, so a light only follows once its lantern is a few blocks ahead of it.
 */
public final class ShipLights {
    private static final int UPDATE_TICKS = 5;
    /** how far a lantern may get from its light, squared */
    private static final double FOLLOW_DISTANCE_SQR = 2.5D * 2.5D;
    /** the clients have to know, the neighbours do not */
    private static final int SET_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final long DUSK = 12300L;
    private static final long DAWN = 23700L;
    private static final long DAY = 24000L;

    private final Ship ship;
    @Nullable private BlockPos[] placed;

    ShipLights(Ship ship) {
        this.ship = ship;
    }

    /** Both sides agree on this without a packet: the clients know the time of day. */
    static boolean isDark(Level level) {
        if (level.dimensionType().hasFixedTime() || level.isThundering()) return true;
        long time = Math.floorMod(level.getDayTime(), DAY);
        return time >= DUSK && time < DAWN;
    }

    void tick() {
        if (this.ship.tickCount % UPDATE_TICKS != 0) return;
        if (!this.ship.areLanternsLit()) {
            this.clear();
            return;
        }
        List<Vec3> lights = this.ship.getLights();
        if (this.placed == null) this.placed = new BlockPos[lights.size()];
        for (int i = 0; i < this.placed.length; i++) {
            Vec3 lantern = this.ship.position().add(lights.get(i)
                    .yRot(-this.ship.getYRot() * (float) (Math.PI / 180.0) - (float) (Math.PI / 2.0F)));
            BlockPos old = this.placed[i];
            boolean burns = old != null && this.isLight(old);
            if (burns && Vec3.atCenterOf(old).distanceToSqr(lantern) < FOLLOW_DISTANCE_SQR) continue;
            BlockPos next = this.findAir(BlockPos.containing(lantern));
            this.placed[i] = next;
            // the new one first, or it would flicker
            if (next != null) this.ship.level().setBlock(next, ModBlocks.SHIP_LIGHT.defaultBlockState(), SET_FLAGS);
            if (burns) this.remove(old);
        }
    }

    public boolean owns(BlockPos pos) {
        if (this.placed == null) return false;
        for (BlockPos light : this.placed) if (pos.equals(light)) return true;
        return false;
    }

    void clear() {
        if (this.placed == null) return;
        for (BlockPos light : this.placed) if (light != null && this.isLight(light)) this.remove(light);
        this.placed = null;
    }

    /** The place of the lantern or one of the two above it, null inside of a wall. */
    @Nullable
    private BlockPos findAir(BlockPos pos) {
        for (int i = 0; i < 3; i++) {
            BlockPos above = pos.above(i);
            if (!this.ship.level().isLoaded(above)) continue;
            // a light left over from before the world was loaded is as good as air
            if (this.ship.level().getBlockState(above).isAir() || this.isLight(above)) return above;
        }
        return null;
    }

    private boolean isLight(BlockPos pos) {
        return this.ship.level().isLoaded(pos) && this.ship.level().getBlockState(pos).is(ModBlocks.SHIP_LIGHT);
    }

    private void remove(BlockPos pos) {
        this.ship.level().removeBlock(pos, false);
    }
}
