# N Client

Fabric client mod for **Minecraft 1.21.11** (Java 21, Fabric Loader >= 0.16, Fabric API).

- 60 modules across 6 tabs: Combat, Movement, Player, Render, World, Misc
- ClickGUI (**Right Shift**): left-click toggle, right-click settings, middle-click bind a key
- Custom title screen with a procedural animated **N** logo and the Exo 2 font (OFL)
- Settings, binds and enabled state save to `config/nclient.json`

## Build
```
gradle build        # needs Gradle 9.2+, output: build/libs/nclient-1.0.0.jar
```
Drop the jar in your `mods` folder next to Fabric API.

Intended for singleplayer and servers that permit client modifications. Many servers ban such mods.
