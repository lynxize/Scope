# Scope

A lightweight and programmable cross-platform zoom mod for Minecraft.

![Modrinth Downloads](https://img.shields.io/modrinth/dt/scope?label=Modrinth)

Just like the dozens of other zoom mods, this mod adds a keybind that lets the user zoom in their view.

Have you ever thought to yourself "I wish my zoom mod had a custom expression parser so I could program the feel of it myself"? No??? Well this mod has that anyway because I was bored. Feel free to use it, or don't, the basic options alone provide more configurability than most other mods have.

## Features
- Sane default zoom
- Small file size
- Optifine*, quick toggle, and cinematic presets
- Custom expression parser (literally infinite customizability)
- Multiplatform support (Fabric and NeoForge)
- Multiversion support (1.21.11 through 26.3)
- Very bored developer who will probably add whatever features you want

\**If you're using the Optifine preset I really do question your taste in zoom, Optifine's zoom feels awful*.

## Requirements
- (Fabric only) [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- (Fabric only) [Fabric API](https://modrinth.com/mod/fabric-api)
- (Fabric only) [ModMenu](https://modrinth.com/mod/modmenu) (optional)
- (NeoForge only) [Kotlin for Forge](https://modrinth.com/mod/kotlin-for-forge)
- (All platforms) [YACL](https://modrinth.com/mod/yacl) (optional)

Note that pre-3.0 versions (for Minecraft 1.21.1 and older) are ancient relics of the past and are unsupported.

## Usage
The default keybind is `C`, which can be changed through the normal Minecraft keybind options.

The config screen can be opened through the mod menu, or through `/scope config`. Most options are documented in the config menu.

The expression parser parses math expressions following standard operator precedence rules. Most functions like `sin`, `sqrt`, and `log` are available. "Conditionals" can be achieved through the `if` function, which returns either the second or third argument depending on whether the first argument is positive. For instance, `if(0.5, 1, 2)` will return `1`. I recommend looking at the [built-in presets](src/main/kotlin/dev/lynxize/scopemod/ZoomTransition.kt) for examples.

## Contributing
Contributions are totally welcome, including translations. [The source code](https://github.com/lynxize/scope) is licensed under the MIT license.
Feel free to report bugs or suggest new features on [the issue tracker](https://github.com/lynxize/scope/issues).

Originally a fork of [OkZoomer](https://modrinth.com/mod/ok-zoomer) v4, multiple rewrites ago. Some inspiration taken from both [Zoomify](https://modrinth.com/mod/zoomify) and [Do A Barrel Roll](https://modrinth.com/mod/do-a-barrel-roll) though I've never intentionally used code from either.

No AI code or assets are used.
