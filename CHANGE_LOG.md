# Changelog

## [2.4.2] - 2026-12-28

### Feature
* Requires Galacticraft Legacy 4.0.7
* Merge SteveKunG's Lib into More Planets, no longer required additional mod to play
* Added Black Hole Explosion Strength config, default is 32 (was always 128)
* Added power source status messages to Nuclear Waste Generator, when the source is not found or incomplete
* Black Hole Storage can now store 1 million experience points
* Sealable Nuclear Waste Rod now transfers energy 2x faster than Aluminum Wire when the whole line is made of rods
* Star configs are now applied without restarting the world

### Bug Fixes
* Fixed Infected Zombie not spawning with Chicken Jockey
* Fixed server crash when a machine from other mods breaks infected blocks
* Fixed server crash from invalid packets
* Fixed crash when a Koentus Meteor hits an entity
* Fixed crash when more than one multiblock guide is active
* Fixed crash when the survival planet in the config doesn't exist
* Fixed Black Hole Storage giving a different amount of experience than it took in
* Fixed other players being able to change settings of a Black Hole Storage they don't own
* Fixed Black Hole Storage and Nuclear Waste Tank not showing their fluid to other mods
* Fixed Shield Generator keeping its upgraded damage and size after the upgrades are removed
* Fixed Shield Generator still blocking spawns and teleports when switched off or empty
* Fixed Sealable Nuclear Waste Rod accepting only a tenth of the Forge Energy
* Fixed Dark Energy Receiver not removing all of its blocks in some directions
* Fixed Space Warper Core with a custom name being treated as linked
* Fixed Space Warp Pad deleting the core inside when another one is inserted
* Fixed renamed Shield Generator, Black Hole Storage and Nuclear Waste Tank losing their default data when placed
* Fixed Laser Gun not using bullets and energy from the offhand
* Fixed Laser Bullet damage growing without limit, destroying dropped items and loading chunks
* Fixed dropped items desync on Dark Energy Core, Dark Energy Receiver and Space Warp Pad
* Fixed large bosses disappearing from certain camera angles
* Fixed Vein Floater changing the Overworld weather, now it's only affected on Nibiru
* Fixed Vein Floater being hurt by lightning, fire, lava and its own minions
* Fixed Juicer spawning when a creative player breaks a Juicer Egg
* Fixed more than one Juicer spawning from a single Juicer Egg
* Fixed Infected Purlonite Bomb and Tentacle explosions ignoring the mob griefing rule
* Fixed Black Hole destroying unbreakable blocks
* Fixed Chalos dungeons not generating in new chunks
* Fixed various issues with dungeon generation
* Fixed Crashed Alien Ship and Crashed Alien Probe causing lag by loading extra chunks
* Fixed torches dropping as items in dungeons and Diona Mineshafts
* Fixed wrong spelled biomes 'moutain' to 'mountain'

### Misc
* Optimized textures size
* Restore Chalos Cloud Renderer
* Improved performance of Shield Generator, Dark Energy Receiver, Juicer Egg, Vein Portal and star rendering
* Black Hole now uses a single rotating texture instead of 24
* Black Hole particles now come from every direction
* Alien Beam on Diona now lasts longer and appears more often
* Chalos and Nibiru now use a parachute on planet entry
* Chat messages are now translated by the game client instead of the server
* Only the world owner or an operator can change the survival planet
* Removed Infected Purlonite Data Parameter ID config