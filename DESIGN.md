# BROMAX's Pestilence — design

A tame take on Scape and Run: Parasites, rebuilt around a medieval plague, for **Sovereign 202**
(NeoForge 1.21.1). Roughly 60–80% of SRP's scope. The plague should be a real problem a player has
to manage; generation is tuned so that leaving it alone makes things actively worse.

S202 rules apply: hard but fair, low RNG, every threat readable (telegraphed, announced, visible),
first-person friendly (no screen effects that hide combat).

## SRP mapping

| SRP | Pestilence | Tame twist |
|---|---|---|
| Evolution phases | Pestilence phases 0–8 from Plague Points | Phases go back down: curing, cleansing, burning corpses, bosses |
| Assimilation | The Afflicted: plague deaths leave corpses that rise | Players never convert; burned corpses never rise |
| Infested biome | The Blight: dead soil, withered crops, fetid water | Slow, capped per chunk, fully reversible, never player blocks |
| Nodes / nexus | Rat Warrens, Plague Pits, Miasma Wells (stages I–IV) | Visible landmarks, destroy them to relieve pressure |
| Call of the Hive | The Rot (late disease, converts mobs) | Mobs only |
| Living/Sentient gear | Consecrated gear, levels from cures and cleansing | |
| Status effects | Miasma, Dread, Delirium, Stench, Rotting | Annoying, never lethal, never blinding |

## Phases

| # | Name | Unlocks |
|---|---|---|
| 0 | Dormant | Plague rats (reduced), bubonic plague |
| 1 | Whispers | Full rat spawns |
| 2 | Murrain | Animals catch the plague and die of it; corpses; Afflicted animals rise |
| 3 | Rat Season | Afflicted animals spawn at night; Rat King; rat warrens |
| 4 | Outbreak | Villages get sick; villagers die of it; the Blight |
| 5 | Heralds | Herald mobs, plague pits |
| 6 | Black Death | Gravewarden; miasma wells |
| 7 | Danse Macabre | Everything denser, the Rot |
| 8 | The Pale Rider | The end boss |

## Systems (build order)

Status: 1 done (0.2.0), 2 done (0.3.0), 3 done (0.4.0), 4 done (0.5.0), 5 done (0.6.0), 6 done (0.7.0), 7 done (0.8.0): all systems built, nothing playtested yet. System 6 change: the Lazaretto is the one built structure (tools/lazaretto.py writes its NBT); ossuary dropped, warrens/pits/plague villages are dynamic. System 3 changes: no separate alembic (heated recipes need a fire, campfire or lit brazier within 2 blocks of the table); Sweating Sickness moves to 7 (seasons); The Rot moves to 5. System 4 change: plague villages are real villages converted the first time a player finds them (phase 5+), not a separate worldgen structure.

1. **Phases, corpses and pyres, Afflicted animals**: world Plague Points, announcements, `/pestilence`;
   corpse entity (flies, rises after a delay; burn it, haul it, or keep it near a lit pyre);
   Afflicted cow, pig, sheep, chicken, horse, wolf; miasma clouds; mobs die of late-stage plague.
2. **Nests and the Blight**: Rat Warren / Plague Pit / Miasma Well (staged), blight spread, quicklime,
   herb brazier, cleansing.
3. **Apothecary**: herbs (garlic, rue, sage, wormwood, rosemary) in worldgen, Apothecary Table,
   mortar and pestle, drying rack, alembic; disease roster (bubonic, pneumonic, septicemic,
   dysentery, sweating sickness, the Rot) with shared symptoms and a diagnosis kit; lancet, leeches,
   poultices, censer; full plague doctor outfit with set bonus.
4. **Villages**: house-to-house outbreaks, plague crosses (quarantine), Physician profession,
   villages that survive (rewards) or fall (plague village structure).
5. **Heralds**: Plague Bearer, Gravedigger, Flagellant, Censer Monk, Ratcatcher, Miasma Wraith,
   Mourner, Bone Collector, Pustule. Remaining vermin: Sewer Rat, Bloated Rat, Burrower, Rat Swarm,
   Flea Cloud, Carrion Crow, Fly Swarm.
