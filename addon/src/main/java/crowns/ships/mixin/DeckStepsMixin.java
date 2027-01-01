package crowns.ships.mixin;

import crowns.ships.entity.CrownShip;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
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
public abstract class DeckStepsMixin {
    @Unique private static final double crowns_ships$WAVE = 0.2D;
    /** from the middle of the longest ship to its ends */
    @Unique private static final double crowns_ships$SHIP_LENGTH = 12.0D;

    @ModifyArg(method = "isPlayerCollidingWithAnythingNew", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/lang/Iterable;"), index = 1)
    private AABB crowns_ships$feetInsideDeck(AABB box) {
        ServerPlayer player = ((ServerGamePacketListenerImpl) (Object) this).player;
        if (player.level().getEntitiesOfClass(CrownShip.class, box.inflate(crowns_ships$SHIP_LENGTH)).isEmpty()) return box;
        return box.setMinY(box.minY + crowns_ships$WAVE);
    }
}
