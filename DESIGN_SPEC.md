# Roots & Remedies — Authoritative Gameplay Specification

> A little knowledge goes a long way.

This document is the authoritative gameplay specification for Roots & Remedies. Approved mechanics, recipes, durations, and balancing values must not be changed silently.

## Project identity and philosophy

- Display name: Roots & Remedies
- Mod ID: `rootsandremedies`
- Minecraft: 1.21.1
- Loader: NeoForge 21.1.x
- Java: 21
- Initial development version: 0.0.1
- Target public release: 1.0.0
- Distribution target: CurseForge
- Art direction: vanilla Minecraft, 16×16 pixel art
- Required external dependencies: none beyond NeoForge
- JEI compatibility: required, but optional at runtime

Roots & Remedies introduces practical survival preparations using existing vanilla Minecraft ingredients. Remedies provide adaptability and resourcefulness; potions provide cumulative magical power.

The mod rewards collecting overlooked vanilla resources, exploring different environments, preparing for expeditions, and understanding existing Minecraft mechanics. It must maintain a grounded Vanilla+ experience, make most preparations accessible before the Nether, preserve the relevance of brewing, armor, and enchantments, avoid unnecessary complexity and power creep, use existing systems where practical, support single-player and multiplayer, and favor maintainability and compatibility.

### Outside the initial release scope

- New blocks or crafting workstations.
- New mobs.
- New plants, ores, biomes, or world generation.
- Equipment treatments.
- Skill trees or research systems.
- Custom guidebooks.
- Custom HUD elements.
- Custom keybinds.
- Toxicity systems.
- Global remedy cooldowns.
- Mandatory external mod dependencies.

## Initial content roster

All preparation recipes are shapeless crafting-table recipes. Unless stated otherwise, each listed ingredient is required in a quantity of one. The Herbalist's Guide is the explicitly approved shaped-recipe exception.

| Item | Ingredients | Crafting yield | Consumption |
|---|---|---:|---|
| Herbal Antidote | Spider eye, dandelion, charcoal, glass bottle | 1 | 3 doses |
| Medicinal Wrap | Paper, oxeye daisy, honey bottle | 2 | Stackable to 16 |
| Wound Dressing | Paper, azure bluet, string | 2 | Stackable to 16 |
| Cure-all | Milk bucket, honey bottle, oxeye daisy, gold nugget | 1 | 3 doses |
| Movement Salve | Slimeball, kelp, bowl | 1 | Stackable to 16 |
| Ember Salve | Charcoal, poppy, honeycomb, bowl | 1 | Stackable to 16 |
| Frost Salve | Rabbit hide, blue orchid, honeycomb, bowl | 1 | Stackable to 16 |
| Carrion Balm | Rotten flesh, brown mushroom, honeycomb, bowl | 1 | 3 doses |
| Creeper Musk | Gunpowder, brown mushroom, ink sac, glass bottle | 1 | 3 doses |
| Feline Musk | Raw cod, raw salmon, fern, glass bottle | 1 | 3 doses |
| Wolf Musk | Bone, rabbit hide, fern, sweet berries, glass bottle | 1 | 3 doses |
| Hoglin Repellent | Warped fungus, crimson roots, honeycomb, glass bottle | 1 | 3 doses |
| Silverfish Repellent | Charcoal, ink sac, red mushroom, glass bottle | 1 | 3 doses |
| Shepherd's Salve | Oxeye daisy, wheat, honeycomb, bowl | 1 | Stackable to 16 |
| Recovery Feed | Wheat, milk bucket, allium | 2 | Stackable to 16 |
| Diver's Tonic | Kelp, seagrass, honey bottle | 1 | Stackable to 16 |
| Angler's Bait | Spider eye, wheat seeds, kelp | 2 | Stackable to 16 |

## Preparation specifications

### Herbal Antidote