6. **Bosses and dungeon**: Rat King, the Gravewarden (lazaretto dungeon), the Pale Rider.
   Structures: plague village, lazaretto, ossuary, warrens, pits.
7. **Gear and integration**: Consecrated gear, fire weapons, quicklime/fumigation bombs, rat-leather
   and bone tiers; Curios (mask, pomander), Serene Seasons, Lycanites coexistence.

Afflicted roster target: villager, wandering trader, pillager, vindicator, cow, pig, sheep, chicken,
horse, wolf, fox, Pestilent Dead. Only flesh-and-blood mobs can be Afflicted.

## Assets

`tools/gen_assets.py` builds every model, animation and texture from cube lists; edit there and
rerun. `tools/preview.py` renders a contact sheet of a model for review without the game;
`tools/preview_block.py` does the same for block models, reading vanilla textures from the MC client jar.

## System 7 as built

Gear: Pyre Torch, Quicklime Bomb, Fumigation Bomb (thrown brazier), Consecrated Cleaver (levels from
deeds: cures 2, corpses burned 1, nests 3, villages saved 5, bosses 10; thresholds 10/30/60/100),
Pomander (halves airborne exposure), Plaguebane Amulet (from the Heart of the Pestilence: full immunity).
Integrations: Curios (mask in head slot; charms in necklace/charm), Cold Sweat (fevers raise core
temperature; overheating brings Sweating Sickness, cured by sleep), Lycanites (no plague hosts among
its mobs; `naturalSpawnRate` config to thin our spawns). S202 has no Serene Seasons, so seasons
were swapped for Cold Sweat. Rat-leather and bone tiers were cut as filler.

## Backlog (Glenn, 2026-10-06, after 0.8.0)

1. **Blackblight**: a secret phase 9 with its own boss and the deadliest infection: a Blackblight effect
   with 10 stages that kills outright at stage 10. Keep it opt-in and heavily telegraphed.
   **DONE**: phase 9 (`Phase.BLACKBLIGHT`, a flag in PestilenceData; points stop mattering). Trigger:
   use the Heart on a lit pyre at night at phase 8, twice within 10s (first use only warns); refused
   under VANILLA_PLUS or `allowBlackblight=false`. The Black Bloom (500 HP, armour 6, stationary,
   fire x2) replaces the pyre: every 5s pulses (35% Blackblight to players within 16), raises up to 4
   pustules, blackens soil/leaves out to radius 24 over time. Blackblight effect: stages 1-9 of
   `blackblightStageTicks` (1800) each, -0.5 heart per stage, darkness 3+, weakness 5+, slowness and
   wither 7+; stage 10 kills (bromaxpestilence:blackblight damage, bypasses armour/protection).
   Spreads from stage 4+ (3 blocks, mask/censer halve it), 8% per Afflicted bite in phase 9.
   Theriac: back 2 stages (cures at 1-2). Amulet useless. Bloom's death cures all and resets to 0.
   `/pestilence blackblight unleash|end|infect <targets> [stage]`. Book: The Blackblight.
2. **Warnings and opt-outs**: at every phase change, offer a clickable prompt to stop the Pestilence
   advancing (caps the phase). Supports a lighter, "vanilla+-ish" plague. Host/op only in multiplayer.
   Pair with config presets: Vanilla+, Standard, Grim.
   **DONE**: `difficulty.preset` (VANILLA_PLUS caps at phase 4, x0.5 growth, x0.6 contagion/spawns, no
   fallen villages; GRIM x1.6 growth, x1.4 contagion, no natural recovery), `difficulty.maxPhase`,
   `/pestilence halt [phase]` and `/pestilence resume` (op or singleplayer host), a clickable halt prompt
   and a "next phase" warning on every rise, persisted `halt` in the phase data. Book: Staying the Tide.
