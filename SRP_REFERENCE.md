# Scape and Run: Parasites: full reference and gap analysis for Pestilence

Source: SRParasites 1.10.9 (1.12.2, released 2026-09-01, All Rights Reserved), studied 2026-12-06. I read its
config (2,348 settings with defaults and descriptions), the English lang file (144 entities, ~316 items, ~392
blocks, 37 effects, 353 bestiary lines, lore, help pages) and the decompiled code where the config was silent.
The fandom wiki refuses automated fetches; the jar's own bestiary and help pages covered the same ground.

**Licence note:** SRP is All Rights Reserved. Pestilence takes *mechanics and ideas* only. No code, textures,
models, sounds, names or text are copied.

---

## Part 1: what SRP is, system by system

### 1. Evolution phases (the master clock)
- Per-dimension points. Phases -1 to 10. The Overworld starts at phase -1 with -300 points; the Nether starts at 50 points and the End at 100.
- **Exponential thresholds:**

  | Phase | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
  |---|---|---|---|---|---|---|---|---|---|---|
  | Points | 800 | 1.6k | 5k | 30k | 200k | 5M | 25M | 500M | 1B | 1.8B |
- **How points are gained:**
  - Kills: 1 each. A mob's infection reaching stage 3: 6. Converting a block: 6. Merging: 9. An Adapted that came from Moving Flesh despawning: 100.
  - Passive gain per second, from phase 3: 0.05, rising to 0.55 at phase 10.
  - Sleeping through the night: 10 points at phase 1, 2,500 at phase 5, 18,000 at phase 9. From phase 6 sleep gains are multiplied by 5.
  - Any single action is capped at 10 points (×0.5 on Easy, ×1.5 on Hard).
- **How points are lost:**
  - Killing parasites, with a per-tier penalty:

    | Tier | Assimilated | Feral | Primitive | Pure | Nexus IV | Preeminent | Derived |
    |---|---|---|---|---|---|---|---|
    | Points lost | 1 | 5 | 10 | 1,000 | 20,000 | 30,000 | 45,000 |
  - Mining infested blocks: 2 to 4 each.
  - Lure blocks pause gain for 10 to 1,200 seconds.
  - A Carcass removes 10 points at phase 1, 4,000 at phase 5, 72M at phase 10.
- **Delay:** after each phase-up, no points can be earned for 4,000 to 6,000 seconds, about 1 to 1.7 hours of real time. This stops phases from chaining.
- **Phase-gated world penalties (defaults):**

  | From phase | Penalty |
  |---|---|
  | 1 | Parasites ignore sunlight when spawning |
  | 2 | Infected mobs stop dropping loot |
  | 4 | Rupters stop hiding |
  | 5 | Beckons skip their summon cooldown |
  | 6 | No fishing loot; sleep penalty ×5 |
  | 7 | Infection spawns Feral forms |
  | 8 | Parasites drop no XP |
  | 9 | Healing of non-parasites ×0.5; parasites kill everything; disguised mobs stop hiding |
  | 10 | All non-parasite natural spawns stop; parasite stats +7% |
- **Per-phase ladders:**

  | Phase | 3 | 5 | 6 | 7 | 8 | 9 | 10 |
  |---|---|---|---|---|---|---|---|
  | Reinforcement chance | 4% | 8% | 10% | 14% | 16% | 18% | 20% |
  | Mobs spawning already infected | 0% | 0% | 20% | 40% | 80% | 90% | 100% |
  | Crop growth stunted | 0% | 0% | 10% | 30% | 60% | 100% | 100% |

  The Emerging Infestation Vector cap rises from 2 to 5 across the phases.
- **Spawn tiers:** each phase has a minimum and maximum parasite ID, so phase 7+ stops spawning the low tiers entirely.

### 2. Call of the Hive (COTH): the infection
- A stacking effect (stage 0 to 2) that any living mob can catch, and players too.
- **Chance per hit, by parasite tier:**

  | Hijacked | Assimilated | Feral | Crude | Primitive | Adapted | Pure |
  |---|---|---|---|---|---|---|
  | 5% | 10% | 20% | 40% | 50% | 60% | 80% |
- **Spread:** it spreads by aura to nearby mobs within 3 blocks.
- **Conversion:** an infected victim killed by a parasite converts 30% of the time. Below 30% health, infected mobs drop their disguise.
- **Hiding:** infected mobs look normal until then. Assimilated mobs hide by disguising until phase 9.
- **Protection:** Camouflage items, such as a golden apple, give a chance to resist for a while. The "Repel" effect blocks it completely.
- **Optional:** "The Rot Consumes" (off by default): a player dying at stage 2 infests the ground.

