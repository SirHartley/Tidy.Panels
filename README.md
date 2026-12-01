# Tidy.Panels

Small fixes for Starsector's UI panels. Aligns the market buttons on the cargo and fleet screens, and adds set course arrows to the price tables in a commodity's tooltip.

Choose between full labels or compact icons that expand on hover. The selected market gets a highlight in its faction's color.

## Requirements

- Starsector 0.98.5a
- [PatchLib](https://github.com/Lukas22041/PatchLib)
- LunaLib and its dependency, LazyLib

## Installation

1. Download the ZIP from the [latest release](https://github.com/SirHartley/Tidy.Panels/releases/latest).
2. Extract it into `Starsector/mods/`.
3. Enable Tidy.Panels and its dependencies in the launcher.

Safe to add or remove during a campaign. Supports Version Checker.

## Settings

Open LunaLib's settings to change these. Market button changes apply when you reopen the cargo or fleet screen, set course arrows the next time a tooltip shows.

| Setting | Options |
|---|---|
| Submarket button layout | **Tiles**: icon tiles; Tile unfold sets how they show names. **Stretched**: keeps the vanilla button count per row. **Five per row** (default): fits five named buttons per row. |
| Vanilla look on one row | Keeps the vanilla buttons when they all fit in one row. Off by default. |
| Tile unfold | Tiles only. **On hover** (default): the tile under the cursor expands to show its name. **On click**: only the selected market's tile expands, when clicked. **Never**: icons only, names show in the tooltip. |
| Unfold time | Time to expand a tile with On hover or On click, from 0 to 1 second. Default: 0.1. Set to 0 for instant expansion. |
| Selected button highlight | **Animated** (default): moving lights in the faction's color. **Bright band**: a fixed outline. **Off**: vanilla appearance. |
| Fix button corners | Fits button backgrounds to their frames. On by default. |
| Set course arrows | Adds an arrow to each row of the price tables in a commodity's tooltip (F1). Click it to set course to that market. On by default. |

With **On hover**, the last hovered tile stays expanded. Each row keeps its width as tiles expand and collapse. Long names are shortened to fit. With **Five per row**, a long one line name goes on two lines instead.

## Compatibility

Works with markets added by other mods. Conflicts with mods that also reposition these buttons. Set course arrows only show in the cargo tooltip's tables, not in tables other screens build or that mods put in their place, like Theory of Toolbox (AoTD).

## License

MIT, see [LICENSE](LICENSE).

## Development

See [build and release instructions](docs/RELEASE.md) and the [code reference](docs/ARCHITECTURE.md).
