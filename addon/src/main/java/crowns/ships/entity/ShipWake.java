package crowns.ships.entity;

import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** The water a moving hull throws up, on both sides of the bow and of the stern. */
final class ShipWake {
    private static final float SURFACE = 0.8F;

    private ShipWake() {
    }

    /**
     * @param bow       where the bow cuts the water, along the keel
     * @param bowHalf   half the width of the hull there
     * @param stern     where the hull ends, negative
     * @param sternHalf half the width of the hull there
     */
    static void splash(Ship ship, RandomSource random, float bow, float bowHalf, float stern, float sternHalf) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                float along = bow - random.nextFloat() * 1.2F;
                particle(ship, ParticleTypes.SPLASH, along, bowHalf * side, 0.0F);
                particle(ship, ParticleTypes.BUBBLE, along, bowHalf * side, -0.1F);
            }
            for (int i = 0; i < 3; i++) {
                float along = stern + random.nextFloat() * 0.8F;
                particle(ship, ParticleTypes.DOLPHIN, along, sternHalf * side, -0.3F);
                particle(ship, ParticleTypes.SPLASH, along, sternHalf * side, 0.0F);
            }
        }
    }

    private static void particle(Ship ship, SimpleParticleType type, float along, float sideways, float height) {
        Vec3 forward = ship.getForward();
        float yaw = ship.getYRot() * Mth.DEG_TO_RAD;
        ship.level().addParticle(type,
                ship.getX() + forward.x * along + Mth.cos(yaw) * sideways,
                ship.getY() + SURFACE + height,
                ship.getZ() + forward.z * along + Mth.sin(yaw) * sideways, 0.0D, 0.0D, 0.0D);
    }
}