3. **More weapons**: 3 more, spread through the progression, each with its own attack speed
   (candidates: fast Bone Saw, slow smoke-clearing Censer Flail, long-reach Gravedigger's Spade).
   **DONE**: Bone Saw (iron, 4 dmg / 2.6 speed; saws corpses into 2-4 bones + ichor, 25% contact
   risk scaled by garb), Censer Flail (10 dmg / 0.7 speed; hits clear miasma + vermin clouds within 3,
   x2 vs Miasma Wraiths), Gravedigger's Spade (shovel, 7.5 dmg / 1.0 speed, +1.5 entity / +1 block
   reach; buries corpses for half a burn's points and a deed; replaces the Gravedigger's iron shovel
   drop). Icons: remaster round 12 (also the bracelet and monocle charms). Book: Tools of the Trade.
4. **Curios first**: render the mask and charms on the player (ICurioRenderer), add more charm-slot
   items, and design gear around slots.
   **DONE**: slots head (mask), necklace (amulet, pomander), charm (pomander, monocle), bracelet
   (Rat-tail Bracelet: vermin bites/swarms/fleas/flies can't infect), belt (censer: smokes while lit,
   ticked from the player tick). Physician's Monocle sends stage-tinted motes over sick mobs in sight to
   the wearer only. ICurioRenderers (client/CurioRenderers, loaded only with Curios): mask via its
   GeoArmorRenderer, the rest as item sprites pinned to head/body/arm. Offhand fallback without Curios.
5. **Farming feeds the plague**: growing and harvesting crops speeds the Pestilence up (granaries draw
   rats), so farming carries a cost.
   **DONE**: from phase 1, each mature crop a player harvests adds `farming.pointsHarvest` (0.25); every
   `ratInterval` a farm of 16+ (farmland, hay/composter x4) near a player draws 1-3 Plague Rats at night
   (any hour with 4+ stores, a granary), each eating the crop it emerges from. Book: The Harvest.
6. **Texture pass**: **DONE** (items, effects, blocks and mob models remastered).

Claude's additions:
- A playtest before any of the above.
- Custom sounds (cough, squeak, bell, Rider).
- Advancements and S202 questbook hooks. **Advancements DONE** (0.9.0): 18 in a `pestilence/` tree,
  vanilla triggers where possible; burn/lime/bury, full consecration, saved village, halt, Blackblight
  unleashed and Last Breath are `minecraft:impossible` granted via ModAdvancements. Quest hooks: Glenn,
  in-game.
- BMM/BHB weapon-profile integration for the new weapons.

## Forms (0.10.0, 2026-10-10)

Glenn: take SRP's "concentrated, evolved clumps of disease" idea without SRP's body horror. Forms read as
rats, rags, soot, fog and mould: no exposed flesh, wounds or extra eyes. Everything is telegraphed.

| SRP | Pestilence |
|---|---|
| Merge: infected melt into Moving Flesh, which fuses and grows into a Primitive | **Coalescence**: Afflicted (not Heralds) with `coalesceKills` kills (half beside a nest), `coalesceGroup` of them within 4 blocks, stop and smoke for 3 s, then become a **Miasma Clot**. Fire breaks the telegraph. Unburned corpses lying 3+ together may coalesce instead of rising (`corpseCoalesceChance`). From `coalescePhase` (4). |
| Moving Flesh | **Miasma Clot**: slow, weak, foul to breathe near; drifts to other clots and ready Afflicted and absorbs them (mass). At `clotMassForForm` it churns for 5 s (announced) and condenses into a Lesser Form. Fire x2, brazier/censer smoke hurts it. |
| Primitive -> Adapted -> Pure by kills | **Lesser -> Greater -> Pestilent** by kills (`greaterKills` 5 from phase 6, `pestilentKills` 12 from phase 7); 3 s churn and an announcement first. x1/1.6/2.4 health, x1/1.3/1.7 damage, x1/1.2/1.4 size; Pestilent gets a boss bar. |
| Damage adaptation (fire/lightning reset) | **Hardening**: per kind of harm (melee, projectile, magic, explosion) every 2 hits add a stack, `adaptPerStack` (12%) each, up to `adaptMaxStacks` (5). Clank + grey dust on each new stack. Fire, lightning, the Consecrated Cleaver and brazier/censer smoke strip it all; fire also does x1.5. |
| Reinforcements (Beckons) | A Form hurt below half, and again on death, makes the nearest nest within 32 send 1+tier of its breed. No nest, no help. |
| Carriers / things inside victims | The Gnawing Mass sheds rats at each quarter of health lost. |
| Call of the Hive | The Mouldhusk's spore burst spreads the Rot. |