### 3. Tiers of parasite (the family tree)
- **Inborn:** born parasites.
  - Buglin, Rupter (pack harasser; converts directly from phase 4), Mangler (anti-livestock brute).
  - Carriers: light, heavy, flying, colony and worm, which bomb an area with chemicals and spawn more parasites.
  - Gnat and Lice: tiny drillers that hijack hosts.
- **Assimilated:** converted mobs: human, villager, adventurer, cow, pig, sheep, horse, wolf, bear, squid, big spider, enderman and the Ender Dragon.
  - Hide in disguise. 2-hit minimum.
  - Heads detach and walk off to "reunite with any pile of meat".
  - 10 kills makes it Primitive; 60 kills makes it Feral.
- **Assimara:** rare, twisted variants. **Feral:** late versions with regeneration of 3 HP/s.
- **Hijacked:** non-flesh hosts (blaze, iron golem, skeleton). Their iron gear set drops.
- **Crude:** Crux (throws its allies), Heed (five-headed scout that signals), Host/Herd (buried; renders corpses into biomass), Thrall, Dredge, Airscrew, Incomplete Forms.
- **Primitive → Adapted:** 12 lines (Longarms, Manducater, Summoner, Reeker, Yelloweye, Bolster, Arachnida, Devourer, Vermin, Tozoon, Burrower, Viscera).
  - Primitive: 30 kills to become Adapted; 4 HP/s regen; 6-hit minimum.
  - Adapted: steals XP, puts cooldowns on items, contaminates food, adds exhaustion.
- **Pure / Preeminent:** command and elite units: Monarch (commands the swarm), Overseer, Warden (bulwark), Marauder, Grunt, Sentry (acid shots), Vigilante (hunts stragglers), Bogle, Haunter, Wraith, Seizer, Kyphosis, Bombers.
  - Pure: 13-hit minimum, 14 HP/s regen.
  - Preeminent: 18 hits, 20 HP/s regen.
- **Nexus:** the colony's infrastructure, as mobs.
  - **Beckon** I–V: calls reinforcements and infests blocks.
  - **Dispatcher** I–IV: placed from a "Nidus" block once collective kills reach 15, then 40. Founds colonies and nests.
  - **Rooter** I–IV: takes damage for other parasites; Pivot sends it 24% of their damage.
- **Deterrent:** stationary defences. **Ancient:** Dreadnaut and Overlord bosses. **Derived:** Kirin and Draconite, which scramble on-screen text in a radius of 100.

  | Tier | Ancient | Derived |
  |---|---|---|
  | Hit minimum | 5 | 25 |
  | Regen (HP/s) | 30 | 25 |
- **Abominations:** Many Bodies and Giant Head.
- **Scale:** about 120 real mobs, plus heads, projectiles and helper entities, for 144 entity entries.

### 4. Adaptation (damage learning)
- Each tier learns damage *types*: per source, e.g. arrow or one specific mob's attack.

  | Tier | Primitive | Pure | Derived |
  |---|---|---|---|
  | Types learned | 5 | 12 | 30 |
  | Reduction per point | 5% | 12.5% | 20% |
  | Chance to learn per hit | 70% | 95% | 100% |
- **Fire counters it:** while a parasite burns, each attempt to adapt has a chance to fail: 70% for Primitive, 30% for Pure, 10% for Derived.
- **Global adaptation:** colonies share it across the world, with commands to view or reset it, so the hive learns what you use.
- **Damage cap:** a minimum number of hits to kill each tier, from 2 (Assimilated) up to 25 (Derived). **Minimum damage:** parasites always deal at least a floor of damage, from 0.5 up to 14.
- **Fire weakness:** parasites take ×4 fire damage.

### 5. Reinforcement system (Beckons): escalation *inside* a fight
- When a parasite dies, there's a chance (4–20% by phase) to summon a **Beckon** nearby. It grows through stages: I→II in 4–5 min, II→III in 5–6 min, III→IV in 10–20 min. Early phases stunt that growth.
- Beckons summon allies and convert blocks into "infested" blocks, up to hardness 4.5 and only in light levels of 16 or less. Infested Residue blocks can spawn new Beckons (1 in 5,500 random ticks at phase 3, 1 in 150 at phase 10).
- Killing a Beckon on infested ground starts a chain reaction that reverts every connected block. A bell rings when one is summoned or grows.

