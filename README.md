# NEIROX VISUAL

A client-side Fabric mod project for Minecraft Java 1.16.5.

## Controls
- Press `0` to open or close the NEIROX menu.
- Settings are stored in `.minecraft/config/neirox-visual.properties`.

## Implemented in source
- Category-based menu: ESP, Game, Visuals, Movement, Player, Misc, Config.
- Player and mob box ESP with configurable range.
- Block ESP for chests, beds, and furnaces.
- ESP information overlay with entity names, health, and distance.
- FPS and coordinates HUD toggles.
- FPS Boost toggle that suppresses particle creation.
- Auto Sprint toggle.
- Save and reload settings.

## Not finished yet
- World Stretch.
- Motion Blur.
- Additional visual effects and menu polish.
- Runtime verification in a real Minecraft 1.16.5 client.

The project is still under development. A successful CI build confirms compilation only; it does not replace an in-game test.

## Build
GitHub Actions builds the mod on pushes. Open the **Actions** tab and download the `neirox-visual-jar` artifact from a successful run.

Requires Minecraft Java 1.16.5, Fabric Loader, Fabric API, and Java 17 for development builds.
