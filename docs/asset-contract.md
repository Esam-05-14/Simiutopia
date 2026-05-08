# Asset Contract

This document records the current renderer assumptions for tile and vehicle art. Keep new assets aligned with these rules unless the renderer is updated deliberately.

## Tile and Projection Size

- Isometric grid projection uses `TILE_WIDTH = 132` and `TILE_HEIGHT = 66`.
- Standard terrain, road, and concrete bridge tiles are drawn from the tile origin returned by `WorldRenderer.gridToIso(...)`.
- The safe tile draw footprint for road and bridge deck art is currently `132 x 99` pixels.

## Bridge Sprites

- Concrete bridge tiles use `bridge_we.png` and `bridge_ns.png` directly in the `132 x 99` bridge footprint.
- Wooden bridge art is larger source art. The renderer crops a tile-sized deck portion and draws it into the same safe bridge footprint.
- Suspension bridges use the concrete deck per tile and add cropped start/end suspension overlays at endpoint tiles only.
- Bridge art must stay tile-aligned. Do not draw full scene-sized bridge images across multiple map tiles unless the bridge system is redesigned for span-based rendering.

## Stop Sprite Anchor

- `stop.png` contains a large source image with transparency. The renderer trims the visible pixels at startup.
- Stops are drawn as small anchored props beside the road tile, not as full-tile sprites.
- Stop placement is chosen from nearby city/facility direction and road orientation, then grounded using the renderer's stop anchor constants.

## Vehicle Direction Sprites

- Vehicle sprites live under `assets/vehicles`.
- Directional filenames use this pattern:

```text
<vehicleBase>_<direction>.png
```

- Current vehicle bases:
  - `truckRed1`
  - `vanSilver`
  - `busBlue`

- Current direction suffixes:
  - `e`
  - `n`
  - `s`
  - `w`
  - `ne`
  - `nw`
  - `se`
  - `sw`

- The renderer selects vehicle type by Java class and facing by the vehicle render tangent. Movement code owns render position and tangent; renderer should not invent vehicle movement paths.