### 6. Nodes and the parasite biome
- A Beckon IV founds a **Node** that grows over in-game days:
  - The biome "Shrouded" spreads, with dark fog, sickly colours and its own spawn table.
  - Healing is ×0.5 inside the biome.

  | | Node 1 | Node 2 | Node 3 |
  |---|---|---|---|
  | Spread radius (blocks) | 200 | 800 | 4,000 |
  | Effect radius (blocks) | 400 | 1,600 | 8,000 |
  | Days to reach | 8 | +10 | +40 |
  | Crops stopped | 30% | 60% | 100% |
- At most 20 nodes, at least 10,000 blocks apart. The heart block beats audibly.
- **Biome Purifier:** it cleans infestation only if no Beckons are near, and removes the biome only once the node is cleared.

### 7. Colonies, outposts and hives
- Dispatcher IV founds **Colonies**: "industrial" megastructures with cores, outposts at 2,000 blocks, hives and loot containers that hurt you more as they empty.
- **Colony points buff every parasite:** +10% health, armour, damage and kill rate per 20 points; a higher damage cap; ±5% evolution gain or loss per 10 points; better Beckon stages.
- At most 20 colonies, at least 2,000 apart. Dead Blood is cleared with sponges; nest fog with a Fog Nullifier.

### 8. Collective consciousness (Scent): the hive hunts the strong
- An invisible Scent entity spawns on parasite deaths (7%, up to 2 per world, 40+ blocks apart). It observes for 60 s, then turns "tactical" for 300 s.
- It sends waves at mobs that meet 2 of 3 conditions: 20+ health, 4+ damage, armour.
  - Level 0: 1–2 waves of 3–4 Rupters.
  - Level 8: 2–5 waves of 2–5 elite Assimilated.
- Wave distance 7–16 blocks. Lure blocks deploy a Scent at a level set by the phase.

### 9. Dislodgment: the hive retaliates
- 26 hidden "codes". Each lasts 40–60 s, costs the parasites 100–200+ points, and has a cooldown of about 240 s.
- **Triggers:** right-clicking a block (1%), picking up XP or items (3%), healing (0.1%), using an item (1%), closing a GUI (0.1%). Parasite deaths, Nexus deaths (5–10%), purifiers (10%) and breaking a node or colony core (100%) also trigger. Player-action triggers need 4+ infected mobs within 5 blocks.
- **Codes:**
  - Infection behaves differently: stages are ignored, or new tiers spawn.
  - Deaths summon reinforcements, raise a raid, heal nearby parasites or damage players.
  - Item durability drains; health or food drains.
  - Parasites shrug off potion effects, or gain stats.
  - A free step towards the next phase.
  - Growling and footstep noises.
  - Shields cost food.
  - Loot and XP are cancelled.
  - Kill counts rise.
  - Dying burns.
  - Colonies have no limit; Nexus growth speeds up.
- Messages are **blank by default**, so it all happens silently. The only way to read it is a Relay tower scan.

### 10. Generations (time maturity)
- Generations 0–5 by time in the dimension: 25k, 45k, 72k, 72k and 72k ticks, ×1.5 slower if "out of phase".
- Each generation toggles abilities: special moves, sprinting, seeing through walls, adaptation, damage cap, minimum damage, leaping in water, searching for blocks, placing residue, orbs, healing from poison or from kills, attack speed. It also sets the stat bonus of infected spawns, 20% at generation 0.

### 11. Ubiquitous Development (cross-dimension)
- Levels 1–4 need more infected dimensions (1–2) and more points. They unlock dislodgment and merging at 1; the hive mind, Scent and spawning outside vectors at 2; nests and common variants at 3; colonies, nodes and hives at 4.
- Half the time, spawns use a separate "ubiquitous" mob list instead.

### 12. Emerging Infestation Vectors (EIV): spawn geography
- Most parasites spawn *only* inside active Vectors.
- **Creation:** every day there's a 1-in-3 chance of one if none exist, otherwise 1 in 10. They appear 1,000–10,000 blocks from a player, at least 10,000 apart, 2–5 depending on phase. Parasite kills can also create one (5%).
- **Growth:** each starts at radius 200 and 350 health. Radius grows ×1.35 a day, health +30% a day, and both get bonuses per phase. Vector health generates points every day.
- Infection adds health, parasite deaths remove it, and kills add it. At 4,500 health it applies a "Spotted" effect.

