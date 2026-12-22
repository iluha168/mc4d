TODO: write other types of contributing :P

## Assets

> [!TIP]
> Run `./gradlew processResources --continuous`, and while it is running, you can hotswap (i.e. without restarting the game) edits to the assets with F3+T.

### 4D Block models

The renderer is 3D as of now, and so are models.
The JSON files under `assets/minecraft/blockstates/` choose the right 3D _model_ for a blockstate, and now for a block-relative camera coordinate too.

The block-relative camera position is scaled by 16 in blockstate files:
```
"facing=south": {
  "model": "minecraft:block/anvil",
  "w": {
    "6;10": "minecraft:block/anvil",
    "4;12": "mc4d:block/anvil/anvil_dw_2",
    "3;13": "mc4d:block/anvil/anvil_dw_3",
    "2;14": "mc4d:block/anvil/anvil_dw_4",
    "0;16": "mc4d:block/anvil/anvil_empty"
  }
},
```
The key format is `from inclusive;until exclusive`, floating point numbers are supported,
but not really needed - block hitboxes (voxel shapes) have 1/16 precision in vanilla as far as I am aware.

The order matters. In overlapping ranges, the topmost line wins.

The `"model"` field from vanilla is used by MC4D for blocks outside the camera slice (e.g. in the debug renderer), when no range covers the camera position. Put the most "full-looking" model variant there.

Look for "3D-only model", "Missing model for variant" or "Missing model for W ranges" in client logs to find models to work on.
- The models must match the hitbox exactly, if the vanilla model does so too.
- Texture density must stay the same as vanilla, no squishing, crop texture if needed.
> [!TIP]
> 
> Use the "no_block_model_renderer" debug option (F3+F6).
> When enabled, it makes all block "textures" go away, and you can clearly see the block's hitbox.