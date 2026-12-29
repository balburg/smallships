package com.talhanation.smallships.mixin.entity;

import com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Lets a player climb the steps between two decks.
 *
 * A ship rides the waves, and the clients see it a moment later than the
 * server. A player who has just stepped up can therefore stand a few hundredths
 * inside a step where the server has it, and was put back to where they came
 * from, again and again. Their feet may now be that far inside of a ship.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Unique
    private static final double smallships$WAVE = 0.2D;

    @Shadow
    public ServerPlayer player;

    @ModifyArg(method = "isPlayerCollidingWithAnythingNew", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/lang/Iterable;"), index = 1)
    private AABB smallships$feetInsideDeck(AABB box) {
        if (this.player.level().getEntitiesOfClass(ShipPartEntity.class, box).isEmpty()) return box;
        return box.setMinY(box.minY + smallships$WAVE);
    }
}