Lines (the nearest nest picks; the Rot takes 40% from phase 7):
- **Gnawing Mass** (bubonic, warren): heap of rats in one shape; sheds 1+tier rats per quarter health.
- **Choking Shade** (pneumonic, well): hooded column of fog; 1 s loud inhale, then a line of 2+tier miasma clouds.
- **Blackened** (septicemic, pit): quick soot figure; Weakness (Slowness when Pestilent) on hit; blights the ground it walks.
- **Mouldhusk** (the Rot, phase 7+): slow fungal husk; 1.5 s swell, then a spore burst (Rot chance, Rotting on players).

Points: coalesce +5, Form born +15, grows +20, killed by a player -10 x tier. Art: `tools/forms_assets.py`
(separate from gen_assets so nothing else is rebuilt). Book: The Forms (Enemies).

## Scourges (0.11, 2026-12-10)

Glenn: "a little more of a sweaty experience": huge, block-breaking, high-damage, rare elites that are evolved
pestilent forms, after SRP's Pure/Preeminent tier (Longarms-style striders, Overlord-style brutes, burrowers).
Still the Forms tone rule (rats, rags, soot, fog, mould) and every big attack is telegraphed.

- **Where from:** a Pestilent Form with `ascendKills` (20) more kills churns 6 s (announced) and becomes one of
  its line's two Scourges; or, from `minPhase` (6), at night a player in a Plague Zone core has `zoneChance`
  (0.03) per `checkTicks` (600) that one rises 24-36 blocks away. World cap `maxLoaded` 2, `spacing` 128.
- **Stats are Vanilla+ by default** (Glenn, 2026-12-10): Ravager/Iron Golem class. A harsher pack (S202) raises
  `healthMultiplier` / `damageMultiplier`; the first draft was roughly x1.8 health and x1.6 damage of these.
- **Shared:** a Pestilent FormMob underneath (hardening, nest calls, red boss bar, fire strips), `minHits` 6,
  `regen` 1 HP/s (not burning or in smoke), damage/health multipliers, drops 6 Form Remains + 3-5 Ichor,
  `pointsKilled` -40. Base code `entity/scourge/ScourgeMob` (synced action + wind-up animation per attack),
  spawning and break rules `world/Scourges`, config section `scourges` in the dangers toml.
- **Breaking** (Glenn: stop at stone hardness): `maxHardness` 2.0 = stone, cobble, bricks, wood; never
  block entities, `#bromaxpestilence:scourge_proof`, unbreakable blocks, or inside a lit brazier's circle;
  needs mobGriefing. With no path to its target a Scourge walks straight at it and breaks through.

