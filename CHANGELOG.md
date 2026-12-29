# Changelog

## 2.0.0

The big update: two new acts, a shop, rewritten rewards and a round of performance work.

**Start a new world.** Ice and Fire was removed, so its blocks, items and creatures disappear from a 1.x world.

### Story and quests

- **Act VII: The Starlit Road** (19 quests), set in Eternal Starlight.
- **Act VIII: Outbreak** (23 quests), set in the world of Macabre.
- **The Kept Sky** interlude grew from 4 to 11 quests.
- **14 new bounty boards** with 294 contracts, each target drawn in the book.
- **The Workshop** gained 2 quests.
- The quest book went from 250 quests in 18 chapters to 581 quests in 34 chapters, plus the Ink Market.
- Removed the 14 quests that needed Ice and Fire. Other quests keep their ids.

### Rewards and The Ink Market

- **Ink Sigils**, a currency paid by quests. They do not drop from mobs.
- **The Ink Market:** 68 goods (Apotheosis materials, sigils and tomes, supplies, combat gear), all on sale from the first day.
- **Three loot bags** (10, 45 and 260 sigils), two draws each.
- **Rewards rewritten** around what each quest is about: things every player can use, with materials from the quest's own mod alongside; gate bosses still offer a choice of gear.
- Bottle o' Enchanting is no longer a reward, shop item or bag content.

### Mods

- Added: Eternal Starlight, Macabre: Call of False Prophets, Create: Ender Link, Lithium, C2ME.
- Added: **Stall Guard**, this pack's own mod (see below).
- Added: **LAN Offline Mode**, this pack's own mod. Worlds opened to LAN no longer check Minecraft accounts, so anyone who can reach the world can join under any name. Delete `zzz_raka_lan_offline.jar` to turn the check back on.
- Removed: Ice and Fire Community Edition, Uranus, Jupiter, Loot Integrations: Ice and Fire.

### Performance

- **Stall Guard** stops the server from waiting on terrain that is not generated yet, which could freeze the game while flying or driving into new land.
- It also caps a height cache in Structurify that filled the memory during long exploration ([Structurify #98](https://github.com/Faboslav/structurify/issues/98)). It logs one line of health numbers per minute to `logs/raka_health.csv`, on your own PC only.
- C2ME runs its worker threads below normal priority and limits concurrent chunk loads to 64. Sodium uses 4 chunk builder threads.
- Default render distance is 12 (was 16), and shaders are off by default.

This does not make chunk generation faster than your CPU allows: very fast flight can still outrun the terrain.

## 1.1.0

- Much faster world loading (Advanced Loot Info removed).
- Readable quest pages and new place miniatures.
- Soul elytra boost works from the elytra slot.
- The Warden's Marks passive skill tree.
- Added Alex's Delight, Apotheosis: Create, e4mc and more Whimscape resource packs.

## 1.0.0

First release.
