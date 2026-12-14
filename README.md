# Roots & Remedies

> A little knowledge goes a long way.

Roots & Remedies is a Vanilla+ NeoForge mod for Minecraft 1.21.1. It adds grounded medicinal treatments, environmental protection, creature repellents, animal care, and discoverable herbal knowledge using existing vanilla ingredients.

This repository contains the `1.0.0` production release. All seventeen approved preparations have enhanced variants, alongside the Herbal Knowledge collection system: eight discoverable manuscripts, the reusable Herbalist's Guide, structure and archaeology acquisition, librarian and wandering-trader offers, and a thirteen-advancement gameplay branch. All twelve visible custom remedy effects use finalized owner artwork. The project owner has manually validated crafting, preparation effects, JEI compatibility, and the Cure-all container-conservation correction. Remaining unverified edge cases, including live two-client multiplayer, are recorded accurately in `RELEASE_CHECKLIST.md`.

## Herbal Knowledge

Each of the 17 preparations belongs to exactly one of eight manuscript disciplines through the centralized mapping used by enhancement recipes. Manuscripts stack to 16, have no direct use behavior, and are obtained from specifically approved vanilla loot sources or rare trader offers. They are not craftable.

One data-driven NeoForge global loot modifier adds at most one manuscript to approved chest loot while retaining ordinary loot. Shared-table outcomes are mutually exclusive. A successful 7% Wilds roll on the rare trail-ruins archaeology table replaces its ordinary reward. Probabilities and source mappings can be adjusted in `data/rootsandremedies/loot_modifiers/manuscript_loot.json` without changing Java.

Expert librarians have a supported NeoForge trade listing which produces an actual manuscript-purchase offer for approximately 25% of newly generated experts. Vanilla merchant costs cannot match a shared item tag without invasive changes, so each offer chooses one fixed manuscript type and pays 5–8 emeralds for it, up to four uses. Newly generated wandering traders independently roll once for a 10% chance to append one 24-emerald manuscript sale; the persistent roll marker and ordinary merchant-offer serialization prevent rerolling on reopen or reload.

The Herbalist's Guide uses a standard shaped 3×3 recipe containing all eight distinct manuscripts around a vanilla book. That assembly still consumes every ingredient. Four ordinary advancements track obtaining a preparation, finding any manuscript, separately discovering all eight, and actually crafting the guide.

## Enhanced preparations

Every preparation uses the same registered item plus a persistent, network-synchronized `enhanced` data component. This keeps existing textures, dose-sensitive models, application logic, stack limits, containers, and recipe identity while ensuring base and enhanced stacks remain distinct. Enhanced items have an `Enhanced` prefix, golden name, vanilla enchantment glint, green improved-stat text, and the refinement line. The standard glint is the deliberate compatibility fallback: recoloring only these items would require invasive rendering hooks or a global change to vanilla enchanted items.

Enhancement recipes are ordinary shapeless crafting recipes backed by a narrow component-aware serializer. A full base preparation plus its matching manuscript—or the Herbalist's Guide—produces exactly one enhanced preparation and returns the knowledge item to its crafting slot. Partial multi-dose preparations, already enhanced inputs, wrong manuscripts, and extra ingredients do not match. Manuscripts stack safely because one item is consumed and one remainder is returned per craft. The guide substitutes for every discipline, while its own assembly recipe continues to consume all eight manuscripts and the book.

The recipes use vanilla recipe-book data and inherit the shapeless recipe representation. JEI 19.69.0.456 is available only as an optional development runtime (`-Penable_jei=true`); the production mod has no JEI dependency or JEI class references. JEI displays both ordinary and enhancement recipes, including the reusable Guide input and enhanced output. Because base and enhanced preparations share registered item identities and differ by components, JEI reports duplicate creative variants and its ingredient browser does not list every enhanced state separately. Recipe output display is correct; recipe transfer, all reusable remainders, and full-inventory behavior remain hands-on checks.

The existing data-driven loot modifier also allows one rare, ordinary base preparation after a failed manuscript roll in eleven approved chest sources. The configured chance is conditional on no manuscript; selections are uniform, full-dose where applicable, never enhanced, and mutually exclusive with the mod's manuscript reward. Vanilla and unrelated modded loot remain additive and unchanged.

## Preparation architecture

`PreparationItem` owns the shared hold-to-apply lifecycle and performs completion-time server validation. Multi-dose containers and stackable single-use items specialize only the successful consumption step, ensuring interrupted or rejected applications leave inventory state unchanged. Single-use items return a replacement stack after successful Survival use so hand-slot synchronization follows the same safe replacement path used by the corrected multi-dose framework.

Cure-all and Diver's Tonic use the same crafting-compatible contained-shapeless recipe serializer. Their honey bottle becomes the preparation's own vessel, so crafting suppresses that bottle's vanilla glass remainder while preserving unrelated remainders such as Cure-all's milk bucket. The preparation returns its one incorporated glass bottle only when consumed.

