# ModernSpace Changelog

All notable changes to this project will be documented in this file.

---

## [0.3.2] - Unreleased

### 🐛 Fixes
* Creating a preset dimension no longer freezes the server for ~25 s: the campus machine catalog is built in the
  background when the server starts.
* Stone & Timber Lakes: machines are placed on the preset's authored sites (new `SitePacker`) instead of annexes
  outside the map, so the central teleporter finds a safe arrival for every site. Arrivals also accept raised ground.

### ✨ New
* **Stone & Timber Lakes Campus**: new 5000×5000 campus preset (Woodland Lakes v2, ported from GTL-Enhancedcore 5.5.9),
  with old-growth islands, lakes, woodland streets and 220 machine sites. Campus scenes gain the `taper` shape.
* **Plot and campus presets**: a personal dimension can now be created from a preset where each multiblock gets its
  own space (plot) in a grid, or from a whole campus layout. The preset is chosen on the dimension edit screen
  (or pasted as a share code), is locked once the dimension exists and can be disabled with `allowPlotPresets`.
* **Central teleporter**, portable central teleporter, virtual markers and the plot world controller to move
  between plots of a campus.
* GregTech is optional: with the GTO build of GTCEu (Java 21) the machine catalog fills the plots; without it the
  presets still load but have no machine plots. Not yet playtested with GregTech in the game.
* English, Portuguese (Brazil) and Simplified Chinese strings for all of the above.

### 🐛 Fixed
* **Central teleporter binding is verified across save and reload**: tests now prove that the terminal's campus binding
  is written to the saved chunk and read back, and that the portable teleporter keeps its binding in the item. The
  portable one is still tied to the exact campus layout, which comes from the machine catalog; when mods change it
  the item now says "the campus layout changed, bind again" instead of the generic bind prompt.
* **Entering a world no longer freezes for ~40 s**: decoding the plot settings (which happens when any world loads)
  built the whole campus machine catalog on the render thread, even in worlds without a campus. The "campus frames
  fit below the world height" check now runs only when a campus dimension is created or generated.
* **Machine catalog cache survives rebuilds**: the disk cache key is now the mod ids and versions plus the sorted list
  of multiblock ids and the catalog format, instead of every jar's size and modification time, so rebuilding a dev
  jar no longer throws the cache away. A first build is logged as a warning.
* **One creative tab**: the campus devices registered a second "Personal Space" tab with the same id, so the
  central teleporter and the other campus items went missing and the portal tooltip listed the tab twice. All
  ModernSpace items are now in a single tab.
* **Full-size machine plots**: a plot is now sized for the largest form of its multiblock, from every preview shape
  and from the pattern with each repeatable layer at its maximum, so modular machines (all modules or upgrades) and
  repeatable ones (such as the ME Storage at full length) fit in their plot.
* **Machines that work together stand together**: a mod can list a multiblock and its modules in
  `modernspace_campus_groups.json` at the root of its jar; the modules get plots right next to their main machine
  (members ending in `*` match by prefix).
* **Annex for oversized machines**: on a file preset (Quartz Works, Pink Dream) a multiblock no hall can hold, such as
  a megastructure, is no longer skipped: it gets an open-air annex of its own size against the campus edge nearest to
  the halls of its stage.
* **Faster dimension menu**: the campus machine catalog is saved in `config/modernspace/campus_catalog.json` and
  reused until a mod jar changes, so opening the portal menu no longer rebuilds it (it took 25+ seconds).
* **Floating portal in campus dimensions**: the arrival portal of a new plot or campus dimension was placed from the
  generator's height estimate, before the chunk existed, and could float in the sky; the chunk is now generated first.

## [0.3.1] - 2026-10-11

### ✨ New
* **Import from GregTech Nexus Addon**: worlds that used the Personal Space built into GTNA (0.6.x and older) are
  imported automatically the first time they open with ModernSpace. Personal dimensions, their settings, portals
  (blocks, items and their saved destinations) and players standing in a personal dimension all move to ModernSpace.
  Every file that is rewritten is backed up with a `.modernspace_backup` suffix, a dimension whose number is already
  used by ModernSpace is left untouched and logged, and the import runs once per world. Nothing runs while a GTNA
  version that still includes Personal Space is installed. Tested on a GTNA 0.5.2 world with six personal dimensions in the full GregTech Infinity Ascension pack: all six were imported and load as ModernSpace dimensions, and a second start does not import again.

## [0.3.0] - 2026-10-11

### ✨ New
* **Simplified Chinese** (`zh_cn`) translation.

### 🐛 Fixed
* **Extra portal from `/give` and quest rewards**: receiving a Personal Space portal also left a second, real portal
  on the ground. The dropped portal now stays a regular item entity (still fire-proof and invulnerable; only the void
  destroys it), so the temporary copy that `/give` drops disappears as it should. `/pspace give-portal` also applies
  its no-pickup-delay again.
* **Status effects lost when travelling**: going through a portal to or from a personal dimension cleared the
  client's status effects (e.g. infinite Night Vision), and the server refused to apply them again because it still
  had them. Effects are now resent after the teleport.

## [0.2.0] - 2026-10-09