### 13. Merging
- Infected mobs melt into **Moving Flesh**, which fuses into Primitives at 50% health. Pestilence already has this as Coalescence.

### 14. Status effects (37 potions)
- **Fear:** fall damage and in-air damage ×1.5 per amplifier; optional chances to fail item, block or inventory use.
- **Bleeding:** 6% of max health per tick, capped at 100.
- **Corrosion:** 3 armour durability per tick while durability is above 10%.
- **Viral:** +50% damage per amplifier, and spreads.
- **Rage:** +10% damage and speed.
- **Needler:** stacks; at amplifier 7 the victim explodes for 40% of max health.
- **Link:** passes adaptation on at death.
- **Parate:** a parasite absorbs 50% of its victim's attributes when it kills.
- **Pivot:** redirects damage to Rooters.
- **Others:** Muscle Out (damage reduction), Camouflage, Heightened Senses, Prey, Spotted, Overheating, Contagion, Vomit, Debar, Jugg, Immalleable/Antimall (strips adaptation) and Distorted Enlightenment (marked by the Draconite).
- **Hit side effects:** extra exhaustion (0.5–8), food in your inventory contaminated (10–50%, up to 12 items), XP stolen by orbs (180–340), and cooldowns put on your items (5–30 s).

### 15. Player tools and counterplay
- **Fire:** ×4 damage, breaks adaptation, burns remains. **Quench:** an anti-parasite paste of magma cream and blaze powder. **Greek Fire.**
- **Living weapons and armour:** scythe, axe, sword, cleaver, maul, lance and bow, at 17–21 damage.
  - Weapons evolve into **Sentient** at 34–42 damage after 50,000 damage dealt.
  - Armour evolves into Sentient after 90,000 damage absorbed.
- **Other gear:**
  - Hijacked iron set: full set gives bleed immunity; the boots save you from a critical fall; ×5.5 fire weakness.
  - Mobility armour, and Venkrol boots (resist the vortex pull).
  - Thornshade Decanter: reflects melee damage.
- **Lures:** 10 strengths, crafted from organs of each tier. They pause evolution gain for a time and draw a Scent. **Carcass:** a big point loss.
- **Relay tower:** a multiblock with a terminal and scan modules.
  - Counts each tier in the dimension; maps the vectors; prints phase and generation reports; decodes active dislodgment codes.
  - Evolution and Level Clocks unlock the bestiary's progress pages.
- **Navigation:** the Node Lamp shows a comparator signal and the distance to Dispatchers within 250 blocks. Colony and Node compasses.
- **Cleaning up:** Biome Purifier, Fog Nullifier (3 uses), sponges for Dead Blood.
- **Admin:** wands for evolve, devolve, assimilate and variant (creative).
- **Escape on death:** a death-screen option to respawn 200–300 blocks away.
- **Bestiary / Compendium:** entries, tiers seen, stats, phase and development pages, a celestial tab.

### 16. Sky and atmosphere
- Celestial events: planets, comets, "Arrow" (parasites drop shrimp), "Twenty-seven" (parasites spawn enraged), Dark Days (WIP).
- Star-world shaders, a cold fog shader, a breathing shader, phase music, a heartbeat in the biome, tornado "Venkrol" vortices, meteors (Hive Satellites, off by default).

---

## Part 2: Pestilence vs SRP