| Scourge | Line | Size (w x h) | HP / armour | Signature (base damage) | Breaks |
|---|---|---|---|---|---|
| Stiltshade | Choking Shade | 1.4 x 5.0 | 120 / 4 | 0.8 s arm raise, 5.5-block 150° sweep (14); steps 2 high | light |
| Carrion Shroud | Choking Shade | 2.6 x 1.4 | 90 / 2 | circles, drops miasma; 1.1 s shriek, dive (10) + lift ~8 blocks; sneak or a 3+ hit frees you | light |
| Cinderhound | Blackened | 1.6 x 1.8 | 100 / 4 | fastest, climbs walls; 0.7 s crouch, 16-block pounce (12 + fire); flees briefly when set alight | wood |
| Ash Sower | Blackened | 1.2 x 3.4 | 100 / 4 | keeps 8-16 away, soot bombs (9) with an ember landing ring, craters soil; censer swing up close | wood / soil |
| Mould Colossus | Mouldhusk | 2.0 x 4.4 | 150 / 6 | 1 s ring-marked slam (16); tears up and hurls a block (12); short wall-breaking charge (14) | heavy |
| Rotbell | Mouldhusk | 1.6 x 3.6 | 140 / 6 | 1.25 s bell lift, toll: 6-block shockwave (8) shatters glass, buffs plague mobs, every 2nd toll calls 3 | heavy |
| Warren Titan | Gnawing Mass | 2.2 x 2.6 | 140 / 6 | burrows (only blasts hurt it), churned-earth trail, 1.6 s rumble ring, erupts (15) + 2 rats | heavy |
| Gnawing Ram | Gnawing Mass | 2.0 x 2.2 | 130 / 8 | 1.1 s scrape, 30-block charge through walls (16); hitting an unbreakable block stuns it 3 s (x1.5 damage taken) | heavy |

| Sunken Hulk | any (water) | 2.6 x 1.6 | 130 / 6 | swims fast, crawls on land; 1 s bubble wake, ram (14) smashes boats; drags a swimmer under 2 s (sneak/hit frees); surfaces with miasma | wood |

The Sunken Hulk: a Form that ascends in water becomes one; zone-core spawns pick it when the player is swimming or boating.

### Dead-carts (SRP Dispatcher, 2026-12-10)
From phase 4 (`carts` config: chance 0.05 per player per 2 min, 1 loaded), a cart of shrouded dead pulled by a sick horse
sets out 64-96 blocks away toward a spot 16-40 from a player (never within 32 of any bed or respawn point), announced with
a direction. Handbell every 2.5 s, halts 10 s every ~20 blocks, never fights; two Afflicted Villagers escort it. Arrival:
a young nest where it stands, 3 corpses, +15 points. Broken by a player: -8 points. Drives straight at its waypoint when
pathfinding gives up (it is 1.8 wide). Code `entity/PlagueCart`, `world/Carts`. Glenn rejected "remains crawl home" (too hard to prevent).

Art: `tools/scourge_assets.py` (drawn at real size, 16 px = 1 block). Book: The Scourges (Enemies). Tests: 5 GameTests.

