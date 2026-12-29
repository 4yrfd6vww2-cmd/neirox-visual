# NEIROX VISUAL

A client-side Fabric mod project for Minecraft Java 1.16.5.

## Controls
- Press `0` to open or close the NEIROX menu.
- Settings are stored in `.minecraft/config/neirox-visual.properties`.

## Implemented in source
- Category-based menu: ESP, Game, Visuals, Movement, Player, Misc, Config.
- Player and mob box ESP with configurable range and color presets.
- Optional through-wall ESP render layer (requires in-game visual verification).
- Vanilla-style entity nameplates for selected ESP targets.
- Block ESP for chests, beds, and furnaces.
- FPS, coordinates, nearby entity health and distance HUD toggles.
- World-only horizontal projection stretch (does not change desktop or GUI resolution).
- FPS Boost reduces selected decorative ambient particles while preserving combat feedback.
- Auto Sprint and Omni Sprint toggles.
- Fullbright with original gamma restoration and No Hurt Camera.
- Reduced decorative particles.
- Multiple named CFG profiles with paging, create, overwrite, load, and persistent settings.
- Temporal Motion Blur shader effect with adjustable 0–90% intensity (requires Satin, bundled with the mod).
- Combat visuals: colored hit particles (purple/cyan/red), optional hit sound, kill burst, configurable hit-range circle, and HUD hit counter.

## Still in development
- Trails, jump circles, sword slash, custom hand animation, weather/atmosphere effects, expanded HUD editor, and utility modules are planned for subsequent stages.
- In-game verification of ESP, World Stretch, Fullbright, and movement options.
- Health and distance integrated directly into 3D nameplates (currently available in the HUD list).

A successful CI build confirms compilation only; it does not replace an in-game test on Minecraft 1.16.5.

## Build
GitHub Actions builds the mod on pushes. Open the **Actions** tab and download the `neirox-visual-jar` artifact from the latest successful run.

Requires Minecraft Java 1.16.5, Fabric Loader, Fabric API, and Java 17 for development builds.
