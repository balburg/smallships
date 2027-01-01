# Crowns Ships

An addon for [Small Ships](https://modrinth.com/mod/small-ships) 2.0.2 or newer (Forge, Minecraft 1.20.1) with eleven more ships.
It uses the ship registry Small Ships offers to addons and contains no code, models or textures of Small Ships.

| Ship | id | Hull | km/h | Slots | Cannons |
| --- | --- | --- | --- | --- | --- |
| Rowing Boat | `crowns_ships:rowboat` | 60 | 20 | 27 | 0 |
| Scout Galley | `crowns_ships:scout_galley` | 200 | 35 | 54 | 2 |
| War Galley | `crowns_ships:war_galley` | 320 | 33 | 81 | 4 |
| Xebec | `crowns_ships:xebec` | 280 | 36 | 81 | 6 |
| Ocean Dhow | `crowns_ships:ocean_dhow` | 200 | 32 | 135 | 4 |
| Lateen Caravel | `crowns_ships:lateen_caravel` | 250 | 32 | 81 | 4 |
| Hanse Cog | `crowns_ships:hanse_cog` | 400 | 27 | 108 | 4 |
| Hulk | `crowns_ships:hulk` | 450 | 24 | 216 | 4 |
| Royal Brig | `crowns_ships:royal_brig` | 500 | 30 | 162 | 6 |
| Carrack | `crowns_ships:carrack` | 550 | 26 | 189 | 8 |
| Great Galleon | `crowns_ships:great_galleon` | 700 | 25 | 216 | 16 |

- Built at the dockyard. Costs: `data/crowns_ships/dockyard_recipes`. Numbers: `serverconfig/crowns_ships-server.toml` of a world.
- Items are named `crowns_ships:<wood>_<ship>`, for all eleven woods.
- The lanterns burn from dusk to dawn. Their light is the invisible block `crowns_ships:ship_light`, which moves along with the ship.
- Worlds that had the first five new ships in the changed Small Ships of this repository keep them: the old `smallships:` names are translated.

## Building

This is a Gradle project of its own. With JDK 17:

    cd addon
    ./gradlew build

The mod is in `build/libs`.
