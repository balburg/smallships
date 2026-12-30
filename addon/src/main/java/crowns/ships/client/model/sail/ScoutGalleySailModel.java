package crowns.ships.client.model.sail;

import org.joml.Vector3f;

/** Galley: one lateen sail. */
public class ScoutGalleySailModel extends ClothSailModel {
    public static final ClothSail MAIN = new ClothSail.Lateen(
            new Vector3f(3.6F, 3.0F, 0.22F), new Vector3f(-3.6F, 10.2F, 0.22F), new Vector3f(-3.4F, 4.3F, 0.22F), 0.8F);

    public ScoutGalleySailModel() {
        super(MAIN);
    }
}
