# Doomsday Invasions - A Minecraft Dimensional Incursion Mod

Doomsday Invasions is a Fabric mod for Minecraft that turns the Nether and The End into hostile "planets" which periodically launch doomsday incursions into the Overworld. Strike forces of dimension-themed mobs (Wither Skeletons, Blazes, Endermen, Phantoms) spawn near random players, and players can fight back with two counterstrike weapons: the Nether Star Bomb, whose massive blast repels an entire incursion whose rally point lies within range, and the Beacon Laser, a piercing beam fired along beacon beams that vaporizes raiders and can shatter an incursion. For an endgame resolution, the Dimensional Fusion Core permanently fuses the dimensions, ending the war forever and disabling all future incursions.

## Install

1. Install the Fabric Loader for Minecraft 26.3 (loader 0.20.1 or newer) and Java 25 or newer.
2. Download and place Fabric API (any recent version) into your `mods` folder.
3. Download the Doomsday Invasions mod JAR (version 1.0.0) from GitHub Releases or the EnderDevelopment marketplace.
4. Place the mod JAR into your `mods` folder alongside Fabric API.
5. Start the game or server. The mod works in singleplayer and on dedicated servers (environment: `*`).

## Use

**Incursions (automatic):**
1. Play in the Overworld. Every 10 minutes, if players are online, an incursion can begin: a strike force of 12 raiders spawns near a randomly chosen player and a server-wide broadcast announces it.
2. Track the announcement message to find the incursion's rally point.

**Counterstrikes:**
3. Nether Star Bomb: right-click while holding the item (stack up to 16, 5 second cooldown). It detonates a 6.0-power explosion targeting mobs, and any active incursion with a rally point within 64 blocks is repelled - all persistent raiders in range are removed with a portal effect.
4. Beacon Laser: right-click a beacon or a beacon beam while holding the item. It fires a piercing beam up to 96 blocks that deals 40 magic damage to monsters within 3 blocks of the beam, and repels incursions whose rally point lies near the laser origin. The item has 64 durability and a 2 second cooldown.

**Endgame fusion:**
5. Dimensional Fusion Core: right-click while holding it. All active incursions end, persistent raiders near the user are discarded with a reverse-portal effect, every online player receives a beacon, and all future incursions are permanently disabled for the session.

**Commands (permission level 2 / ops):**
- `/doomsday status` - shows the fusion state and whether incursions are active.
- `/doomsday fuse` - fuses the dimensions immediately (same effect as the Fusion Core, minus the items).
- `/doomsday setFused <true|false>` - manually set the fused state.

**Creative tabs:** Nether Star Bomb and Beacon Laser appear in the Combat tab; Fusion Core and Incursion Beacon appear in the Ingredients tab.

**Note:** The fusion state resets on server restart. Re-fuse (or use `/doomsday setFused true`) after restarting to keep incursions disabled.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/18773070-a7c4-4ad0-bc02-116189c9654d?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=18773070-a7c4-4ad0-bc02-116189c9654d