| SRP system | Pestilence today | Gap |
|---|---|---|
| Evolution phases (-1 to 10, exponential, passive gain, sleep penalty, 1-hour delay after each rise) | Phases 0–8 plus secret 9, daily growth, falls back with cures, burning and bosses; halt and presets | No passive per-second gain; no floor on time spent in a phase; few **phase-gated world penalties** |
| Infection (COTH) spreads mob to mob by hit and aura; converts on kill; spawns already infected late | Diseases on players, villagers and animals; animals die and rise from phase 2; the Rot converts from phase 7 | Afflicted bites don't infect other mobs; no rising share of mobs **spawning sick**; no aura spread among mobs |
| 12 lines × Primitive/Adapted, plus Pure/Preeminent elites (Monarch, Warden, Sentry…) | 9 Heralds, 7 vermin, 4 Form lines × 3 tiers, Afflicted animals and villagers | No **command or support elites** (a buffer, a damage-soaker, a ranged sentry, a straggler hunter); nothing in **water**; little in the air |
| Adaptation per damage source, shared world-wide through colonies | Hardening: 4 kinds, 12% per stack, up to 5, per mob, stripped by fire | No **world memory** of how you fight |
| Hit minimums and regeneration (Primitive 6 hits / 4 HP/s … Pure 13 / 14 HP/s) | None | Elites can be burst down; no regeneration pressure |
| Reinforcements: a Beckon from a death, growing in **minutes** | Forms call help from a nest; nests grow over **days** | **No escalation inside a fight** |
| Nodes: biome grows over days to 4,000 blocks; healing ×0.5; crops stopped | The Blight: gentle, capped, heals itself | The Blight never becomes a **region-scale threat** |
| Colonies buff every parasite; hives, outposts | Lazaretto; plague villages convert on discovery | Fallen villages don't **grow or project power** |
| Scent waves hunt strong targets | None | No **hunts** aimed at the player |
| Dislodgment: silent retaliation curses | None | Retaliation for hurting the plague |
| Generations: abilities unlock with time | None | No **behaviour maturity** over play time |
| Ubiquitous Development across dimensions | Overworld-centric | Other S202 dimensions are untouched |
| Vectors: spawn zones that grow on the map | Nests seeded near players | No **visible outbreak zones** to read, avoid or assault |
| Hit effects: Corrosion, Bleeding, Needler, food contamination, exhaustion, XP and item drain | Miasma, Dread, Delirium, Stench, Rotting (designed never lethal) | No **attrition on gear and supplies** |
| Relay intel, Lures, Carcass, Living→Sentient gear | Monocle, Physician's Kit, halt, pyres, Cleaver levels from deeds | No **in-world intel station**; no **item that buys time**; no armour that grows |

**Size check:**
- **Mobs:** SRP has about 120 real mobs and Pestilence about 45–50, so roughly 40%. Glenn's target was 60–80%.
- **Systems:** Pestilence covers about 8 of SRP's 16, several of them only in a lighter form.

**Why SRP feels more dangerous**, in order of impact:
1. Fights **escalate within minutes**, through Beckons and Scent waves.
2. Its mobs are **durable**: hit minimums, regeneration and adaptation.
3. The infection **spreads through the whole mob population**.
4. It **takes the world away from you**: no fishing, no loot, dying crops, halved healing, no animals.
5. It **hides things**: disguises and silent curses. This is the part S202 should not copy.

---

## Part 3: proposed changes (for Glenn to pick; nothing is built yet)

S202 rules stay: hard but fair, low RNG, every threat telegraphed, first-person friendly, no body horror (the 2026-10-10 Forms rule: rats, rags, soot, fog and mould). Every item gets a config toggle and follows the Vanilla+/Standard/Grim presets.

### Tier A: makes it dangerous (core of "more like SRP")
1. **The Death-Knell (Beckon):**
   - **What it does:** an Afflicted or Herald death has a chance (4% at phase 3, rising to 20% at phase 8) to raise a *Knell*: a ragged bell-post. It tolls and grows I→IV over about 4/5/10/20 minutes. Each stage calls more vermin and Afflicted and blights the ground around it.
   - **Counterplay:** destroying it reverts the blight it spread. Fire hits it ×2.
   - **Readability:** loud bell toll, visible post, stage shown by size.
2. **Contagion among mobs (COTH):**
   - **Spread:** Afflicted bites infect any flesh mob, at 10% to 60% by tier. A sick mob killed by an Afflicted rises 30% of the time.
   - **Sick spawns:** from phase 6, natural spawns can arrive sick: 20% at phase 6, 50% at phase 7, 80% at phase 8.
   - **Readability:** sick mobs cough, show flies, and stagger.
3. **World-denial ladder:** each step is announced by the phase bell and listed in the book.

   | From phase | Penalty |
   |---|---|
   | 5 | Fishing brings up rot |
   | 6 | Crops stunted 10/30/60% at phases 6/7/8 |
   | 7 | Sick mobs drop no loot |
   | 8 | Healing −25% outside cleansed ground; animals stop spawning near nests |
4. **Elite durability:**
   - **Regeneration:** Greater and Pestilent Forms and bosses regenerate 1–4 HP/s. It stops while they burn or stand in smoke.
   - **Hit floor:** Pestilent Forms and bosses need at least 6 hits to kill, so one-shot builds can't skip them.
