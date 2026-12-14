# Roots & Remedies v0.9.1 release checklist

This file is development-only. It is the publication gate for Roots & Remedies and must not be interpreted as permission to upload or publish the mod.

## Status legend

- **PASSED** — directly verified by an automated test, build inspection, startup run, or recorded hands-on observation.
- **FAILED** — verified defect; publication is blocked until corrected and retested.
- **UNTESTED** — required hands-on work has not been performed; treat release-blocking items as blockers.
- **DEFERRED** — intentionally postponed with the limitation recorded and accepted before release.

## Current release assessment

- **PASSED:** Java 21 compilation, 15 required NeoForge GameTests, resource parsing, production packaging audit, JEI-enabled startup, no-JEI startup, and dedicated-server startup.
- **PASSED:** All finalized owner artwork remains byte-for-byte unchanged from the v0.4.0 checkpoint.
- **FAILED:** None currently known.
- **UNTESTED — RELEASE BLOCKING:** Complete single-player Survival matrix, actual vanilla recipe-book crafting matrix, two-real-player dedicated-server matrix, clean end-user installation of the production JAR, and representative modpack compatibility.
- **NON-BLOCKING LIMITATION:** JEI does not enumerate enhanced component states as separate ingredient-list entries without a JEI-specific subtype plugin. Recipe outputs display correctly and JEI remains optional.
- **v0.9.1 FIX VERIFIED:** Actual server crafting-menu tests confirm Cure-all returns one bucket and no glass while crafting, then one glass bottle after its final dose.
- **AUDITED CANDIDATE:** `rootsandremedies-0.9.1.jar`, 207,514 bytes, SHA-256 `0DED73FB9B329DF0A0EE26B51A563C27E7243F632A0FB49C147BB956DB217402`.

## 1. Clean installation and packaging

- [x] **PASSED:** Build with Java 21 and NeoForge 21.1.267.
- [x] **PASSED:** Production JAR excludes GameTests, JEI classes, artwork-generation files, debug utilities, credentials, absolute local paths, and bundled dependency JARs.
- [x] **PASSED:** Metadata declares Minecraft 1.21.1, required NeoForge, side `BOTH`, JavaFML, version 0.9.1, and `All Rights Reserved`.
- [ ] **UNTESTED — RELEASE BLOCKING:** Install only NeoForge and the production JAR into a fresh Minecraft instance; reach the title screen, create a world, join it, exit, and reopen it.
- [ ] **UNTESTED:** Repeat the clean installation with JEI 19.69.0.456 present.
- [ ] **OWNER DECISION:** Supply author name, homepage, source/issue links, and logo metadata if desired. Do not invent these values.

## 2. Single-player preparation regression

Perform each test with the base and enhanced variant where applicable. Repeat main-hand and offhand use, interrupted use, invalid use, Creative use, death/respawn, milk removal, Cure-all removal, save/reload, and dimension travel.

- [ ] **UNTESTED — RELEASE BLOCKING:** Cure-all: cleansing, 2/3 HP healing, 3→2→1→bottle, dose model/tooltip, full-health cleansing-only use.
- [ ] **UNTESTED — RELEASE BLOCKING:** Medicinal Wrap: base/enhanced application time, 6 HP schedule, exact 3/2 reserve cost, insufficient-reserve rejection, no stacking treatment.
- [ ] **UNTESTED — RELEASE BLOCKING:** Wound Dressing: base/enhanced 4/6 HP over ten seconds and treatment exclusion.
- [ ] **UNTESTED — RELEASE BLOCKING:** Herbal Antidote: bee and cave-spider Poison prevention, existing Poison preservation, unrelated Poison acceptance, direct damage, feedback.
- [ ] **UNTESTED — RELEASE BLOCKING:** Movement Salve: cobweb, berry, honey, and slime reduction; excluded movement systems; bounce, damage, and sliding preservation.
- [ ] **UNTESTED — RELEASE BLOCKING:** Ember Salve: residual-burning reduction across fire, lava, magma, fire attacks, repeated ignition, continuous exposure, expiry, and direct damage.
- [ ] **UNTESTED — RELEASE BLOCKING:** Frost Salve: clear/suppress freezing, powder-snow sinking, leather boots, expiry, and unrelated damage.
- [ ] **UNTESTED — RELEASE BLOCKING:** Carrion Balm: detection boundary, existing targets, retaliation, line of sight, invisibility, terrain, and tagged/excluded undead.
- [ ] **UNTESTED — RELEASE BLOCKING:** Creeper Musk: ordinary/protected/manual/charged/cancelled fuses, target changes, expiry, swelling synchronization, damage/radius/block destruction.
- [ ] **UNTESTED — RELEASE BLOCKING:** Feline Musk: ordinary/charged creeper avoidance, cat/ocelot competition, direct/projectile retaliation and 15-second recovery.
- [ ] **UNTESTED — RELEASE BLOCKING:** Wolf Musk: all four tagged skeleton variants, native wolf competition, ranged/melee behavior, direct/projectile retaliation.
- [ ] **UNTESTED — RELEASE BLOCKING:** Hoglin Repellent: adult/baby avoidance, warped fungus, groups, combat, breeding, zombification, projectiles, and retaliation recovery.
- [ ] **UNTESTED — RELEASE BLOCKING:** Silverfish Repellent: natural acquisition, existing combat, retaliation, ally alert, infested blocks, spawners, merging, and endermite exclusion.
- [ ] **UNTESTED — RELEASE BLOCKING:** Shepherd's Salve: every tagged adult/baby animal, exact 50%/75% healing, ownership, sit/mount/tame/breed/grow behavior, bowl return.
- [ ] **UNTESTED — RELEASE BLOCKING:** Recovery Feed: multiple harmful effects, protected removals, beneficial/neutral effects, enhanced healing, ownership and ordinary interaction behavior.
- [ ] **UNTESTED — RELEASE BLOCKING:** Diver's Tonic: natural dive timing, Respiration I–III, Water Breathing, Conduit Power, turtle shell, bubble columns, depleted air, drowning, recovery, expiry.
- [ ] **UNTESTED — RELEASE BLOCKING:** Angler's Bait: repeated natural cycles with Lure I–III, rain/sky conditions, open water, approach/bite/reel timing, durability, loot, expiry.
- [ ] **UNTESTED:** Confirm all twelve persistent remedies remain mutually exclusive, refresh themselves, preserve vanilla effects, and never change approved potency.