- Duration: 45 seconds per application (900 ticks; 135 seconds across all three doses).
- Drinking time: 1.6 seconds.
- Completely prevents new Poison effects directly inflicted by bees and spiders, including cave spiders.
- Does not prevent direct attack damage.
- Does not remove existing Poison.
- Does not prevent Poison from witches, potions, food, or unrelated sources.
- Persistent exclusive remedy.

### Medicinal Wrap

- Application time: 1 second.
- Restores 6 health points (3 hearts) over 2 seconds.
- Consumes 3 food-reserve points, deducting saturation first and then hunger if necessary.
- If combined food reserves are insufficient, application fails without consuming the item.
- Requires missing health.
- Healing cannot amplify itself through repeated applications.
- Does not replace persistent protective remedies.

### Wound Dressing

- Application time: 2 seconds as the current working default.
- Restores 4 health points (2 hearts) over 10 seconds.
- Has no additional metabolic cost.
- Requires missing health.
- Healing cannot amplify itself through repeated applications.
- Does not replace persistent protective remedies.
- Exact healing tick intervals may be selected during implementation, provided total healing and duration remain correct.

### Cure-all

- Drinking time: 1.6 seconds.
- Removes all active effects that vanilla milk would normally remove, including beneficial effects.
- Restores 2 health points (1 heart) after cleansing.
- Uses vanilla milk-cleansing semantics rather than indiscriminately removing effects milk cannot cure.
- Immediate treatment.
- Can be used at full health when there is an applicable cleansing benefit.

### Movement Salve

- Single-use preparation, stackable to 16.
- Duration: 120 seconds (2,400 ticks).
- Application time: 1 second.
- Reduces eligible block-based movement penalties by 75%.
- Eligible blocks include cobwebs, honey blocks, slime blocks, mud where applicable, and sweet berry bushes.
- Does not modify soul sand or soul soil behavior and preserves Soul Speed.
- Does not affect Slowness effects, powder snow, or water currents.
- Preserves unrelated block behavior, including slime bouncing, berry bush damage, and honey sliding where technically possible.
- Modifies the actual slowdown penalty rather than applying a generic movement-speed boost.
- Vanilla mud has no movement slowdown in Minecraft 1.21.1, so no artificial mud penalty or benefit is added.
- Persistent exclusive remedy.

### Ember Salve

- Single-use preparation, stackable to 16.
- Duration: 90 seconds (1,800 ticks).
- Application time: 1 second.
- Reduces residual burning duration by 75%.
- Does not grant fire immunity.
- Does not prevent direct fire, lava, or magma-block damage.
- Must not repeatedly multiply remaining fire ticks each game tick.
- Preserves the usefulness of Fire Resistance potions.
- Persistent exclusive remedy.

### Frost Salve

- Single-use preparation, stackable to 16.
- Duration: 150 seconds (3,000 ticks).
- Application time: 1 second.
- Clears existing freezing upon application.
- Prevents new freezing accumulation and freezing damage while active.
- Does not prevent sinking into powder snow.
- Preserves the usefulness of leather boots.
- Persistent exclusive remedy.

### Carrion Balm