5. **Minimum time per phase:** about 45 minutes of real time after each rise before the next can come, plus a small passive point gain from phase 3. This keeps pressure on even when you don't fight, and removes sudden double jumps.

### Tier B: makes it smart
6. **The plague learns (global adaptation):** the world remembers which kind of damage players use most. New Forms and Heralds spawn with Hardening already stacked against it. The memory fades over a few days, and the Monocle shows it. Counter: switch weapons, or use fire.
7. **Hunts (Scent):** killing many Afflicted builds a visible *Marked* status. At its threshold a **Hunt** comes at dusk: crows circle and a bell sounds, then 2–5 waves converge on you, scaled by phase.
8. **Omens (Dislodgment made readable):**
   - **Trigger:** when you hurt the plague badly (a nest destroyed, a Form or boss killed), it may answer with an Omen. It lasts 60 s and comes with a bell, a message and a HUD timer.
   - **Possible Omens:** "The dead walk faster", "Food sours", "Blades dull", "Wounds fester" (no regeneration), "The Knell answers".
   - **Never** silent, and never triggered by opening your inventory.
9. **Maturity (Generations):** five maturity steps by play time, separate from phases. Each is announced and unlocks a behaviour: running, breaking doors, climbing, leaping, smelling you through walls within 12 blocks, then regeneration.

### Tier C: makes it a place
10. **Plague Zones (Vectors + Nodes):**
    - **Growth:** every stage III+ nest projects a zone that grows each day, from a 48-block radius up to 192 by default.
    - **Inside the zone:** Afflicted spawns concentrate there; miasma fog and the healing penalty apply at its core.
    - **Readability:** zone edges are visible as haze and particles.
    - **Counterplay:** clear the nest and the zone shrinks.
11. **Fallen villages grow (Colonies):** a fallen village builds up points over time. It buffs Afflicted near it (+5% health and damage per step), sends small raids to villages close by, and spreads plague crosses. Saving or cleansing it removes all of that.
12. **Other dimensions (Ubiquitous Development, scaled down):** a Nether or modded-dimension version of the plague, unlocked once the Overworld reaches phase 6. Possibly later.

### Tier D: gear, intel and counters
13. **Watch-house (Relay):**
    - **Structure:** a buildable bell-tower multiblock with a ledger.
    - **Reports:** nest count by stage, zone map, phase and maturity report, the current Omen, and which damage kind the plague has learned.
14. **Votive Offering (Lure):** crafted from Form and Herald drops and placed on a shrine, it pauses point gain for some minutes. Better offerings pause longer, and the cost rises with phase. **Burning a Pestilent Form's remains** on a pyre gives a big point loss (the Carcass).
15. **Attrition on hit:**
    - **Corrosion:** Mouldhusk and Blackened hits wear armour durability.
    - **Tainted food:** Afflicted hits spoil 1–3 food items into Tainted food.
    - **Exhaustion:** Herald hits add extra exhaustion.
    - None of these kill, and none blind you.
16. **Consecrated armour:** a set that levels from damage absorbed, the way the Cleaver levels from deeds. SRP's Living→Sentient is the model.

### Tier E: roster toward 60–80% of SRP
17. **New mobs** (all within the no-body-horror rule):
    - **Water:** a Drowned Afflicted, a bloated carp, a swamp leech swarm.
    - **Air:** a Carrion Kite that drops miasma.
    - **Elites:**
      - **Plague Herald Captain:** buffs and commands nearby Afflicted (Monarch).
      - **Penitent:** soaks damage for nearby allies (Rooter).
      - **Rat-catcher Sentry:** throws poison flasks (Sentry).
      - **Straggler hunter:** picks off isolated players and pets (Vigilante).
    - **More Afflicted hosts:** fox, llama, goat, camel, illagers.
    - **Optional exception to the flesh-only rule:** Hijacked-style corroded iron golems.

### Not taken from SRP
- **Body horror:** Walking Heads, Abominations, flesh blocks.
- **Hidden threats:** disguised infected mobs and silent dislodgment break readability.
- **Text scrambling:** GUI distortion goes against readability and first-person play.
- **Death and respawn items:** Escape-on-death, and the Bough item.
- **Extreme numbers:** 25-hit minimums, points into the billions.
- **Global spawn stop:** ending all vanilla spawns world-wide at phase 10.
- **Sky events:** SRP's own celestial events. S202 already runs Enhanced Celestials, so it would be better to hook EC's blood moon to boost the plague for the night.
