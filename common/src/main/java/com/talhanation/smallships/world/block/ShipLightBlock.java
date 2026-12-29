package com.talhanation.smallships.world.block;

import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

/**
 * The light of a ships' lantern, since an entity cannot give any. It cannot be
 * seen, touched or walked into, and there is no item for it.
 *
 * The ship moves it along, see {@code ShipLights}. The block looks after itself
 * as well: whenever no ship nearby claims it any more - sunk, removed by a
 * command, its chunk saved without it - it goes out on its own.
 */
public class ShipLightBlock extends Block {
    public static final String ID = "ship_light";
    private static final int CHECK_TICKS = 40;
    /** further than any lantern can be from the middle of its ship, and the way made in between */
    private static final double SEARCH_RANGE = 24.0D;

    public ShipLightBlock() {
        super(BlockBehaviour.Properties.of()
                .replaceable()
                .noCollission()
                .noLootTable()
                .instabreak()
                .sound(SoundType.EMPTY)
                .pushReaction(PushReaction.DESTROY)
                .lightLevel(state -> 15));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean moved) {
        level.scheduleTick(pos, this, CHECK_TICKS);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        for (Ship ship : level.getEntitiesOfClass(Ship.class, new AABB(pos).inflate(SEARCH_RANGE))) {
            if (ship.getShipLights().owns(pos)) {
                level.scheduleTick(pos, this, CHECK_TICKS);
                return;
            }
        }
        level.removeBlock(pos, false);
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getShadeBrightness(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return 1.0F;
    }

    @Override
    public boolean propagatesSkylightDown(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return true;
    }
}
