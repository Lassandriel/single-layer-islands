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

It only contains data files, no code.

## Source layout

| Path below `src/main/resources` | Content |
|---|---|
| `data/single_layer_islands` | The noise that picks a layer for each area |
| `data/aetherial_islands` | The five island layers, limited to their area |
| `data/minecraft` | Noise settings, structure and geode changes |
| `data/hybrid_aquatic` | Switches off the trench digging |

## Building

```
python build.py <output jar>
```

## License

MIT, see `src/main/resources/LICENSE.txt`. It contains modified files from
Aetherial Islands by Klinbee, also MIT, see
`src/main/resources/LICENSE_aetherial_islands.txt`.