## 3. Crafting and exploit matrix

- [x] **PASSED — OWNER MANUAL TEST:** The project owner crafted the other sixteen base preparations in Survival during v0.9.0 validation and reported that all passed.
- [ ] **UNTESTED — RELEASE BLOCKING:** Manually revalidate Cure-all in v0.9.1 through a real client crafting table: ordinary pickup, shift-click, repeated refill, full inventory, recipe discovery, one bucket during crafting, no crafting glass, and one glass after dose three.
- [ ] **UNTESTED — RELEASE BLOCKING:** Craft all 17 enhancement recipes with the matching manuscript and all 17 with the Herbalist's Guide.
- [ ] **UNTESTED:** Repeat enhancement crafting with stacked manuscripts, the Guide, shift-click, a full inventory, and multiplayer latency.
- [ ] **UNTESTED:** Confirm exactly one reusable knowledge item returns per craft with no duplication or loss.
- [ ] **UNTESTED:** Confirm partial multi-dose, already enhanced, wrong manuscript, and extra-ingredient inputs never match.
- [ ] **UNTESTED:** Confirm base/enhanced stacks remain separate and enhancement never restores spent doses.
- [ ] **UNTESTED:** Craft the Herbalist's Guide via its exact shaped arrangement; verify all nine ingredients are consumed and no remainder appears.
- [ ] **UNTESTED:** Exercise last-item, larger-stack, and full-inventory bowl/bottle returns for every applicable preparation.

## 4. Loot, archaeology, and merchants

- [x] **PASSED:** 100,000 deterministic loaded-table rolls per configured loot source match approved manuscript and conditional preparation distributions within statistical tolerance.
- [x] **PASSED:** Automated rolls preserve ordinary loot, never produce more than one Roots & Remedies reward, generate full ordinary preparations, and never generate enhanced preparations.
- [ ] **UNTESTED — RELEASE BLOCKING:** Open naturally generated examples of all approved chests and brush rare trail-ruins suspicious gravel across save/reload.
- [ ] **UNTESTED:** Confirm datapack overrides can change loot rules without code changes and that other additive loot modifiers remain present.
- [ ] **UNTESTED — RELEASE BLOCKING:** Level a representative librarian sample to Expert; verify fixed manuscript, 5–8 emerald payout, four-use exhaustion, restocking, and reload persistence.
- [ ] **UNTESTED — RELEASE BLOCKING:** Sample natural wandering traders; verify the one-time 10% roll, 24-emerald price, one use, no restock, and persistence.

## 5. Advancements and presentation