Environmental salves share a one-second brush application, persistent-remedy replacement, stack-to-16 consumption, and bowl return. `ContainerReturnHelper` provides the same last-item replacement, larger-stack insertion, full-inventory drop, and Creative preservation rules to timed single-use and entity-targeted preparations. The shared multi-dose framework returns a glass bottle by default and lets Carrion Balm select its approved bowl without changing dose synchronization.

`EntityTargetedPreparationItem` provides the separate instant-use foundation for animal treatments. A narrowly scoped NeoForge entity-interaction listener runs before an entity's own interaction method, allowing a valid treatment to preempt unrelated actions such as toggling an owned wolf's sitting state. Invalid treatments do not cancel the event, so ordinary vanilla interactions continue. Validation, healing, consumption, and container return are server-authoritative; the shared container helper replaces the last held salve, inserts a bowl after consuming from a larger stack, or drops the bowl when the inventory is full.

Shepherd's Salve heals eligible injured entities in the data-driven `rootsandremedies:healable_animals` entity-type tag by 50% of their actual maximum health, capped at maximum health. It is single-use, stacks to 16, returns one bowl after successful Survival treatment, and neither consumes nor returns a bowl in Creative mode.

Recovery Feed reuses that entity-targeted path and animal tag, but filters active effects by Minecraft's registered `HARMFUL` category. It copies the effect holders before removal to avoid concurrent modification, calls the standard cancellable removal path for compatibility, and consumes one feed without returning a container only when at least one harmful effect was actually removed. Beneficial and neutral effects remain active.

Medicinal Wrap and Wound Dressing share one hidden `healing_treatment` mob effect. The effect's amplifier selects either the six-pulse, 40-tick wrap schedule or the four-pulse, 200-tick dressing schedule. A player cannot begin either treatment while this effect is active, so repeated or mixed applications cannot create additive healing schedules. The effect uses no particles or HUD icon and remains independent of the future persistent-remedy slot.

Both healing preparations use Minecraft's built-in brush animation to provide continuous visual feedback while the use button must remain held. The established application durations and subtle completion sound remain unchanged.

Persistent protective remedies use ordinary custom mob effects and are grouped by the `rootsandremedies:persistent_protective_remedies` mob-effect tag. `PersistentRemedyManager` removes a different tagged remedy before applying a new one; applying the same effect refreshes its duration at amplifier zero. Vanilla effects and the independent healing-treatment effect are left untouched. Vanilla effect serialization, expiry, death cleanup, and milk cures provide the lifecycle without custom networking or entity scans.

Diver's Tonic uses NeoForge's `LivingBreatheEvent`, which receives the air-consumption amount after vanilla Respiration/Oxygen Bonus processing. While the player still has positive air, the tonic alternates eligible one-point consumption opportunities for a 50% reduction. It does not change maximum air, refill air, depleted-air drowning behavior, damage, or the vanilla bubble HUD. Its honey bottle is incorporated into the tonic through a crafting-compatible shapeless recipe serializer that suppresses only that bottle's usual remainder.

Angler's Bait adjusts only a newly initialized positive `FishingHook` waiting period belonging to the protected player. A narrow server-side mixin records whether the wait was uninitialized at the start of `catchingFish` and applies a rounded 35% reduction at method exit, after vanilla has generated the wait and subtracted Lure. Approach timing, bite timing, rain/sky decrements, open-water state, Luck of the Sea, loot, experience, durability, and reeling are untouched.

Carrion Balm is a three-dose persistent protective remedy. While active, eligible undead using vanilla ranged target conditions can initially detect the protected player only within 40% of their ordinary visibility-adjusted range. Eligibility is controlled by `rootsandremedies:carrion_balm_affected`; existing targets and retaliation continue normally, and unprotected players are unaffected.

Creeper Musk is a three-dose persistent protective remedy that doubles the configured fuse of a creeper naturally beginning to swell against the protected player. The server locks that decision for one fuse sequence and synchronizes it through vanilla entity data, so target changes or effect expiry cannot repeatedly reset or abruptly shorten the fuse and client swelling uses the same duration. A fully cancelled fuse reevaluates its current target when it begins again; fresh manual ignition retains the ordinary fuse.

Feline Musk and Wolf Musk are three-dose persistent protective remedies that add ordinary vanilla avoidance goals. Feline Musk makes creepers, including charged creepers, avoid protected players within six blocks; Wolf Musk does the same for tagged skeleton-type mobs. A successful direct or player-attributable projectile hit suspends only that creature's avoidance of only that attacker for 300 ticks. Native cat, ocelot, and wolf avoidance remains registered, and no custom networking or global entity scan is used.

