# NEIROX VISUAL

A client-side Fabric mod project for Minecraft Java 1.16.5.

## Controls
- Press `0` to open or close the NEIROX menu.
- Settings are stored in `.minecraft/config/neirox-visual.properties`.

## Implemented in source
- Category-based menu: ESP, Game, Visuals, Movement, Player, Misc, Config.
- Player and mob box ESP with configurable range.
- Vanilla-style entity nameplates for selected ESP targets.
- Block ESP for chests, beds, and furnaces.
- FPS and coordinates HUD toggles.
- World-only horizontal projection stretch (does not change desktop or GUI resolution).
- FPS Boost reduces selected decorative ambient particles while preserving combat feedback.
- Auto Sprint toggle.
- Save and reload settings.

## Still in development
- Motion Blur and additional visual effects.
- ESP rendering through walls and in-game visual verification.
- Health and distance data integrated into the 3D nameplates.
- Additional menu polish and configurable visual colors.

A successful CI build confirms compilation only; it does not replace an in-game test on Minecraft 1.16.5.

## Build
GitHub Actions builds the mod on pushes. Open the **Actions** tab and download the `neirox-visual-jar` artifact from the latest successful run.

Requires Minecraft Java 1.16.5, Fabric Loader, Fabric API, and Java 17 for development builds.
