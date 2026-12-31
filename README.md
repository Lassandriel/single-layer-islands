# Single Layer Islands

An unofficial add-on for [Aetherial Islands](https://modrinth.com/datapack/aetherial-islands)
by Klinbee, for Minecraft 1.21.1 with NeoForge. The original creates several
layers of islands above each other. This add-on turns them into one open layer,
so every island gets a free sky.

## What it changes

- Each area of the world uses only one of the upper four island layers. The
  lowest layer is switched off.
- The height of the islands changes from region to region.
- Islands are more common than in the original, with smaller gaps.
- Mineshafts and shipwrecks no longer generate, because they would hang halfway
  into the void.
- Trial chambers and amethyst geodes generate within the islands.
- Ocean and river biomes from Hybrid Aquatic and Let's Do Blooming Nature are
  filled with water. Both mods are optional.
- The deep sea trenches of Hybrid Aquatic no longer cut through the floor of
  ocean islands. The trench biome itself stays.

## Settings

The text above describes the defaults. All settings can be changed in the game
under Mods > Single Layer Islands > Config, in
`config/single_layer_islands-common.toml`, or with
`/singlelayerislands settings`, `/singlelayerislands set <option> <value>` and
`/singlelayerislands reset` (operators only).

- Number, size and height of the islands, for new worlds only. Every world
  remembers its own values in
  `serverconfig/single_layer_islands-world.properties`.
- Mineshafts, shipwrecks and trial chambers can be switched on or off.

## Source layout

| Path | Content |
|---|---|
| `src/main/java` | The Java code: settings, command, and the density function that applies the settings to the islands |
| `src/main/resources` | Mod metadata and the data files below |
| `packs` | Small built-in data packs that switch off a structure |
| `data/single_layer_islands` | The noise that picks a layer for each area |
| `data/aetherial_islands` | The five island layers, limited to their area |
| `data/minecraft` | Noise settings, structure and geode changes |
| `data/hybrid_aquatic` | Switches off the trench digging |

## Building

You need Python 3, a JDK 21 or newer, and a launcher folder in which NeoForge
21.1.268 for Minecraft 1.21.1 is installed (the folder that contains
`libraries` and `versions`).

```
python build.py <launcher folder> <output jar> [path to javac]
```

## License

MIT, see `src/main/resources/LICENSE.txt`. It contains modified files from
Aetherial Islands by Klinbee, also MIT, see
`src/main/resources/LICENSE_aetherial_islands.txt`.
