<p align="center"><img src="docs/media/banner.png" alt="Elemental Codex: a story-driven RPG modpack" width="100%"></p>

<p align="center">
<b>Minecraft 1.21.1</b> · <b>NeoForge 21.1.268</b> · Version 2.0.0 · 581 quests · 34 chapters and a shop · 434 kinds of creature to hunt
</p>

<p align="center"><a href="download/ElementalCodex-2.0.0.mrpack"><b>⬇ Download the .mrpack</b></a> · <a href="#install">Install</a> · <a href="MODS.md">Mod list</a> · <a href="CHANGELOG.md">Changelog</a></p>

## The story

You are a hedge-smith with a blank journal. The day you bind it, words appear on the first page in a neat blue hand.
The hand signs itself **W.** It is kind, clever and always right. It tells you where to go, praises you, and asks for one thing:
four elemental Emperors have gone feral. Calm them, and bring their cores home.

In the margins, somebody else keeps scratching warnings in rust-coloured ink.

## A quest line with a direction

No "kill everything in any order". The main path is 91 quests that open one after another, and many of them pay out
ingredients you will need for the next step. Everything else is optional and unlocks as the story moves.

| Act | Element | You face |
|---|---|---|
| Prologue: The Blank Page | ink | your first roof, your first gate guardian |
| I: Roots | 🌿 nature | the hollow forest |
| II: Ash | 🔥 fire | a caldera and a basalt stair |
| Interlude: The Kept Sky | — | an office above the clouds |
| III: Tide | 🌊 water | a trench under a storm |
| IV: The Silence Below | — | something built under the deepslate |
| V: Void | 🔮 void | broken islands around an empty throne |
| VI and Epilogue | ? | play it |
| VII: The Starlit Road | — | a sky with no sun in it |
| VIII: Outbreak | — | what grew under the village |

**Hunting Grounds** (side boards): The Smith's Bench, The Wild Hunt, Lords of the Night, The Sealed Halls, Embers,
The Otherside, The Outer Dark. **Side work:** a Bounty Board, a Create Workshop, 14 bounty boards with 294 contracts, and
**The Ink Market**: quests pay Ink Sigils, which buy 68 goods and three loot bags.

## The quest book

Every chapter is a painted page with its own colours, fonts and boss portraits.

| | |
|---|---|
| ![Act I](docs/media/screens/map-roots.jpg) | ![Act II](docs/media/screens/map-ash.jpg) |
| ![Act IV](docs/media/screens/map-silence.jpg) | ![Act VIII](docs/media/screens/map-outbreak.jpg) |
| ![Act V](docs/media/screens/map-void.jpg) | ![Act VI](docs/media/screens/map-forgotten.jpg) |
| ![Lords of the Night](docs/media/screens/map-night.jpg) | ![The Ink Market](docs/media/screens/map-market.jpg) |

Each quest page shows the target as a 3D model, then **where** to find it, **how** to do it and what to **mind**.

| | | |
|---|---|---|
| ![Boss quest](docs/media/screens/quest-boss.jpg) | ![Guide text](docs/media/screens/quest-guide.jpg) | ![Structure quest](docs/media/screens/quest-place.jpg) |

## New in 2.0.0

- **Two new acts:** The Starlit Road (Eternal Starlight) and Outbreak (Macabre), and a longer Kept Sky interlude.
- **14 new bounty boards**, 294 contracts.
- **The Ink Market** and three loot bags, paid with Ink Sigils from quests.
- **Rewards rewritten** around what each quest is about.
- **Fewer freezes while exploring**, thanks to this pack's Stall Guard mod, Lithium and C2ME.
- Ice and Fire is gone. **Start a new world.**

Full list in the [changelog](CHANGELOG.md).

## The world

Bosses from Cataclysm, Mowzie's Mobs, Valoria, Born in Chaos, Legendary Monsters, Goety and more; the dimensions of Eternal Starlight and Macabre;
denser structure generation tuned with Structurify; Create and its add-ons for the workshop. Screenshots use Complementary shaders.

| | |
|---|---|
| ![Ignis at a village](docs/media/screens/world-ignis.jpg) | ![Acropolis interior](docs/media/screens/world-acropolis.jpg) |

<sub>Boss shots are staged with summoned, motionless mobs.</sub>

## Install

Use a launcher that imports `.mrpack` files, such as [Prism Launcher](https://prismlauncher.org/) or the [Modrinth App](https://modrinth.com/app).

1. Download [`ElementalCodex-2.0.0.mrpack`](download/ElementalCodex-2.0.0.mrpack) and import it as a new instance.
2. Add the **20 files that are not on Modrinth**, listed at the top of [MODS.md](MODS.md). FTB Quests, Library and Teams are required.
3. Give the game **6 to 8 GB of RAM** on a 16 GB PC. More than that leaves Windows too little and causes stutter.
4. Create a **new world** and open the quest book from the inventory button.

**Playing together over LAN:** this pack turns the Minecraft account check **off** for worlds you open to LAN (also through e4mc).
Anyone who can reach your world can join under any name, so share the address only with people you trust.
To turn the check back on, delete `mods/zzz_raka_lan_offline.jar`. Dedicated servers are not affected.

Shaders are optional and off by default. Turn them on in *Video Settings → Shader Packs* if your PC has room for them.

## What is in this repository

| Path | Contents |
|---|---|
| `download/` | the `.mrpack`: download links for Modrinth files, plus configs, quests, datapacks and this pack's own small mods |
| `source/` | Java source of the quest book UI mod (3D boss portraits, chapter themes, quest window layout), Stall Guard, LAN Offline Mode and the soul elytra fix |
| `tools/` | scripts that build the pack file and the key art |
| `docs/` | the project web page and images |

## Credits and notice

Mods, resource packs and shaders belong to their authors and are **not re-hosted here**; see [MODS.md](MODS.md).
Creature models shown in artwork and screenshots come from those mods.

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
