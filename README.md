<p align="center"><img src="docs/media/banner.png" alt="Elemental Codex: a story-driven RPG modpack" width="100%"></p>

<p align="center">
<b>Minecraft 1.21.1</b> · <b>NeoForge 21.1.268</b> · 250 quests · 18 chapters · 139 bosses and monsters drawn as 3D models in the quest book
</p>

<p align="center"><a href="download/ElementalCodex-1.1.0.mrpack"><b>⬇ Download the .mrpack</b></a> · <a href="#install">Install</a> · <a href="MODS.md">Mod list</a></p>

## The story

You are a hedge-smith with a blank journal. The day you bind it, words appear on the first page in a neat blue hand.
The hand signs itself **W.** It is kind, clever and always right. It tells you where to go, praises you, and asks for one thing:
four elemental Emperors have gone feral. Calm them, and bring their cores home.

In the margins, somebody else keeps scratching warnings in rust-coloured ink.

## A quest line with a direction

No "kill everything in any order". The main path is 56 quests that open one after another, and many of them pay out
ingredients you will need for the next step. Everything else is optional and unlocks as the story moves.

| Act | Element | You face |
|---|---|---|
| Prologue: The Blank Page | ink | your first roof, your first gate guardian |
| I: Roots | 🌿 nature | the hollow forest |
| II: Ash | 🔥 fire | a caldera and a basalt stair |
| III: Tide | 🌊 water | a trench under a storm |
| IV: The Silence Below | — | something built under the deepslate |
| V: Void | 🔮 void | broken islands around an empty throne |
| VI and Epilogue | ? | play it |

**Hunting Grounds** (side boards): The Smith's Bench, The Wild Hunt, Lords of the Night, The Sealed Halls, Embers,
The Kept Sky, The Otherside, The Outer Dark. **Side work:** a Bounty Board and a Create Workshop.

## The quest book

Every chapter is a painted page with its own colours, fonts and boss portraits.

| | |
|---|---|
| ![Act I](docs/media/screens/map-roots.jpg) | ![Act II](docs/media/screens/map-ash.jpg) |
| ![Act III](docs/media/screens/map-tide.jpg) | ![Act IV](docs/media/screens/map-silence.jpg) |
| ![Act V](docs/media/screens/map-void.jpg) | ![Act VI](docs/media/screens/map-forgotten.jpg) |
| ![Lords of the Night](docs/media/screens/map-night.jpg) | ![The Wild Hunt](docs/media/screens/map-wildhunt.jpg) |

Each quest page shows the target as a 3D model, then **where** to find it, **how** to do it and what to **mind**.

| | | |
|---|---|---|
| ![Boss quest](docs/media/screens/quest-boss.jpg) | ![Guide text](docs/media/screens/quest-guide.jpg) | ![Structure quest](docs/media/screens/quest-place.jpg) |

## New in 1.1.0

A fixes and optimisation update.

- **Much faster world loading.** Removed Advanced Loot Info, which spent about 2½ minutes on every world load on the test PC. JEI still lists loot through Just Enough Resources.
- **Readable quest pages.** Titles and text now sit inside the painted frame.
- **New place miniatures** on the quest pages that did not have one yet.
- **Soul elytra boost works** from the elytra slot again (it failed with an error on every press).
- **The Warden's Marks.** A passive skill tree (press **K**). Gate bosses give Path points, Emperor cores open Marks, and resets are free.
- Added Alex's Delight, Apotheosis: Create, e4mc and more Whimscape resource packs.

## The world

Bosses from Cataclysm, Ice and Fire, Mowzie's Mobs, Valoria, Born in Chaos, Legendary Monsters, Goety and more;
denser structure generation tuned with Structurify; Create and its add-ons for the workshop. Screenshots use Complementary shaders.

| | |
|---|---|
| ![Dragon over a pyramid](docs/media/screens/world-dragon.jpg) | ![Ignis at a village](docs/media/screens/world-ignis.jpg) |
| ![Dragon over cherry hills](docs/media/screens/world-cherry.jpg) | ![Acropolis interior](docs/media/screens/world-acropolis.jpg) |

<sub>Boss shots are staged with summoned, motionless mobs.</sub>

## Install

Use a launcher that imports `.mrpack` files, such as [Prism Launcher](https://prismlauncher.org/) or the [Modrinth App](https://modrinth.com/app).

1. Download [`ElementalCodex-1.1.0.mrpack`](download/ElementalCodex-1.1.0.mrpack) and import it as a new instance.
2. Add the **22 files that are not on Modrinth**, listed at the top of [MODS.md](MODS.md). FTB Quests, Library and Teams are required.
3. Give the game **6 to 8 GB of RAM** on a 16 GB PC. More than that leaves Windows too little and causes stutter.
4. Create a **new world** and open the quest book from the inventory button.

Shaders are optional. Turn them off in *Video Settings → Shader Packs* if the game runs slowly.

## What is in this repository

| Path | Contents |
|---|---|
| `download/` | the `.mrpack`: download links for Modrinth files, plus configs, quests, datapacks and this pack's own small mods |
| `source/` | Java source of the quest book UI mod (3D boss portraits, chapter themes, quest window layout) and of the soul elytra fix |
| `tools/` | scripts that build the pack file and the key art |
| `docs/` | the project web page and images |

## Credits and notice

Mods, resource packs and shaders belong to their authors and are **not re-hosted here**; see [MODS.md](MODS.md).
Creature models shown in artwork and screenshots come from those mods.

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