- [x] **PASSED:** Thirteen gameplay advancements and all recipe-discovery advancements load with localized titles/descriptions.
- [x] **PASSED:** Server-player execution tests grant Field Medic, Man's Best Friend, Against the Elements, Below the Surface, Gone Fishing, and Natural Defenses; cumulative salve criteria persist during the test.
- [ ] **UNTESTED — RELEASE BLOCKING:** Earn all thirteen naturally in Survival and confirm parent layout, toast, chat announcement, one-time behavior, and cumulative persistence.
- [ ] **UNTESTED:** Confirm failed, invalid, and interrupted actions do not grant outcome advancements.
- [ ] **UNTESTED:** Confirm A Better Remedy and Master of the Craft require actual crafting, not commands or inventory grants.
- [ ] **UNTESTED:** Inspect all items in inventory, hotbar, both hands, dropped form, creative tab, and at common GUI scales.
- [ ] **UNTESTED:** Inspect every tooltip, final effect icon, enhanced gold name/glint, green statistic, refinement line, and dose-sensitive model.

## 6. Vanilla recipe book and JEI

- [x] **PASSED:** JEI 19.69.0.456 loads optionally; ordinary and enhancement recipe displays, reusable Guide input, and enhanced output were inspected in v0.4.0.
- [x] **PASSED:** Client startup succeeds both with and without JEI; the production JAR contains no JEI dependency or classes.
- [ ] **UNTESTED — RELEASE BLOCKING:** Verify recipe-book discovery/display for all base recipes, eight discipline unlock groups, Guide unlocks, and Guide assembly.
- [ ] **UNTESTED — RELEASE BLOCKING:** Exercise JEI transfer for every base and enhancement recipe, including full-dose selection and reusable knowledge handling.
- [ ] **UNTESTED:** Confirm JEI usage/tooltips for every base/enhanced/dose state and document any misleading component display.
- [ ] **DEFERRED — OWNER ACCEPTANCE REQUIRED:** Separate enhanced ingredient-list variants require a JEI subtype plugin; current recipes remain accurate without one.

## 7. Dedicated server, multiplayer, and persistence

- [x] **PASSED:** Dedicated development server reaches `Done` without JEI or client-only class failures.
- [x] **PASSED:** Item components and effects use persistent/network codecs or vanilla synchronized state; automated serialization tests pass.
- [ ] **UNTESTED — RELEASE BLOCKING:** Join a dedicated server with two real clients and ordinary latency; repeat application, crafting, containers, and advancement actions.
- [ ] **UNTESTED:** Transfer base/enhanced/partial-dose items through inventory, containers, dropping, death, and another player; reconnect and reload the world.
- [ ] **UNTESTED:** Confirm effect duration, dose/model/tooltip, creeper fuse state, and container results agree on both clients.
- [ ] **UNTESTED:** Exercise player-specific Carrion targeting and musk/repellent behavior with protected and untreated players together.
- [ ] **UNTESTED:** Verify retaliation state through save/reload, expiry, multiple attackers, multiple creatures, and cross-dimension player movement.
- [ ] **UNTESTED:** Confirm merchant offers and persistent one-time trader marker survive shutdown/restart.

## 8. Performance and compatibility

- [x] **PASSED:** Static review found no global entity scans, custom packet loop, unbounded static collection, continuous particle spam, or production debug logger.
- [x] **PASSED:** Avoidance uses existing goal/Brain visible-entity systems; retaliation state is per creature and pruned during later queries/attacks.
- [ ] **UNTESTED — RELEASE BLOCKING:** Run a representative modpack containing JEI, an AI-altering mod, an effect-removal mod, a loot-modifier mod, and a resource pack.
- [ ] **UNTESTED:** Profile a populated world with many creepers, skeletons, hoglins, and silverfish; compare tick time with and without the mod.
- [ ] **UNTESTED:** Test compatible modded animals/effects and opt-in tagged undead/skeleton entities.

Known compatibility risks:

- Mods overwriting the six targeted vanilla methods may bypass or conflict with movement, fishing, creeper, hoglin, Carrion Balm, or Silverfish behavior.
- Tagged modded Wolf Musk entities must use `PathfinderMob` goal navigation; Carrion Balm entities must use vanilla ranged `TargetingConditions`.
- Global loot modifier ordering can affect which entry is considered the ordinary archaeology reward; only the successful rare trail-ruins result intentionally replaces slot zero.
- Merchant overhaul mods may replace NeoForge trade events or ordinary offer serialization.
- Retaliation entries are stored per creature in persistent NBT. Expired entries are pruned on the next relevant query or recorded attack, not by a global tick scan.

## 9. Publication gate

- [ ] Resolve every **FAILED** item.
- [ ] Complete every **UNTESTED — RELEASE BLOCKING** item or explicitly accept and document its risk.
- [ ] Review release notes, screenshots, description, licensing, author/contact metadata, and installation instructions.
- [ ] Produce a final clean build from the approved commit and record its SHA-256.
- [x] **PASSED:** Confirm no private/local files are added to the release archive.
- [ ] Obtain explicit project-owner authorization before any upload or publication.