- Multi-dose preparation with 3 doses.
- Duration: 45 seconds per application (900 ticks; 135 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Reduces eligible undead detection range by 60%.
- Eligible entities: zombies, husks, drowned, zombie villagers, skeletons, strays, bogged, and wither skeletons, controlled by the `rootsandremedies:carrion_balm_affected` entity-type tag.
- Excludes the Wither, phantoms, and zombified piglins.
- Does not cause already-engaged enemies to immediately abandon their target.
- Attacking an affected mob permits normal retaliation.
- Applies per protected player; it does not reduce global follow-range attributes or affect detection of untreated players.
- Persistent exclusive remedy.

### Creeper Musk

- Multi-dose preparation with 3 doses.
- Duration: 45 seconds per application (900 ticks; 135 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Doubles the creeper's configured fuse duration when a natural swell sequence begins against the protected player; the vanilla 30-tick fuse becomes 60 ticks.
- Does not alter explosion damage, explosion radius, or charged-creeper properties.
- Preserves ordinary behavior when interacting with untreated players.
- Fresh manual ignition, including flint and steel, retains the configured ordinary fuse duration.
- The natural-fuse policy is locked when swelling begins and remains fixed until explosion or full cancellation. Target changes and effect removal do not alter a fuse already in progress; a later fuse reevaluates the current target and protection.
- Uses the creeper's single shared fuse in multiplayer and does not create per-player explosion timers.
- Persistent exclusive remedy.

### Feline Musk

- Multi-dose preparation with 3 doses.
- Duration: 30 seconds per application (600 ticks; 90 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Causes creepers, including charged creepers, to avoid the treated player similarly to their natural avoidance of cats.
- Avoidance radius: 6 blocks.
- Attacking an affected creeper temporarily suspends avoidance of the attacking player for 15 seconds.
- The retaliation exception is per creature and per player, refreshes on another successful hit, and includes player-attributable projectiles.
- Does not clear a target or force retaliation; vanilla targeting, swelling, manual ignition, and native cat/ocelot avoidance remain intact.
- Preserves avoidance of other protected players.
- Persistent exclusive remedy.

### Wolf Musk

- Multi-dose preparation with 3 doses.
- Duration: 30 seconds per application (600 ticks; 90 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Causes eligible skeleton-type mobs to avoid the treated player similarly to natural wolf avoidance.
- Eligible entities are controlled by the `rootsandremedies:wolf_musk_affected` entity-type tag; defaults are skeletons, strays, bogged, and wither skeletons.
- Avoidance radius: 6 blocks.
- Attacking an affected mob temporarily suspends avoidance of the attacking player for 15 seconds.
- The retaliation exception is per creature and per player, refreshes on another successful hit, and includes player-attributable projectiles.
- Does not clear a target or force retaliation; vanilla ranged/melee combat and native wolf avoidance remain intact.
- Preserves avoidance of other protected players.
- Persistent exclusive remedy.

### Hoglin Repellent

- Multi-dose preparation with 3 doses.
- Duration: 45 seconds per application (900 ticks; 135 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Causes hoglins to avoid the treated player in a manner inspired by warped-fungus avoidance.
- Includes adult and baby hoglins.
- Avoidance radius: 7 blocks.
- Attacking an affected hoglin temporarily suspends avoidance of the attacking player for 15 seconds.
- The retaliation exception is per hoglin and per player, refreshes on another successful hit, and includes player-attributable projectiles.
- Uses the hoglin's existing Brain avoidance activity and preserves native warped-fungus memory, group behavior, movement, breeding, and zombification.
- Excludes zoglins, piglins, and piglin brutes.
- Persistent exclusive remedy.

### Silverfish Repellent

- Multi-dose preparation with 3 doses.
- Duration: 60 seconds per application (1,200 ticks; 180 seconds across all three doses).
- Application time: 1 second.
- Uses the brush animation while applying.
- Prevents silverfish from initiating combat against the treated player.
- Does not interrupt an existing target or suppress range-less retaliation and native ally alerts.
- Does not prevent emergence from infested blocks or summoning other silverfish.
- Attacking a silverfish permits normal retaliation.
- Does not alter spawning, block merging, movement, damage, or incoming damage.
- Does not affect endermites.
- Persistent exclusive remedy.

### Diver's Tonic

- Single-use preparation, stackable to 16.
- Duration: 90 seconds (1,800 ticks).
- Drinking time: 1.6 seconds with the vanilla drinking animation and sound.
- Reduces underwater oxygen consumption by 50% without granting Water Breathing.
- Alternates only positive air-consumption opportunities exposed after vanilla Respiration/Oxygen Bonus calculations.
- Does not increase maximum air, restore current air, alter the bubble HUD, change surfacing recovery, slow depleted-air drowning cadence, reduce drowning damage, or affect swimming, mining, or visibility.
- Water Breathing, Conduit Power, turtle shells, Respiration, bubble columns, air pockets, and Creative invulnerability retain vanilla behavior.
- Successful Survival use returns one glass bottle; Creative use returns none.
- The honey bottle is incorporated into the crafted tonic, so the recipe suppresses only that ingredient's usual glass-bottle crafting remainder.
- Persistent exclusive remedy; milk and Cure-all remove it.

### Angler's Bait

- Single-use preparation, stackable to 16.
- Duration: 90 seconds (1,800 ticks).
- Application time: 1 second with the brush animation.
- Reduces each newly initialized eligible fishing wait by 35%, rounded up to 65% of the untreated wait, after vanilla Lure subtraction.
- Applies once per waiting period owned by the protected player. A wait initialized while active retains its adjusted value after expiry; later waits are normal unless protection is active again.
- Rain, sky visibility, fish approach, bite window, rod durability, Luck of the Sea, open-water checks, loot tables, experience, catch count, and reeling remain vanilla.
- Does not attach data to fishing rods, affect another player's bobber, create instant bites, return a container, or add a fishing interface.
- Persistent exclusive remedy; milk and Cure-all remove it.

### Shepherd's Salve

- Single-use preparation, stackable to 16.
- Applied directly to an eligible animal by right-click.
- Instant application.
- Restores 50% of the animal's maximum health, capped at maximum health.
- Cannot be consumed on a healthy animal.
- A successful Survival application consumes one salve and returns one vanilla bowl.
- Creative applications consume no salve and return no bowl.
- Does not trigger breeding, taming, or accelerated growth.
- Players may treat other players' companions.

### Recovery Feed

- Single-use preparation, stackable to 16.
- Applied directly to an eligible animal by right-click.
- Instant application.
- Removes all removable effects in Minecraft's registered harmful category while preserving beneficial and neutral effects.
- Cannot be consumed on an animal without an applicable harmful effect.
- A successful Survival application consumes one feed and returns no container.
- Creative applications consume no feed and return no container.
- Does not restore health, modify player hunger, or create a persistent effect.
- Does not trigger breeding, taming, or accelerated growth.
- Players may treat other players' companions.

## Animal eligibility

Use data-driven entity tags for supported animals. Initial eligible entities are wolves, cats, parrots, horses, donkeys, mules, llamas, trader llamas, camels, cows, sheep, pigs, chickens, rabbits, foxes, goats, and axolotls. Exclude hostile mobs, villagers, and players.

## Universal multi-dose system

Eight preparations use a shared three-dose container system.

- Maximum stack size: 1.
- Newly crafted containers have three doses.
- Successful applications consume one dose.
- The final application returns the preparation's empty vanilla container: a bowl for Carrion Balm and a glass bottle for the seven bottled preparations.
- Interrupted or invalid applications do not consume doses.
- Remaining doses use a custom item data component and persist through saving, loading, dropping, and transferring.
- Three distinct visual fill levels are required.
- Do not show a durability bar.
- Show remaining doses in item tooltips.
- Do not support refilling or combining partially used containers.
- Do not add a HUD.
- Creative-mode behavior follows familiar vanilla consumption conventions.
- Use client-side model predicates compatible with Minecraft 1.21.1 for fill-level selection.

## Environmental salve consumption

Movement Salve, Ember Salve, and Frost Salve are single-use preparations that stack to 16. A successful completed Survival application consumes exactly one salve and returns one vanilla bowl. The last salve in a held stack is replaced by the bowl; use from a larger stack inserts the bowl into inventory or drops it when inventory is full. Creative applications consume no salve and generate no bowl. Interrupted applications consume nothing.

## Universal effect management

- Only one persistent Roots & Remedies protection or repellent effect may be active per entity.
- Applying a different persistent remedy replaces the previous one.
- Reapplying the same persistent remedy refreshes duration rather than adding duration cumulatively.
- Vanilla potion effects coexist normally with remedies.
- Switching remedies does not remove unrelated modded effects.
- Immediate healing, animal treatments, and healing-over-time treatments do not occupy the persistent remedy slot.
- Repeated healing treatments must not multiply healing rates.
- Milk and Cure-all remove applicable remedy effects.
- There are no global cooldowns or toxicity systems.
- Prefer custom mob effects for persistent remedies so duration tracking and status presentation integrate with vanilla.

## Universal application rules

- Self-applied preparations require holding right-click until application completes.
- Herbal Antidote, Cure-all, and Diver's Tonic use vanilla drinking animations.
- Salves, balms, musk, wraps, and dressings use suitable existing vanilla item-use animations.
- Animal treatments use direct right-click interactions.
- Both main hand and offhand are supported.
- Medicinal preparations remain usable at full hunger.
- Interrupted or invalid applications consume no resources.
- Healing cannot be wasted on fully healed targets unless another applicable benefit exists.
- Successful applications use appropriate subtle sounds and particles.
- No custom keybinds or menus.

## Crafting and discovery

- Use the vanilla crafting table only.
- All preparation recipes are shapeless; the Herbalist's Guide uses its approved shaped 3×3 arrangement.
- Recipes unlock when a relevant ingredient is acquired.
- Support the vanilla recipe book.
- All recipes must appear correctly in JEI, while JEI remains optional at runtime.
- Milk buckets return their appropriate empty crafting containers. Honey bottles return glass only when the output does not incorporate that bottle; Cure-all and Diver's Tonic suppress the crafting remainder and return their incorporated glass container through consumption instead.

## Tooltip standards

Each preparation communicates its display name, a clear effect description, duration where applicable, remaining doses where applicable, important limitations or trade-offs, and direct-application instructions for animal treatments. Use localization entries rather than hardcoded English wherever practical.

## Asset conventions

All final item textures are supplied by the project owner. Do not generate final artwork or overwrite owner-supplied artwork without authorization.

Multi-dose texture names:

- `item_name.png` — full container, three doses.
- `item_name_2.png` — two doses remaining.
- `item_name_1.png` — one dose remaining.

Single-use texture names use `item_name.png`.

Planned assets comprise 24 multi-dose item textures, 7 single-use item textures, 31 total item textures, additional persistent-effect icons, potential healing-effect icons, and later project branding assets.

## Herbal Knowledge and enhanced preparations — implemented through 0.3.0

Eight non-craftable manuscripts form an exploration-based collection layer. Every manuscript stacks to 16, has no direct use action, belongs to `rootsandremedies:manuscripts`, and displays its discipline plus associated preparation names. `ManuscriptDiscipline` is the authoritative one-to-many association and covers each of the 17 preparations exactly once:

| Discipline | Preparations |
| --- | --- |
| Restoration | Cure-all, Medicinal Wrap, Wound Dressing |
| Purification | Herbal Antidote, Recovery Feed |
| Adaptation | Movement Salve, Diver's Tonic |
| Temperance | Ember Salve, Frost Salve |
| Undead | Carrion Balm, Wolf Musk |
| Deterrence | Creeper Musk, Feline Musk, Silverfish Repellent |
| Husbandry | Shepherd's Salve |
| Wilds | Angler's Bait, Hoglin Repellent |

Approved chest distribution uses one additive, data-driven NeoForge global loot modifier. It targets `minecraft:chests/village/village_temple`, `simple_dungeon`, `woodland_mansion`, `igloo_chest`, `desert_pyramid`, `shipwreck_supply`, `underwater_ruin_big`, `underwater_ruin_small`, `buried_treasure`, `ruined_portal`, `stronghold_library`, `ancient_city`, `abandoned_mineshaft`, `jungle_temple`, `pillager_outpost`, `village/village_butcher`, and `village/village_shepherd`. Each container receives at most one quantity-one manuscript, shared outcomes are mutually exclusive, and ordinary loot remains intact. The rare archaeology target is `minecraft:archaeology/trail_ruins_rare`; only a successful 7% Wilds outcome clears and replaces that generated reward. The complete probabilities are stored in `data/rootsandremedies/loot_modifiers/manuscript_loot.json` for datapack adjustment.

Expert librarian integration uses NeoForge's villager-trade event. Vanilla `ItemCost` requires a fixed item and cannot accept an item tag, so the approved safe fallback is used: a generated offer chooses one of the eight manuscript types, fixed for that offer, and pays a fixed 5–8 emeralds for up to four uses. The conditional listing produces approximately 25% actual offer availability under the vanilla expert librarian selection process. Wandering traders roll exactly once when first joining a server: 10% receive one additional sale of a uniformly selected manuscript for 24 emeralds, one use, no restock. A persistent entity marker prevents rerolls, and vanilla offer serialization preserves the result. Ordinary trades are not replaced. No custom networking, merchant interface, mixin, profession, or currency is introduced.

The stack-one Herbalist's Guide is crafted in a shaped 3×3 grid: Restoration/Purification/Adaptation, Temperance/Book/Undead, Deterrence/Husbandry/Wilds. All nine ingredients are consumed and no remainder is produced. The recipe unlocks on obtaining any manuscript. Its item has no direct use or custom interface.

The vanilla advancement branch is A Little Knowledge (obtain any base preparation), Folk Wisdom (obtain any manuscript), Well Read (eight independently persistent manuscript criteria), and Master Herbalist (the `recipe_crafted` trigger for the guide). These add no separate progression currency or interface.

### Enhanced preparation design — implemented in 0.3.0

| Preparation | Base | Enhanced |
| --- | --- | --- |
| Cure-all | 1 heart + cleansing | 1.5 hearts + cleansing |
| Medicinal Wrap | 3 hearts over 3 seconds; 3 food points | 3 hearts over 2 seconds; 2 food points |
| Wound Dressing | 2 hearts over 10 seconds | 3 hearts over 10 seconds |
| Herbal Antidote | 45 seconds per dose | 60 seconds per dose |
| Recovery Feed | Removes harmful effects | Removes harmful effects and restores 2 hearts |
| Movement Salve | 120 seconds | 180 seconds |
| Diver's Tonic | 90 seconds | 150 seconds |
| Ember Salve | 90 seconds | 150 seconds |
| Frost Salve | 150 seconds | 210 seconds |
| Carrion Balm | 45 seconds per dose | 60 seconds per dose |
| Wolf Musk | 30 seconds per dose | 45 seconds per dose |
| Creeper Musk | 45 seconds per dose | 60 seconds per dose |
| Feline Musk | 30 seconds per dose | 45 seconds per dose |
| Silverfish Repellent | 60 seconds per dose | 90 seconds per dose |
| Shepherd's Salve | 50% maximum health | 75% maximum health |
| Angler's Bait | 90 seconds | 135 seconds |
| Hoglin Repellent | 45 seconds per dose | 60 seconds per dose |

The approved base Medicinal Wrap change from two to three seconds accompanies 0.3.0. One full base preparation plus its matching manuscript produces one enhanced preparation; the guide substitutes universally. The knowledge item is returned. Only full multi-dose preparations qualify, enhancements cannot be repeated, and base/enhanced stacks remain distinct. Doses, containers, and unlisted effect strengths stay unchanged. Base and enhanced protective remedies share exclusivity.

Enhanced state is a persistent and network-synchronized Boolean item data component. This avoids 17 duplicate registrations and behavior classes while preserving item models and dose components. It also naturally prevents base/enhanced stacking. Approved numerical differences are centralized in `PreparationValues`; gameplay and tooltips read the same enhanced component. Partial multi-dose use copies all components before decrementing the dose, so enhanced identity survives 3→2→1. Final use returns the same ordinary bowl or bottle as the base item.

Enhancement uses a narrowly scoped shapeless recipe serializer because an ordinary ingredient predicate cannot reject partial-dose or already enhanced stacks. It accepts exactly one eligible base preparation and either the matching manuscript or guide, creates one full enhanced result, and returns exactly one knowledge item in that crafting slot. The guide assembly recipe remains separate and consumes its nine ingredients. Recipe discovery is granted by the matching manuscript or universally by the guide. Vanilla recipe-book representation is retained; JEI remains optional and its live presentation is not claimed without manual validation.

Enhanced items reuse every owner-supplied sprite and dose-state model. Presentation uses a golden localized name, green styling only on the improved statistic, a gold refinement line, and vanilla's animated enchantment glint. A per-item gold recolor was not added because Minecraft's shared glint render types would require invasive client rendering hooks or risk recoloring unrelated enchanted items. No custom tooltip border is used.

Rare natural discovery is integrated into the same ordered loot modifier as manuscripts. A preparation roll occurs only after all manuscript outcomes fail, guaranteeing at most one Roots & Remedies reward without depending on modifier ordering. Conditional chances and uniform eligible lists are datapack-controlled. The resulting total preparation probabilities are: village temple 3.4% (1.7% each); village shepherd 3.4% (1.7% each); simple dungeon 3.9% (1.3% each); abandoned mineshaft 3.6% (1.8% each); shipwreck supply 4.0% (2.0% each); igloo 2.75%; ruined portal 3.68%; pillager outpost 2.55% (1.275% each); jungle temple 2.8% (1.4% each); woodland mansion 3.0% (1.5% each); and bastion hoglin stable 4.0%. Generated preparations are ordinary, quantity one, and use default full-dose components.

`A Better Remedy` uses 17 alternative `recipe_crafted` criteria so any real enhancement craft qualifies. `Master of the Craft` has 17 separately required persistent crafting criteria, one per preparation. Merely receiving an enhanced stack does not satisfy either advancement.

## Planned technical architecture

- Shared preparation-item functionality.
- Shared server-authoritative entity-targeted preparation functionality.
- Custom item data component for doses.
- Custom mob effects for persistent remedies.
- Shared persistent-effect replacement logic.
- Data-driven entity and block tags.
- Limited server-side balancing configuration.
- Standard shapeless crafting recipes.
- Vanilla-compatible client model predicates.
- Server-authoritative gameplay with client-only code isolated from dedicated-server code.
- Vanilla and NeoForge APIs preferred over mixins; any mixin must be narrowly scoped and justified first.
- Movement Salve uses narrow mixins at `Entity.makeStuckInBlock`, `Entity.getBlockSpeedFactor`, and `SlimeBlock.stepOn` because NeoForge exposes no per-entity hooks for those three unrelated vanilla slowdown paths. Each intervention requires the Movement Salve effect and an approved block.

## Mandatory implementation investigations

Before the relevant features are implemented, investigate source attribution for bee- and spider-inflicted Poison, vanilla block slowdown mechanisms, correct residual-burning reduction, player-specific undead detection, multiplayer creeper fuse behavior, conditional creature avoidance AI, hoglin brain-based avoidance, milk and honey crafting remainders, and JEI representation of partially consumed items.

## Milestone 0.4.0: polish and presentation

The twelve visible persistent remedy effects use dedicated final 18×18 owner-supplied icons. Their resource names match their registered effect names. The hidden healing-treatment implementation remains intentionally absent from the HUD. Item sprites, dose-sensitive models, durations, potency, recipes, consumption, and all approved gameplay behavior are unchanged.

The Herbal Knowledge advancement branch contains thirteen gameplay advancements. The seven polish additions are `Field Medic`, `Man's Best Friend`, `Below the Surface`, `Gone Fishing`, `Natural Defenses`, `Against the Elements`, and `Prepared for Anything`. Custom criteria fire only from completed server-authoritative outcomes: actual player or animal healing, underwater Tonic completion, a successful fishing reward while protected, actual venom prevention, and actual environmental-salve application. `Prepared for Anything` requires all seventeen base preparation item identities through separately required inventory criteria. Existing acquisition, Guide, and enhancement advancements are retained.

Venom prevention supplies restrained local feedback: three short-lived effect particles and one quiet vanilla brewing sound at the protected player. It does not reveal the source creature, broadcast globally, or add custom networking. Other remedy feedback continues using the approved application animation, completion sound, visible status icon, or vanilla affected-system response.

JEI is an optional development-only runtime integration. The production JAR neither depends on nor references JEI. Version 19.69.0.456 displays ordinary recipes and component-aware enhancement recipes, including the reusable knowledge ingredient and enhanced output. Since enhanced state is an item component on the same registered item, JEI's ingredient list does not enumerate every enhanced variant separately and logs duplicate creative variants; recipe display remains correct. A no-JEI client and dedicated server must remain fully supported.

Customization remains primarily datapack-driven. Pack authors can override the 17 ordinary recipe JSONs and their discovery advancements, tune ordered manuscript probabilities and conditional natural-preparation probabilities in `loot_modifiers/manuscript_loot.json`, and extend `healable_animals`, `carrion_balm_affected`, and `wolf_musk_affected`. The `base_preparations`, `manuscripts`, and `persistent_protective_remedies` tags expose the corresponding item/effect groups. Additive global-loot-modifier behavior preserves ordinary and unrelated modded loot except for the explicitly approved trail-ruins replacement rule; the ordered modifier guarantees at most one Roots & Remedies reward. Eligibility still depends on the documented vanilla AI paths: tagged healing targets must be living animals, Carrion Balm users must use ranged `TargetingConditions`, and Wolf Musk users must be `PathfinderMob` entities with ordinary goal navigation. Librarian and wandering-trader generation chances and offer construction are code-defined and roll once for newly generated merchants. Preparation durations and potency, trade availability, and global preparation enablement are also code-defined. A future server configuration may expose those values, but should define reload/synchronization semantics, preserve datapack precedence, and never silently change existing worlds. No configuration system is added by 0.4.0.

## v0.9.0 release-candidate audit

The release-candidate audit changes no approved gameplay value, recipe, loot probability, trade economy, artwork, or progression requirement. It adds focused development-only advancement execution coverage, verifies the production dependency and packaging boundaries, and consolidates every remaining hands-on requirement in `RELEASE_CHECKLIST.md`. Version 0.9.0 indicates a technically validated candidate, not authorization to publish and not completion of the manual release gate.

The implementation inventory is 26 registered items (17 preparations, eight manuscripts, and the Herbalist's Guide), 13 mob effects (12 visible remedies plus the hidden healing scheduler), two persistent network-synchronized item components, two custom recipe serializers, one custom advancement trigger, one global loot modifier, 35 recipes, 39 advancements including recipe discovery, and six narrow mixins. No custom packet channel, global entity scan, custom menu, or mandatory external dependency exists.

Automated persistence coverage includes item-component serialization, combined enhanced/partial-dose state, mob-effect serialization and vanilla lifecycle use, persistent per-creature retaliation data, and merchant markers/offers through their vanilla persistence mechanisms. Actual reconnect, dropped-item transfer, dimension change, two-player synchronization, and full-world shutdown/reload remain manual release requirements rather than inferred passes.

## v0.9.1 Cure-all container conservation

Cure-all uses the existing contained-shapeless serializer already used by Diver's Tonic. Crafting consumes the honey bottle into the three-dose preparation, returns only the milk bucket, and returns one glass bottle only after the final successful Survival dose. Medicinal Wrap intentionally retains the ordinary honey-bottle remainder because its output does not incorporate a bottle; Recovery Feed likewise retains its milk-bucket remainder. No ingredient, yield, dose, balance, artwork, enhancement, or consumption rule changes in 0.9.1.

## v1.0.0 production release

Version 1.0.0 promotes the approved release-candidate implementation without changing gameplay mechanics, balance, recipes, loot probabilities, merchant trades, progression, or artwork. It retains Minecraft 1.21.1, NeoForge 21.1.267 compatibility, and Java 21. JEI remains optional, and the production mod has no mandatory dependency beyond NeoForge and Minecraft.

The public metadata uses the project name `Roots & Remedies`, mod ID `rootsandremedies`, and `All Rights Reserved` license. No approved author, homepage, issue tracker, source URL, or logo metadata existed in the project, so none is invented for this release. Final validation results and all unverified hands-on checks are recorded in `RELEASE_CHECKLIST.md`.