Hoglin Repellent integrates with the existing Brain `AVOID_TARGET` activity instead of attaching a goal to a Brain-driven mob. Visible protected players within seven blocks become an owner-tracked avoidance memory for adult and baby hoglins. Native warped-fungus memory and group behavior remain intact, while the shared per-creature retaliation exception permits ordinary combat against an attacker for 300 ticks.

Silverfish Repellent filters only ranged initial player-acquisition checks performed by silverfish. Existing targets, range-less retaliation, ally alerting, spawning, infested-block behavior, and endermites are outside that filter.

Movement Salve modifies only the vanilla paths responsible for approved obstacles. Two narrow mixins adjust cobweb and sweet-berry stuck multipliers, honey's block speed factor, and slime's walking damping for protected players. Soul sand, water, Slowness, powder snow, berry damage, slime bouncing, honey sliding, and all unprotected entities retain vanilla behavior. Vanilla mud has no movement penalty in 1.21.1 and is therefore left unchanged.

Ember Salve modifies Minecraft's built-in `generic.burning_time` attribute, reducing new or renewed ignition durations to 25% without repeatedly scaling the live fire timer. Frost Salve clears frozen ticks when applied and holds that counter at zero while active; it does not alter powder-snow collision, sinking, or movement.

Herbal Antidote intercepts `MobEffectEvent.Applicable`, which NeoForge fires with the source entity passed to `LivingEntity.addEffect`. Vanilla bees and cave spiders pass themselves as the Poison source, so the event rejects Poison only when the target has Herbal Antidote and the source is a `Bee` or `CaveSpider`. Direct attack damage is never canceled. Potions, arrows, food, commands, witches, and unrelated sources do not match this source check. No mixin or last-attacker inference is used, and Poison already active before drinking is preserved.

Medicinal Wrap deducts its three-point reserve cost from saturation first. Vanilla hunger is integer-valued, so if fractional saturation leaves a fractional remainder, the hunger portion is rounded up to the next whole point to avoid undercharging. Ordinary integral saturation and hunger states are charged exactly three combined reserve points.

## Development environment

- Minecraft: 1.21.1
- NeoForge: 21.1.267
- Java toolchain: 21
- Gradle wrapper: 9.2.1
- ModDevGradle: 2.0.148

The Gradle build can provision a local Java 21 toolchain through the Foojay resolver when Java 21 is not already installed.

## Installation requirements

- Minecraft Java Edition 1.21.1.
- NeoForge 21.1.267 or a later compatible 21.1.x build accepted by the declared dependency range.
- Java 21.
- No mandatory mod dependency beyond NeoForge; JEI is optional.

The project owner must still supply any desired author, homepage, issue-tracker, source-code, and logo metadata before public distribution. The declared license remains `All Rights Reserved`; this audit does not make or change the owner's licensing decision.

## Common commands

On Windows, run these from this directory:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
.\gradlew.bat runServer
```

The dedicated-server run uses `--nogui`. The first run may download Minecraft, NeoForge, mappings, assets, and a Java 21 toolchain.

JEI is optional and used only for development validation. It is enabled by default in this checkout; use `-Penable_jei=false` on a client or server command to test the production dependency boundary. The built mod does not require JEI.

Gradle itself must be launched with a supported JVM. Java 21 is recommended. If the machine's default `java` is Java 26, set `JAVA_HOME` to a Java 21 installation before running the wrapper. A Java 17 bootstrap JVM also works because Gradle selects the configured Java 21 toolchain for compilation and Minecraft execution.

If this checkout remains under OneDrive and Java reports `AccessDeniedException` while closing dependency JARs, place the Gradle user home outside OneDrive for the command, for example:

```powershell
$env:GRADLE_USER_HOME = "$env:LOCALAPPDATA\Temp\roots-remedies-gradle-home"
.\gradlew.bat build
```

## Datapack customization

Pack authors can replace the ordinary recipe and recipe-discovery JSON files, tune manuscript and natural-preparation loot in `data/rootsandremedies/loot_modifiers/manuscript_loot.json`, and extend the included entity, item, and mob-effect tags. Merchant generation chances, remedy durations and potency, and global preparation enablement remain code-defined in 0.4.0. A future server configuration should preserve datapack precedence and clearly define synchronization and reload behavior; none is introduced by this milestone.

## Documentation

- `DESIGN_SPEC.md` is the authoritative gameplay specification.
- `ROADMAP.md` records milestone status, investigations, known issues, and tests.
- `AGENTS.md` contains permanent repository instructions for future Codex sessions.
- `TEMPORARY_ASSETS.md` records asset provenance and any temporary development artwork.
- `RELEASE_CHECKLIST.md` is the development-only release-candidate test and publication gate.
- `CHANGELOG.md` contains public-facing release notes.

All final item textures and branding assets remain owner-supplied. Publication to CurseForge or any other platform requires explicit authorization.