### ✨ New
* **Creative tab**: ModernSpace now has its own creative tab ("Personal Space") with the portal.
* **Replace a layer's block**: each layer in the editor has a **⇄** button to swap its block while keeping its height (e.g. the white concrete of the roads preset).
* **GregTech CEu lamp variants**: lamps can be picked in all 8 variants — normal or inverted, with or without light, with or without bloom — with the right icon and name. Presets store them as `gtceu:white_lamp@inverted=true+bloom=false`; the `id@property=value` syntax works for any block in layers, boundaries, roads and center.

### 🐛 Fixes
* **Ores are never allowed**: blocks ending in `_ore` or tagged `#forge:ores` (e.g. GTCEu ores in granite, marble and basalt) are rejected regardless of the config, also server side.

---

## [0.1.0] - 2026-10-09

### Initial Release — Personal Dimensions for Modern Minecraft (Forge 1.20.1)

ModernSpace is a full standalone Forge 1.20.1 port and modern remaster of **PersonalSpace** from *GregTech: New Horizons*. It brings private, fully customizable pocket dimensions into modern Minecraft, powered at runtime by Infiniverse.

---

### 🌟 New Features & Highlights

#### 🌀 Personal Space Portal & Teleportation
* **Altar Gateway**: Craft and place the Personal Space Portal (obsidian base with an animated Nether Portal pool and floating enchanted spellbook).
* **One-Block Creation**: Placing an unlinked portal directly opens the in-game World Editor GUI.
* **Portable Link Memory**: Breaking an active portal retains its destination data inside the item stack, allowing players to relocate their portals anywhere in the world without losing access to their pocket realm.
* **Automatic Return Portal**: Saving your settings generates the runtime dimension and automatically spawns and links the return portal.

#### 🎨 Interactive In-Game World Editor GUI
* **Multi-Layer Terrain Builder**: Configure dimension floor layers block-by-block (Bedrock, Stone, Dirt, Grass, or any modded block) with customizable layer heights, search bar, and presets.
* **Legacy String & Registry Converter**: Full compatibility with classic GTNH preset strings and legacy `modid:name:meta` identifiers, automatically converting them to modern Minecraft resource locations and tags.
* **Atmosphere & Visual Controls**:
  * Customizable sky color via RGB picker.
  * Toggles for clouds, stars, and weather states.
  * Daylight cycle configuration: normal 24h cycle, eternal daytime, or eternal night.
* **Biome & Vegetation Control**: Pick any registered biome and toggle natural tree and flora generation.
* **Generation Lock Protection**: Terrain generation is locked upon first use to safeguard against chunk corruption. Server operators can grant **one** redesign via `/pspace allow-worldgen-change`. Visual settings (sky, clouds) can be re-tuned at any time.

#### 📐 Urban Planning: Streets & Lots Grid
* Divide your flat dimension into an organized urban grid of building plots (lots) separated by roads.
* Configurable street widths, lot sizes, and custom road/border blocks (concrete, stone, asphalt, etc.).
* Optional center marker block to easily locate the spawn origin.

#### ⚡ Tech Mod & GregTech CEu Modern Integration
* **Solar Power Compatibility (`gtceuSolarPanels`)**: GregTech CEu Modern solar panels, solar covers, and solar boilers detect sunlight and produce energy within personal space dimensions (enabled by default).
* **Wildcard Block Rules**: Server configs support path globs (e.g. `gtceu:*_casing`, `antiblocksrechiseled:*`, `#forge:stone`).
* **Safe Full-Cube Validation**: Wildcard block rules automatically validate that only solid, full-cube blocks are accepted, preventing client rendering glitches and server crashes.
* **Out-of-the-Box Mod Support**: Pre-configured support for GTCEu decorative blocks, GTCEu lamps, GTO ABS casings, and AntiBlocks Rechiseled.

#### ⌨️ Full Administration & Command Suite (`/pspace`)
Server-side permission-checked commands (Permission Level 2 / OP):
* `/pspace ls`: List all active personal space dimensions and their owners.
* `/pspace where <player>`: Inspect which dimension and coordinates a player is in.
* `/pspace tpx <player> <dim> [pos]`: Teleport players directly between dimensions.
* `/pspace give-portal <player> <dim> [pos]`: Generate pre-linked portal items for distribution or event rewards.
* `/pspace allow-worldgen-change <dim>`: Grant an operator override allowing a player one world generation redesign.
* `/pspace reload-config`: Live reload server configuration without downtime.

#### 🎨 Visual Identity & Assets
* Authorial Minecraft pixel art branding generated programmatically via Python.
* Full-resolution GitHub header banner (`banner.png`).
* Smooth 32-frame animated portal and floating book icon (`logo.gif`).
* In-game mod menu icon (`icon.png` / `logoFile` in `mods.toml`).

---

### 📦 Dependencies & Requirements

* **Minecraft**: `1.20.1`
* **Forge**: `47.1.0` or newer
* **[Infiniverse](https://www.curseforge.com/minecraft/mc-mods/infiniverse)**: `1.0.0.5` or newer (**Required on both client and server**)

---

### 🤝 Credits & Acknowledgements

* **GTNewHorizons/PersonalSpace** (LGPL-3.0) by **eigenraven** and the GTNH team for the original mod design, presets, math, and widget sheet.
* **Crazerium/PersonalSpace-Unofficial** (LGPL-3.0) by **Crazerium** for chunk generator implementation reference.
* **Infiniverse** (MIT) by **Commoble** for the runtime dimension API.
* **GregTech Nexus Addon** by **Raishxn** where the 1.20.1 port was originally developed.
