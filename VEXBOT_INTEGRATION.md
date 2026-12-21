# VexBot integration notes

The supplied VexBot 3.3.44 JAR contains `vexbot.api.VexBotApi` with these public methods:
- `spawnBot(MinecraftServer, String, Vec3d, float, String): boolean`
- `giveRandomGear(ServerPlayerEntity): void`
- `listBots(): List<String>`
- `resolveBot(MinecraftServer, String): ServerPlayerEntity`
- `despawnBot(MinecraftServer, String): boolean`

The mod calls these methods reflectively so it can compile without redistributing or embedding VexBot. If VexBot is absent, automatic bot spawning is disabled after the first attempted spawn. The API call is made server-side.