### Infestation (2026-12-10)
Blight reaching dirt/coarse dirt, stone, cobblestone, sand, gravel, mud or a vanilla log turns it into an infested block
(`world/Infestation`, `block/InfestedBlock`, `InfestedLogBlock` keeps species + axis). Random tick: 35% to infest one
exposed neighbour if a nest is within 48 or it sits in a Plague Zone; 4% Plague Fungus on top (max 3 in 7x7; breaking
it puffs a 1.5 miasma). Permanent until cleansed (Blight.heal: quicklime, Hallowed Water, quicklime bombs, brazier,
Knell death) or dug (drops the clean block's loot; 8% plague rat, flies from logs). Never in a brazier circle. Config
`infestation`. Chosen defaults (Glenn asked for "more blocks", the 3 open questions were not answered): no player-
build detection (braziers protect bases), stays after its source dies but stops spreading. Not done: extra spawns on
infested ground.

### Text, tab and eggs (2026-12-10)
The 0.11 WIP shipped with ~170 untranslated keys; all written. GameTests `everythingHasAName` (items/blocks/entities/
effects + tooltip keys) and `everyItemHasAPlaceInTheTab` (`TabOrder.ORDER`) now guard both. Spawn eggs carry their
class: "(Ally/Vermin/Afflicted/Herald/Plague/Form/Scourge/Boss)". Bezoar Stone had no effect: now poison, wither,
Rotting and Delirium wear off twice as fast.

### Allies (2026-12-10, Glenn locked all 8)
Class Ally (`entity/ally`, `world/Allies`, `AllyRegistry`; config `allies`, health/damage multipliers 1.0 = Vanilla+).
Plague Doctor (existing); Watchman (village, phase 4+, 2 per village, 30 HP/5 dmg/6 armour, alarm on Herald/Knell/Scourge:
bell + Glowing + chat, 60 s cooldown); Ratter (stray terrier in villages, tame with rat tails 1/3, hunts rats/swarms, digs
burrows, rat tail when tame = growls toward nearest Rat Warren within 96); Searcher (village with a lit pyre within 24,
phase 2+, ignites corpses, flees); Herbwife (trader, 2%/min, camps at night with a fuelled herb brazier she removes at
dawn); Mendicant Friar (trader, phase 5+, 1%/min, blessing clears Dread/Delirium once per player per visit, lights one
unlit Votive Shrine as a tallow votive); Lazaretto Nurse (lit herb brazier + 2 bed heads within 8 near a player; every
10 s with supply: Regeneration I to hurt/sick players, a sick person a stage down; supply 8, max 32, dried herb +1,
vinegar bandage +3); Hallowed Knight (Hallowed Votive lit at night, once per night per player, 40 HP/7 dmg/10 armour,
hunts Heralds and Knells, follows the caller, leaves at dawn). Allies never catch the plague (`Plague.canCatch`).
Spawns use open floor near the target height (works indoors). Models: tools/ally_assets.py.

## Smarter AI and the freshness pass (2026-12-10)

- **PackChaseGoal** (entity/ai): replaces MeleeAttackGoal for the Afflicted, Heralds, Forms and plague rats. Pack members take flank slots around a shared target, go around a raised shield, and zig-zag at someone holding a drawn bow. Mobs implementing `PackChaseGoal.Pause` hold the chase during their own tells (fox retreat, goat charge, llama spit, rat dart, Shade inhale, Mouldhusk/Gnawing Mass swell).
- **Moves** (entity/ai/Move + AfflictedMob): telegraphed specials with a wind-up (stop, face, dust puffs, cue sound, `action.<name>` animation from tools/move_anims.py), then the strike. A player hit for 25%+ max HP during a wind-up staggers it (half cooldown). The three bosses' old `tickCount %` timer attacks are now Moves too: Rat King squeal/ram; Pale Rider toll/volley/ride_down/miasma_rain; Gravewarden raise/leap (slams on landing)/stomp/miasma_ring.
- Rats bite and dart back; Blackened sometimes sidesteps a swing; Gnawing Mass swells, then engulfs.
- Tone pass: old beasts' sores became mould spots and their ribs became mange (tools/vanilla_afflicted.py). The Flagellant is robed and no longer whips itself. The Rat King is a heaped knot with leather tails and a crowned king on top.
- Treatise: tells added for the old mobs; pages added for the 0.11 mobs and the Death-Knell; the Gravewarden has a "Its Tells" page.
- Tests: everyMoveHasItsWindupAnimation, cowTelegraphsThenTramples, heavyBlowStaggersAWindup (56 total).

### Upload prep (2026-12-10)
- 0.11 gear had no way to be obtained. Added 37 recipes (Hallowed Steel = 2 iron + gold + Form Remains + quicklime; Blightmass = 2 Form Remains + ichor + rotten flesh; armour/weapons on vanilla patterns; charms; votives; Votive Shrine; Watch Ledger). Numbers are first guesses for Glenn's balance pass.
- 0.11 charms were in no Curios slot; added a `ring` slot and tagged all of them.
- Treatise: new entries Plague Zones, Hunts and Omens, What It Learns, Votives and the Ledger, Hallowed Arms, Blightborn; new charms added to Charms.
- GameTests `everyItemCanBeObtained` (recipe or listed natural/drop) and `everyCharmHasACuriosSlot` (58 total).
- Gallery: `tools/showcase.py` + `./gradlew runClient -PpestShowcase=<file>` (client/DevPreview gallery mode); shots in art/gallery-0.11.
