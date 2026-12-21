# UNSTABLE SMP — Fabric 1.21.11

A starter mod project for the Unstable SMP world archive and control center.

## Target versions
- Minecraft Java **1.21.11**
- Fabric Loader **0.19.3+**
- Fabric API **0.141.4+1.21.11**
- Java **21**
- VexBot **3.3.44 for MC 1.21.11** (optional; needed for automatic bot encounters)

## Features in this project
- **F9 Control Center**: teleport shortcuts, orbital token, VexBot controls, build archive.
- **Teleport shortcuts**: Spawn, Cindercrest, Scandal, End Base, Orbital Station.
- **Orbital Beacon**: `/usmp orbital` gives a named Echo Shard.
- **VexBot integration**: uses reflection against the public `vexbot.api.VexBotApi` class so the VexBot JAR does not need to be bundled or redistributed.
- **Random encounters**: when enabled, requests a VexBot spawn every random 3–7 minutes near a random online player, on a safe surface, then requests random gear.
- **Build archive**: includes the two user-provided Litematica schematics in `/schematics`.
- **Build concepts**: see `docs/BUILD_ARCHIVE.md`.

## Important notes
1. VexBot's own metadata identifies it as a PvP training bot. The random encounter system uses its spawn and random-gear API; it does not turn the bots into full NPC villagers, traders, or story characters.
2. The VexBot JAR is not bundled because its metadata declares an all-rights-reserved license. Put your own `vexbot-3.3.44+mc1.21.11.jar` in the instance `mods` folder.
3. Teleport coordinates are starter placeholders. Edit the `coordinates()` method in `UnstableSMPMod.java` to match your world before using the location buttons. Spawn defaults to `0 100 0`, Cindercrest to `120 90 -80`, Scandal to `-240 80 160`, End Base to `100 65 -100` in The End, Orbital to `0 180 0`.
4. Admin actions require permission level 2 (operator). The F9 menu is client-side; teleport and bot actions run on the integrated/dedicated server through `/usmp` commands.
5. The uploaded `.litematic` files are source schematics, not automatically placed structures. Use Litematica's placement tools to paste them into your world. Make a world backup first.

## Build locally
1. Install JDK 21.
2. Extract this ZIP.
3. Open the folder in IntelliJ IDEA, or open a terminal in it.
4. Run `gradle build`.
5. The distributable JAR is created in `build/libs/` (choose `unstable-smp-1.0.0.jar`, not the sources JAR).
6. Put the built mod JAR, Fabric API, and your VexBot JAR into the same Fabric 1.21.11 `mods` folder.

## Build with GitHub
1. Create an empty GitHub repository.
2. Upload the contents of this ZIP to the repository.
3. Open **Actions** and run **Build Unstable SMP Mod** (or push a commit).
4. Open the completed workflow and download the artifact named `unstable-smp-fabric-1.21.11`.
5. Put the resulting JAR into your Fabric 1.21.11 `mods` folder.

## Commands
- `/usmp help`
- `/usmp tp spawn`
- `/usmp tp cindercrest`
- `/usmp tp scandal`
- `/usmp tp endbase`
- `/usmp tp orbital`
- `/usmp orbital`
- `/usmp bots on`
- `/usmp bots off`
- `/usmp bots list`
- `/usmp botspawn`
- `/usmp archive`
