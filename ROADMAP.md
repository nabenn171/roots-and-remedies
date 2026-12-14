# Roots & Remedies Roadmap

This is a living status document. Keep it synchronized with work that was actually completed and tests that were actually run.

## 0.0.1 — Project foundation

- [x] Initialize from the official NeoForge 1.21.1 ModDevGradle template.
- [x] Configure Minecraft 1.21.1 and NeoForge 21.1.267.
- [x] Configure a Java 21 toolchain.
- [x] Include the Gradle 9.2.1 wrapper.
- [x] Configure mod metadata for `rootsandremedies` version 0.0.1.
- [x] Establish package structure and main mod entry point.
- [x] Register an empty Roots & Remedies creative inventory tab using a vanilla icon.
- [x] Establish standard source, resource, generated-resource, and template directories.
- [x] Add foundational documentation.
- [x] Add a project `.gitignore` and use the existing local parent Git repository.
- [x] Successful `compileJava` and `build` validation on 2026-11-25.
- [x] Development client startup validation on 2026-11-25; Minecraft initialized rendering/audio and loaded the mod without a crash before the validation run was intentionally stopped.
- [x] Confirm no functional preparation items were implemented.
- [x] Confirm no final textures or artwork were generated.

## 0.0.2 — Proof of concept

- [x] Reusable preparation framework.
- [x] Custom persistent, network-synchronized dose data component.
- [x] Three-dose lifecycle, including creative-mode preservation and a glass bottle after the final survival dose.
- [x] Dose-dependent item models and client predicate.
- [x] Localized, dose-dependent tooltips.
- [x] Start- and finish-time application validation.
- [x] Cure-all as the first and only functional preparation.
- [x] Standard shapeless crafting recipe, recipe advancement, and vanilla container returns.
- [x] Recipe and advancement data loading on the development server.
- [ ] Manual recipe-book visibility and crafting-grid container-return validation.
- [ ] Optional JEI validation; JEI is not installed and no integration plugin is included.

## 0.0.3 — Multi-dose consumption correction

- [x] Record the gameplay report that Cure-all applied its treatment but continued to display 3/3 uses.
- [x] Trace Minecraft 1.21.1 completed-use handling and identify the shared-framework cause: partial uses mutated and returned the same active `ItemStack`, while `LivingEntity.completeUsingItem` only replaces the held slot when `finishUsingItem` returns a different stack reference.
- [x] Correct partial-dose consumption in the shared multi-dose framework by copying the active stack, updating the copy's dose component, and returning it through the held-slot replacement and synchronization path.
- [x] Preserve final-dose replacement with exactly one vanilla glass bottle.
- [x] Preserve creative, invalid, and interrupted application behavior.
- [x] Preserve Cure-all's milk-equivalent cleansing and exact 2 HP healing.
- [x] Run a temporary dedicated NeoForge GameTest covering the complete dose sequence, main hand, offhand, creative, invalid, interrupted, cleansing, healing, model-state reading, and component serialization.
- [x] Install the project owner's finalized Cure-all textures without modifying their 16×16 PNG data.
- [x] Replace all three temporary vanilla model textures with the final full, two-dose, and one-dose Cure-all artwork.
- [x] Install the project owner's revised HUD-fitting Cure-all textures byte-for-byte on 2026-11-27 without changing model selection or gameplay logic.
- [ ] Manually verify a real networked player's tooltip and visible model transitions after each use.
- [ ] Manually verify partial-dose persistence through a full world save, exit, and reload using a real player inventory.

## 0.0.4 — Medicinal Wrap and Wound Dressing

- [x] Add a reusable stackable single-use preparation framework with replacement-stack synchronization.
- [x] Add one hidden, server-authoritative healing-treatment effect shared by both items.
- [x] Reject repeated or mixed healing treatments while either schedule is active.
- [x] Implement Medicinal Wrap: 20-tick application, six 1 HP pulses over 40 ticks, and a three-point saturation-first reserve cost.
- [x] Implement Wound Dressing: 40-tick application and four 1 HP pulses at 50-tick intervals over 200 ticks.
- [x] Use the vanilla `BRUSH` application animation for clear hold-to-apply feedback and a subtle vanilla wool-placement completion sound.
- [x] Register both stack-16 items and add them to the Roots & Remedies creative tab.
- [x] Add localized names and tooltips, generated item models, shapeless recipes yielding two, and ingredient-based recipe advancements.
- [x] Install both owner-supplied 16×16 transparent textures byte-for-byte.
- [x] Preserve the Cure-all implementation and validate its cleansing, healing, dose transitions, and final bottle return in the milestone GameTest.
- [x] Run a temporary dedicated GameTest and remove its fixture before producing the production JAR.
- [ ] Manually validate item rendering and completed application in inventory, main hand, offhand, and dropped-item contexts.
- [ ] Manually validate recipe-book presentation, crafting remainders, real-player interruption timing, natural regeneration coexistence, death cleanup, and multiplayer synchronization.
- [ ] Validate optional JEI presentation when JEI is available; no JEI dependency or plugin is included.

Fractional-cost policy: Medicinal Wrap exhausts saturation first. If fractional saturation leaves a fractional remainder, the remaining integer hunger charge rounds up to avoid undercharging; ordinary integral reserve states lose exactly three combined points.

### 0.0.4 validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Java 21 clean compile and release build | Passed | `clean compileJava build` completed successfully and produced `rootsandremedies-0.0.4.jar`. |
| Dedicated GameTest | Passed | Verified stack limits, duration values, single-use replacement, resource checks and costs, interruption and invalid-use preservation, Creative preservation, mutual exclusion, exact healing schedules, offhand replacement, and Cure-all regression behavior. |
| Development client startup | Passed | Version 0.0.4 loaded, resources and texture atlases initialized, and no Roots & Remedies model, texture, or client-loading errors were logged. |
| Dedicated server startup | Passed | Version 0.0.4 loaded 1,294 recipes and 1,403 advancements and reached the ready state. |
| Resource and release-JAR audit | Passed | Models, recipes, advancements, localization, and exact source artwork were checked; no test fixture is included in the production source set. |
| Manual gameplay and visual validation | Pending | Confirm real-player use timing, HUD and inventory rendering, save and reload, damage interactions, crafting remainders, and both hands in a normal world. |
| JEI presentation | Pending | JEI is not installed in the validated development environment. |

### Reported use-start regression

- [x] Record the Survival testing report that neither healing preparation began its right-click animation.
- [x] Identify the shared cause: `PreparationItem.use` gated `startUsingItem` behind client-side gameplay validation, allowing transient client state to suppress the entire use lifecycle.
- [x] Make use presentation client-responsive while retaining server-authoritative validation both when use begins and when it completes.
- [x] Rebuild successfully with Java 21 and validate client startup plus a low-health Survival test setup.
- [ ] Manually confirm Medicinal Wrap and Wound Dressing now begin and complete their right-click animations in Survival mode.

### Application-feedback refinement

- [x] Replace the subtle static blocking pose with Minecraft's built-in brush animation for Medicinal Wrap and Wound Dressing.
- [x] Preserve application durations, server validation, healing schedules, metabolic cost, consumption, and completion sound.
- [ ] Manually confirm the repeated brush motion reads clearly for both the one-second and two-second applications.

## 0.0.5 — Herbal Antidote

- [x] Register a non-stackable, three-dose Herbal Antidote using the shared dose component and corrected replacement-stack lifecycle.
- [x] Apply a visible 2,400-tick custom protective effect after a completed 32-tick drink.
- [x] Add tag-based persistent-remedy exclusivity and same-remedy duration refresh at amplifier zero.
- [x] Preserve existing Poison when Herbal Antidote is consumed.
- [x] Prevent only new Poison whose NeoForge effect-source entity is a vanilla `Bee` or `CaveSpider` (including subclasses).
- [x] Preserve direct sting/bite damage and unrelated Poison, Wither, vanilla effects, and healing treatments.
- [x] Confirm NeoForge's `MobEffectEvent.Applicable` supplies the source passed by vanilla bee and cave-spider attacks; no mixin or last-attacker inference is required.
- [x] Confirm milk and Cure-all remove the remedy through ordinary milk-curable effect semantics.
- [x] Add the shapeless spider-eye, dandelion, charcoal, and glass-bottle recipe plus spider-eye unlock advancement.
- [x] Register creative-tab entry, localized tooltip/effect text, and the shared dose model predicate.
- [x] Install all three owner-supplied 16×16 item textures byte-for-byte.
- [x] Add and document an unchanged vanilla Poison icon as the temporary 18×18 effect icon.
- [x] Update the development version to 0.0.5.
- [x] Run a focused temporary GameTest and remove its production-source fixture afterward.
- [ ] Manually validate real AI-driven bee and cave-spider attacks on Normal/Hard difficulty.
- [ ] Manually validate splash, lingering, tipped-arrow, food, command, and witch Poison paths.
- [ ] Manually validate real-player main/offhand use, interruption, Creative use, save/reload, death cleanup, expiry, and synchronized dose/model transitions.
- [ ] Replace the temporary status-effect icon when final artwork is supplied.
- [ ] Validate rendered artwork and optional JEI presentation.

### 0.0.5 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTest | Passed | One required test passed. It covered 3→2→1→glass, Creative preservation, dose serialization, 32-tick use duration, predicate values, 2,400-tick effect application/refresh, existing-Poison preservation, milk/Cure-all removal, vanilla/healing-effect coexistence, unrelated-source Poison, Wither, and protected/unprotected bee and cave-spider attack methods. |
| Venom attack-path scope | Passed with limitation | Tests invoked the real vanilla bee and cave-spider `doHurtTarget` methods and confirmed direct damage; they did not exercise mob AI navigation or attack-goal selection. |
| Recipe and advancement loading | Passed | The GameTest server loaded 1,295 recipes and 1,404 advancements. |
| Production client startup | Passed | Version 0.0.5 loaded the mod resource pack and texture atlases without matching Roots & Remedies model, texture, or load errors. This does not claim rendered-artwork gameplay validation. |
| Production dedicated-server startup | Passed | Version 0.0.5 loaded 1,295 recipes and 1,404 advancements and reached the ready state without client-only class-loading errors. |
| Production release-JAR audit | Passed | Verified 14 required Herbal Antidote classes/resources, version 0.0.5 metadata, exact packaged item-texture hashes, and absence of GameTest code/fixtures. |
| Manual gameplay, rendering, synchronization, and JEI | Pending | Not claimed as automated validation. |

## 0.0.6 — Shepherd's Salve

- [x] Register a single-use Shepherd's Salve with maximum stack size 16.
- [x] Add a reusable entity-targeted preparation base with server-authoritative treatment and container handling.
- [x] Use a narrowly scoped pre-entity-interaction event so valid treatment preempts unrelated animal behavior while invalid treatment preserves vanilla interaction.
- [x] Add the data-driven `rootsandremedies:healable_animals` entity-type tag with all 17 approved vanilla animals.
- [x] Heal eligible injured targets by exactly 50% of their actual maximum health, capped at maximum health.
- [x] Consume exactly one salve and return exactly one glass bottle in Survival; replace the last held salve, insert after use from a larger stack, or drop when inventory is full.
- [x] Preserve salves and generate no bottle in Creative mode.
- [x] Add restrained vanilla wax particles and a vanilla honey-block sound on successful treatment.
- [x] Add the shapeless oxeye-daisy, wheat, honeycomb, and glass-bottle recipe plus honeycomb unlock advancement.
- [x] Register creative-tab entry, localized animal-specific tooltip, conventional item model, and owner-supplied final artwork.
- [x] Update the development version to 0.0.6 and the authoritative design specification.
- [x] Run a focused temporary GameTest and remove its production-source fixture afterward.
- [ ] Manually validate rendered artwork, tooltip presentation, hand feedback, sound, and particles with a real client.
- [ ] Manually exercise every tagged adult and baby animal, including other players' companions, on a multiplayer dedicated server.
- [ ] Manually confirm breeding, taming, growth, ownership, mounting, and other entity-specific interactions remain unchanged.
- [ ] Manually validate recipe-book and optional JEI presentation.

### 0.0.6 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTest | Passed | One required test passed. It exercised the real `Player.interactOn` path; stack size 16; exact 50%-maximum-health healing and cap; no player healing; main/offhand use; Survival last-item replacement, larger-stack insertion, and full-inventory drop; Creative preservation; healthy/ineligible/air rejection; no duplicate healing or bottles; and tag inclusion/exclusion. |
| Animal interaction priority | Passed with focused coverage | A valid owned-wolf treatment preempted its sit toggle, while a full-health invalid treatment preserved that vanilla sit interaction. Other entity-specific interactions remain for manual validation. |
| Entity tag loading | Passed | The test confirmed wolf and axolotl inclusion and player, villager, and zombie exclusion through the loaded tag. The resource contains all 17 approved vanilla entity types. |
| Recipe, advancement, and resource loading | Passed | The production dedicated server loaded 1,296 recipes and 1,405 advancements, one more of each than 0.0.5. All 22 project JSON resources also parsed successfully. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.6.jar`. |
| Production client startup | Passed | Version 0.0.6 loaded the Roots & Remedies resource pack and texture atlases without matching model, texture, parse, or class-loading errors. The run was intentionally stopped after startup validation. |
| Production dedicated-server startup | Passed | Version 0.0.6 loaded 1,296 recipes and 1,405 advancements and reached the ready state without client-only class-loading errors. The run was intentionally stopped. |
| Production release-JAR audit | Passed | Verified all 10 required Shepherd's Salve classes/resources, version 0.0.6 metadata, the exact packaged texture source, and absence of GameTest code. |
| Existing-preparation regression | Passed for compilation/startup; gameplay pending | Existing preparation source, recipes, textures, animations, and balance were not changed. The full gameplay regression remains part of the future master checklist. |
| Manual gameplay and rendering | Pending | Not claimed as automated validation. |

## 0.0.7 — Environmental Salves

- [x] Convert Movement Salve, Ember Salve, and Frost Salve from the original three-dose plan to single-use preparations stackable to 16.
- [x] Add a shared one-second brush-application item base with persistent-remedy application and reusable glass-bottle return.
- [x] Register all three effects in the existing exclusive persistent-remedy tag and preserve vanilla/healing-effect independence.
- [x] Implement Movement Salve against the actual cobweb, sweet-berry, honey, and slime slowdown paths; document that vanilla mud has no slowdown.
- [x] Implement Ember Salve through vanilla's `generic.burning_time` attribute so new or renewed ignition lasts 25% as long without per-tick timer scaling.
- [x] Implement Frost Salve by clearing and suppressing the vanilla frozen-tick counter without changing powder-snow collision or sinking.
- [x] Add standard shapeless recipes and ingredient-triggered advancements.
- [x] Register creative-tab entries, localized names/tooltips, conventional item models, and visible effects.
- [x] Install the three owner-supplied 16×16 item textures byte-for-byte.
- [x] Add and document unchanged vanilla temporary effect icons.
- [x] Update the development version to 0.0.7 and the authoritative gameplay specification.
- [x] Run a focused temporary GameTest and remove its production-source fixture afterward.
- [ ] Manually compare treated and untreated movement through cobwebs, berry bushes, across honey, and across slime.
- [ ] Manually verify berry damage, slime bouncing, honey sliding, soul sand/Soul Speed, Slowness, water, and powder-snow behavior.
- [ ] Manually test fire, lava, magma blocks, fire attacks, repeated ignition, continuous exposure, and post-expiration Ember behavior.
- [ ] Manually test powder-snow freezing, sinking, leather boots, freezing resumption, and unrelated damage with Frost Salve.
- [ ] Manually validate real-player animation, both hands, interruption, inventory synchronization, effect HUD, artwork, recipe book, JEI, and multiplayer.

### 0.0.7 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTest | Passed | One required test passed. It covered stack size, 20-tick brush use, last/larger/full-inventory bottle paths, Creative preservation, interruption, durations, refresh/exclusivity, vanilla and healing-effect coexistence, milk cures, serialization, cobweb and slime reduction math, Ember ignition timing/direct fire damage, and Frost counter clearing/unrelated damage. |
| Existing-preparation regression | Passed with focused coverage | Cure-all cleansing/healing/dose use, Herbal Antidote application/dose use, Medicinal Wrap consumption/healing effect, both existing brush animations, and Shepherd's Salve healing/container return passed. Full manual regression remains pending. |
| Movement compatibility | Passed with limitations | Real mixin paths for cobweb and slime were exercised. Honey, sweet-berry damage, bounce/slide behavior, and excluded movement systems still require real-world manual comparison. Mud source inspection confirmed no vanilla slowdown exists. |
| Ember compatibility | Passed with limitations | A 160-tick ignition became 40 ticks, renewed ignition did not repeatedly shrink the live timer, and direct fire damage remained effective. Continuous exposure and all ignition sources remain manual. |
| Frost compatibility | Passed with limitations | Existing and simulated accumulated frozen ticks were cleared while unrelated damage remained effective. Full powder-snow collision, sinking, damage, and expiry behavior remain manual. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.7.jar` after the temporary GameTest fixture was removed. |
| Production client startup | Passed | Version 0.0.7 loaded both Movement Salve mixins, mod resources, item/effect textures, and texture atlases without matching Roots & Remedies errors. The run was intentionally stopped after startup validation. |
| Production dedicated-server startup | Passed | Both mixins applied and the server loaded 1,299 recipes and 1,408 advancements before reaching the ready state without client-only loading errors. |
| Production release-JAR audit | Passed | Verified 27 required classes/resources, 0.0.7 metadata and mixin declaration, all exact packaged owner-art hashes, all unchanged vanilla temporary-icon hashes, and absence of GameTest code. All 32 resource JSON files parsed successfully. |
| Manual gameplay, rendering, multiplayer, and JEI | Pending | Not claimed as automated validation. |

## 0.0.8 — Recovery Feed

- [x] Register Recovery Feed as a single-use item with maximum stack size 16.
- [x] Reuse `EntityTargetedPreparationItem`, the pre-entity-interaction event, and `rootsandremedies:healable_animals` without changing the eligible entity list.
- [x] Classify active effects through Minecraft's registered `MobEffectCategory.HARMFUL` category instead of a hardcoded effect list.
- [x] Copy harmful effect holders before removal and use `LivingEntity.removeEffect` so NeoForge's cancellable removal event remains authoritative.
- [x] Preserve beneficial and neutral effects, target health, player hunger, animal age, and unrelated animal state.
- [x] Consume exactly one feed only after at least one harmful effect is actually removed; preserve the stack in Creative and return no container.
- [x] Extend the shared entity-targeted lifecycle so a server-side treatment failure leaves the interaction uncanceled and unconsumed.
- [x] Add subtle vanilla eating sound and happy-villager particle feedback without breeding-heart particles.
- [x] Add the shapeless wheat, milk-bucket, and allium recipe with output count two and an allium discovery advancement.
- [x] Register creative-tab placement, localized name/tooltips, and a conventional generated item model.
- [x] Install the owner-supplied 16×16 ARGB texture byte-for-byte and document it as final artwork.
- [x] Update the development version to 0.0.8 and document the animal-treatment extension.
- [x] Retain a focused development GameTest while excluding the GameTest package from the production JAR.
- [ ] Manually validate real-player main/offhand interaction, rendered artwork, tooltip, sound, and particles.
- [ ] Manually exercise all tagged adults and babies, tamed and untamed animals, and another player's companions on a multiplayer dedicated server.
- [ ] Manually confirm breeding, taming, sitting, mounting, ownership, and other entity-specific interactions remain unchanged.
- [ ] Manually validate recipe-book discovery, live crafting-grid bucket return, and optional JEI presentation.
- [ ] Validate compatible modded animals, harmful effects, and effect-removal protections in a representative modpack.

### 0.0.8 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTest | Passed | One required test passed on 2026-11-30. It covered stack size, full-health treatment, simultaneous Poison/Wither/Slowness removal, Regeneration/Speed/Glowing preservation, no health change, exact Survival consumption, no bottle or bucket, invalid repeat rejection, offhand use, baby growth preservation, Creative preservation, villager exclusion, cancellation of Poison removal without consumption, and a Shepherd's Salve healing/container regression. |
| Recipe and advancement loading | Passed with manual remainder pending | The GameTest and production server loaded 1,300 recipes and 1,409 advancements. The recipe JSON has wheat, milk bucket, and allium with output count two; the test confirmed vanilla milk-bucket remainder is a bucket. Live crafting-grid and recipe-book presentation remain manual. |
| Shared interaction regression | Passed with focused coverage | The retained test exercised the real `Player.interactOn` event path in both hands and verified that server-side treatment failure does not consume and falls through to ordinary interaction. The 0.0.6 owned-wolf regression remains the existing coverage for sit-toggle priority; a full real-player animal matrix remains manual. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.8.jar`. |
| Production client startup | Passed | Version 0.0.8 loaded mod resources, client setup, sound, and texture atlases without matching Roots & Remedies model, texture, or class-loading errors; the run was intentionally stopped after startup validation. |
| Production dedicated-server startup | Passed | Version 0.0.8 loaded 1,300 recipes and 1,409 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Production release-JAR and artwork audit | Passed | All required Recovery Feed classes/resources and 0.0.8 metadata are present; all 35 resource JSON files parse, the development GameTest is absent, and source/project/JAR texture SHA-256 hashes match. |
| Manual gameplay, rendering, multiplayer, compatibility, and JEI | Pending | Not claimed as automated validation. |

## 0.0.9 — Carrion Balm

- [x] Register Carrion Balm as a nonstackable three-dose preparation using the shared multi-dose lifecycle.
- [x] Apply Carrion Balm over 20 ticks with the brush animation and a 2,400-tick persistent protective effect.
- [x] Reduce initial detection range by 60% only when a tagged undead attacker evaluates a protected player through vanilla ranged target conditions.
- [x] Preserve existing targets, ordinary retaliation, visibility and invisibility scaling, and detection of untreated players.
- [x] Define default eligibility in `rootsandremedies:carrion_balm_affected`, including zombies, husks, drowned, zombie villagers, skeletons, strays, bogged, and wither skeletons.
- [x] Exclude the Wither, phantoms, and zombified piglins from the default tag.
- [x] Add persistent-remedy exclusivity, milk removal, refresh behavior, and the standard three-dose Survival/Creative/container rules.
- [x] Add the rotten-flesh, leather, amethyst-shard, honeycomb, and glass-bottle shapeless recipe plus rotten-flesh recipe discovery.
- [x] Register creative-tab placement, localization, dose tooltip, duration and limitation tooltips, and dose-based model predicates.
- [x] Install all three owner-supplied 16×16 item textures byte-for-byte and document the temporary vanilla Invisibility effect icon.
- [x] Update the development version to 0.0.9 and the authoritative gameplay specification.
- [x] Retain focused development GameTests while excluding the GameTest package from the production JAR.
- [ ] Manually validate real undead AI acquisition at the inside/outside boundaries, line of sight, invisibility, sneaking, armor visibility, and difficult terrain.
- [ ] Manually validate already-engaged targets, direct retaliation, ally alerting, expiry, milk/Cure-all removal, death, logout, and world reload.
- [ ] Manually validate multiplayer player-specific targeting with protected and untreated players present together on a dedicated server.
- [ ] Manually validate rendered dose models, tooltip transitions, status icon, sound, recipe-book discovery, crafting remainder, and optional JEI presentation.
- [ ] Validate AI-mod compatibility and opt-in tagged modded undead in a representative modpack.

### 0.0.9 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTests | Passed | Two required tests passed on 2026-11-30. Carrion coverage included 3→2→1→glass, partial-stack replacement, interruption, offhand use, Creative preservation, exact duration and refresh, exclusivity, milk removal, model states, tag boundaries, reduced protected-player acquisition, unchanged untreated/excluded acquisition, retained existing targets, and retaliation. The retained Recovery Feed/Shepherd regression also passed. |
| Targeting investigation | Passed with manual AI validation pending | Vanilla 1.21.1 source confirmed initial nearest-target acquisition uses ranged `TargetingConditions`, target continuation uses the ordinary follow distance, and retaliation uses range-less conditions. The mixin changes only the visibility-adjusted range operand for tagged attackers evaluating a protected player; it does not mutate attributes, targets, or global state. Real navigation and multiplayer behavior remain manual. |
| Recipe and resource loading | Passed | The GameTest and production server loaded 1,301 recipes and 1,410 advancements. All 41 project JSON resources parsed successfully. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.9.jar`. |
| Production client startup | Passed | Version 0.0.9 loaded the targeting mixin, mod resources, client setup, sound, and item/effect texture atlases without matching Roots & Remedies model, texture, mixin, or class-loading errors; the run was intentionally stopped after startup validation. |
| Production dedicated-server startup | Passed | Version 0.0.9 loaded the targeting mixin, 1,301 recipes, and 1,410 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Production release-JAR and artwork audit | Passed | All 15 required Carrion Balm classes/resources and 0.0.9 metadata are present, all 41 resource JSON files parse, no GameTest class is packaged, and source/project/JAR hashes match for all three owner-supplied item textures. |
| Manual gameplay, rendering, multiplayer, compatibility, and JEI | Pending | Not claimed as automated validation. |

## 0.0.10 — Creeper Musk

- [x] Register Creeper Musk as a nonstackable three-dose preparation using the shared multi-dose lifecycle.
- [x] Apply Creeper Musk over 20 ticks with the brush animation and a 2,400-tick persistent protective effect.
- [x] Double a creeper's configured natural fuse only when the fuse begins against a protected target player.
- [x] Lock the policy for the active fuse sequence, clearing it only after full cancellation; target changes and effect expiry do not reset or abruptly shorten an active fuse.
- [x] Preserve ordinary fresh manual ignition, detection, pursuit, cancellation, explosion behavior, charged state, movement, and unrelated mobs.
- [x] Synchronize the locked fuse policy through vanilla entity data and use the same effective duration for server explosion timing and client swelling presentation without custom networking.
- [x] Add persistent-remedy exclusivity, milk removal, refresh behavior, and standard three-dose Survival/Creative/container rules.
- [x] Add the gunpowder, brown-mushroom, ink-sac, and glass-bottle shapeless recipe plus gunpowder recipe discovery.
- [x] Register creative-tab placement, localization, dose tooltip, duration tooltip, and dose-based model predicates.
- [x] Install all three owner-supplied 16×16 item textures byte-for-byte and document the temporary vanilla Bad Omen effect icon.
- [x] Update development version 0.0.10 and document the investigated fuse and multiplayer transition policy.
- [x] Retain focused development GameTests while excluding the GameTest package from the production JAR.
- [ ] Manually validate natural pursuit and ignition against protected and untreated players in open terrain and around obstacles.
- [ ] Manually time ordinary, protected, charged, cancelled, and flint-and-steel fuses and confirm explosion damage, radius, block destruction, and `mobGriefing` remain vanilla.
- [ ] Manually validate live target changes, effect expiry/removal, two-player targeting, logout/death, and repeated cancellation/reignition on a dedicated server.
- [ ] Manually inspect first- and third-person swelling/flashing synchronization from both server and remote-client perspectives.
- [ ] Manually validate dose models, tooltip transitions, status icon, sound, save/reload, recipe-book discovery, crafting, and optional JEI presentation.
- [ ] Validate compatibility with mods that alter `Creeper.tick`, `Creeper.getSwelling`, synchronized entity data, or fuse configuration.

### 0.0.10 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTests | Passed | All three required tests passed on 2026-11-30. Creeper Musk coverage included 3→2→1→glass, Creative and interrupted offhand preservation, 20-tick brush use, exact effect duration, exclusivity, milk removal, actual ordinary 30-tick and protected 60-tick explosions, swelling progress, ordinary manual ignition, cancellation and next-fuse reevaluation, target/effect transition locking, player specificity, charged-state/radius preservation, and multiplication of a configured 12-tick fuse to 24 ticks. Retained Carrion Balm and Recovery Feed/Shepherd tests also passed. |
| Vanilla and NeoForge investigation | Passed with manual multiplayer validation pending | Minecraft 1.21.1 source confirmed `SwellGoal` controls natural swell direction, `Creeper.tick` owns the single fuse counter and configured threshold, manual ignition is separately synchronized, and no NeoForge event exposes or replaces this progression with the required client presentation. The narrow mixin changes only effective threshold reads and adds one synchronized policy flag. |
| Recipe and resource loading | Passed | The GameTest and production server loaded 1,302 recipes and 1,411 advancements. All 46 project JSON resources parsed successfully. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.10.jar`. |
| Production client startup | Passed | Version 0.0.10 loaded `CreeperMixin`, mod resources, client setup, sound, and item/effect texture atlases without matching Roots & Remedies model, texture, mixin, or class-loading errors; the run was intentionally stopped after startup validation. |
| Production dedicated-server startup | Passed | Version 0.0.10 loaded `CreeperMixin`, 1,302 recipes, and 1,411 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Production release-JAR and artwork audit | Passed | All 15 required Creeper Musk classes/resources and 0.0.10 metadata are present, all 46 resource JSON files parse, no GameTest class is packaged, dose predicates map correctly, and source/project/JAR hashes match for all three owner item textures. |
| Manual gameplay, rendering, multiplayer, compatibility, and JEI | Pending | Not claimed as automated validation. |

## 0.0.11 — Feline Musk and Wolf Musk

- [x] Register both musks as nonstackable three-dose preparations using the shared multi-dose lifecycle.
- [x] Apply each musk over 20 ticks with the brush animation and a 2,400-tick persistent protective effect.
- [x] Add six-block, player-specific vanilla avoidance goals for creepers and tagged skeleton-type mobs without global scans or custom networking.
- [x] Preserve charged creepers, native cat/ocelot/wolf avoidance, ordinary targeting and combat, manual creeper ignition, and Creeper Musk behavior.
- [x] Add a persistent per-creature, per-player 300-tick retaliation exception for successful direct and player-attributable projectile damage.
- [x] Make Wolf Musk eligibility data-driven through `rootsandremedies:wolf_musk_affected`, defaulting to skeletons, strays, bogged, and wither skeletons.
- [x] Add persistent-remedy exclusivity, milk removal, refresh behavior, and standard Survival/Creative/container rules.
- [x] Add the two approved shapeless recipes and recipe-book discovery advancements.
- [x] Register creative-tab placement, localization, dose and duration tooltips, and dose-based model predicates.
- [x] Install all six owner-supplied 16×16 item textures byte-for-byte and document both temporary vanilla effect icons.
- [x] Update development version 0.0.11 and document the investigated goal-priority, retaliation, and multiplayer policy.
- [x] Retain focused development GameTests while excluding the GameTest package from the production JAR.
- [ ] Manually validate visible flee movement for ordinary and charged creepers and all four default skeleton variants in open terrain and around obstacles.
- [ ] Manually validate competition with native cat, ocelot, and wolf avoidance plus creeper swelling/manual ignition and skeleton ranged/melee attacks.
- [ ] Manually validate direct/projectile retaliation timing, refresh, save/reload, multiple creatures, and multiple protected players on a dedicated server.
- [ ] Manually validate dose models, tooltip transitions, status icons, sound, save/reload, recipe-book discovery, crafting, and optional JEI presentation.
- [ ] Validate compatibility with mods that replace goal selectors, navigation, creeper AI, skeleton AI, or use custom mobs tagged for Wolf Musk.

### 0.0.11 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTests | Passed | All four required tests passed on 2026-11-30. New coverage includes both 3→2→1→glass lifecycles, Creative/interrupted offhand preservation, 20-tick brush use, exact duration, milk removal, one-time goal registration, native avoidance retention, charged creepers, Wolf tag boundaries, actual path creation/navigation start for creepers and all four default skeleton variants, player/creature-specific retaliation, exact 300-tick refresh and expiry, cleanup, resumption, and player-fired projectile attribution. Retained Creeper Musk, Carrion Balm, and Recovery Feed/Shepherd tests also passed. |
| Vanilla AI and NeoForge event investigation | Passed with manual live-AI validation pending | Vanilla `AvoidEntityGoal` provides nearest-player selection, random away-position generation, navigation, and walk/sprint speeds. Server-only join events add one priority-3 goal per applicable mob; successful post-damage events record only actual player-attributable damage. Native goals at the same priority remain registered and retain insertion precedence. No mixin, custom packet, or repeated global scan was added. |
| Recipe and resource loading | Passed | The GameTest and production server loaded 1,304 recipes and 1,413 advancements. All 57 project JSON resources parse successfully. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.11.jar`. |
| Development client startup | Passed | Version 0.0.11 loaded mod resources, client setup, sound, and item/effect texture atlases without matching Roots & Remedies model, texture, or class-loading errors; the run was intentionally stopped after startup validation. |
| Dedicated-server startup | Passed | Version 0.0.11 loaded 1,304 recipes and 1,413 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Production release-JAR and artwork audit | Passed | Required classes and resources plus 0.0.11 metadata are present, all 57 JSON resources parse, no GameTest class is packaged, dose predicates map correctly, and source/project/JAR SHA-256 hashes match for all six owner item textures. |
| Manual gameplay, rendering, multiplayer, compatibility, and JEI | Pending | Not claimed as automated validation. |

## 0.0.12 — Hoglin Repellent and Silverfish Repellent

- [x] Register both repellents as nonstackable three-dose preparations using the shared multi-dose lifecycle.
- [x] Apply each repellent over 20 ticks with the brush animation and a 2,400-tick persistent protective effect.
- [x] Integrate Hoglin Repellent with the existing hoglin Brain `AVOID_TARGET` activity for adult and baby hoglins within seven blocks.
- [x] Preserve native warped-fungus memory, hoglin group behavior, movement, breeding, zombification, and exclusions for zoglins and piglins.
- [x] Reuse persistent per-creature, per-player 300-tick retaliation bookkeeping for successful direct and player-attributable projectile damage against hoglins.
- [x] Filter only ranged Silverfish initial player acquisition while preserving existing targets, range-less retaliation, ally alerts, spawning, infested-block behavior, and endermites.
- [x] Add persistent-remedy exclusivity, milk removal, refresh behavior, and standard Survival/Creative/container rules.
- [x] Add both approved shapeless recipes and recipe-book discovery advancements.
- [x] Register creative-tab placement, localization, dose and duration tooltips, and dose-based model predicates.
- [x] Install all six owner-supplied 16×16 item textures byte-for-byte and document both temporary vanilla effect icons.
- [x] Update development version 0.0.12 and document Brain, targeting, retaliation, and multiplayer behavior.
- [x] Retain focused development GameTests while excluding the GameTest package from the production JAR.
- [x] Complete implementation and registration of all fifteen approved base preparations.
- [ ] Manually validate visible adult/baby hoglin flee movement in open Nether terrain, around obstacles, and while native warped fungus is present.
- [ ] Manually validate hoglin attacks, group retaliation, breeding, zombification, multiple creatures, multiple players, projectiles, and exact 15-second resumption on a dedicated server.
- [ ] Manually validate Silverfish natural acquisition, ongoing combat, direct/projectile retaliation, ally alerts, spawners, infested-block emergence/merging, and endermite exclusion.
- [ ] Manually validate dose models, tooltip transitions, status icons, sound, save/reload, recipe-book discovery, crafting, and optional JEI presentation.
- [ ] Validate compatibility with mods that overwrite `HoglinAi.updateActivity`, change the AVOID activity/memories, or replace Silverfish ranged target acquisition.

### 0.0.12 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Focused NeoForge GameTests | Passed | All five required tests passed on 2026-11-30. New coverage includes both 3→2→1→glass lifecycles, Creative/interrupted offhand preservation, exact brush/duration behavior, exclusivity, refresh and milk removal; adult and baby Brain avoidance with an actual away walk target or navigation path; effect removal, native repellent-memory preservation, per-hoglin direct/projectile retaliation, refresh/expiry/resumption and other-hoglin isolation; Silverfish ranged initial-acquisition filtering, existing-target continuation, range-less retaliation, endermite exclusion and targeting restoration. Four retained tests cover Creeper Musk, Carrion Balm, Feline/Wolf Musk, Recovery Feed, Shepherd's Salve, and other established behavior. |
| Minecraft AI investigation | Passed with manual live-group validation pending | Minecraft 1.21.1 `HoglinAi` uses `NEAREST_REPELLENT` for warped fungus and a separate `AVOID_TARGET` activity for retreat movement; its adult stop predicate is piglin-group-specific. Silverfish use a ranged `NearestAttackableTargetGoal` for natural player acquisition, a range-less `HurtByTargetGoal` for retaliation/alerts, and direct target continuation. The implementation hooks only those distinct decision points. |
| Recipe and resource loading | Passed | The GameTest and production server loaded 1,306 recipes and 1,415 advancements. All 67 project JSON resources parse successfully. |
| Java 21 clean build | Passed | `clean build` completed with Eclipse Temurin 21.0.13 and generated `rootsandremedies-0.0.12.jar`. |
| Development client startup | Passed | Version 0.0.12 applied the new and existing mixins, loaded mod resources, client setup, sound, and item/effect texture atlases without matching Roots & Remedies model, texture, mixin, or class-loading errors; the run was intentionally stopped after startup validation. |
| Dedicated-server startup | Passed | Version 0.0.12 loaded 1,306 recipes and 1,415 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Production release-JAR and artwork audit | Passed | Required classes/resources and 0.0.12 metadata are present, all 67 JSON resources parse, no GameTest class is packaged, both dose predicates map correctly, and source/project/JAR SHA-256 hashes match for all six owner item textures. |
| Manual gameplay, rendering, multiplayer, compatibility, and JEI | Pending | Native Silverfish ally-alert code was source-verified as direct target assignment outside the new filter, but live multi-silverfish alerting remains part of manual gameplay validation. |

## 0.1.0 — Base content balancing

- [x] Preserve the complete 0.0.12 working build in local Git checkpoint `e0b3c4f` before balancing changes.
- [x] Set the ten finalized per-application protective durations: Herbal Antidote 900 ticks; Movement Salve 2,400; Ember Salve 1,800; Frost Salve 3,000; Carrion Balm 900; Creeper Musk 900; Feline Musk 600; Wolf Musk 600; Hoglin Repellent 900; Silverfish Repellent 1,200.
- [x] Keep every crafted preparation at or below 180 seconds of total potential protection.
- [x] Update all ten duration tooltips to match the runtime values.
- [x] Update Feline Musk, Carrion Balm, Movement Salve, Ember Salve, Frost Salve, and Shepherd's Salve to their finalized shapeless recipes, with Feline Musk recipe discovery triggered by raw cod.
- [x] Extend the shared multi-dose framework with preparation-selected empty containers while retaining glass bottles as the default; Carrion Balm now returns a bowl after only its final dose.
- [x] Return bowls from successful Survival applications of Movement Salve, Ember Salve, Frost Salve, and Shepherd's Salve; preserve Creative, invalid, interrupted, hand, stack, full-inventory, and server-authoritative behavior in the shared container paths.
- [x] Preserve Minecraft 1.21.1, NeoForge 21.1.267, all artwork, item models, dose predicates, potency, dose counts, application times, animations, exclusivity, and retaliation rules.
- [x] Update the development version and current documentation to 0.1.0.
- [ ] Complete the manual master gameplay checks listed below before publication.

### 0.1.0 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Local Git checkpoint | Passed | Commit `e0b3c4f` preserves the complete working 0.0.12 project without staging unrelated sibling workspace files. |
| Java 21 compilation | Passed | `compileJava` completed with Eclipse Temurin 21.0.13. |
| NeoForge GameTests | Passed | All 6 required tests passed on 2026-12-01. Coverage includes all ten exact durations; 3→2→1 multi-dose transitions and partial-dose item serialization; Carrion's final bowl; bottled final-dose glass returns; salve bowls; Creative/interrupted/invalid/offhand behavior; effect refresh/exclusivity/milk removal; healing, cleansing, targeting, avoidance, retaliation, and creeper fuse regressions. |
| Recipe, tooltip, and resource audit | Passed | All 67 source JSON files parse. The six finalized shapeless recipes each yield one item, Feline discovery uses raw cod, and tooltip strings match the approved durations. Multi-dose outputs retain the registered three-dose default. |
| Artwork/model preservation | Passed | No texture or model differs from checkpoint `e0b3c4f`; all 41 packaged PNG hashes match their source files. |
| Java 21 clean build | Passed | `clean build` generated `rootsandremedies-0.1.0.jar`. The JAR reports version 0.1.0, contains the updated data/assets, and excludes GameTest classes. |
| Development client startup | Passed | Version 0.1.0 loaded mod resources, client setup, sound, and texture atlases without matching Roots & Remedies model, texture, mixin, or class-loading errors; the run was intentionally stopped after startup validation. |
| Dedicated-server startup | Passed | Version 0.1.0 loaded 1,306 recipes and 1,415 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped after startup validation. |
| Manual gameplay and multiplayer | Pending | Automated validation is not a claim of visible HUD/tooltips, hands-on crafting, inventory edge cases, save/reload, or live multiplayer behavior. |

### 0.1.0 outstanding master gameplay checks

- [ ] Craft each of the six changed recipes in Survival and verify each output starts in the correct full state; confirm Feline Musk unlocks from acquiring raw cod.
- [ ] Apply every protective preparation and compare the visible tooltip/status duration with the approved value; reapply the same remedy and replace it with a different remedy.
- [ ] Verify Movement, Ember, Frost, and Shepherd's Salves return exactly one bowl from the last item, from a larger stack, in both hands, and with a full inventory (one recoverable dropped bowl, no duplication or loss).
- [ ] Verify Carrion Balm transitions 3→2→1→bowl, never returns a bowl early, persists partial doses through save/reload, and works from both hands.
- [ ] Verify Cure-all, Herbal Antidote, Creeper Musk, Feline Musk, Wolf Musk, Hoglin Repellent, and Silverfish Repellent still end in exactly one glass bottle.
- [ ] Repeat container, duration, invalid/interrupted-use, save/reload, and effect behavior checks on a dedicated server with two players and ordinary latency.
- [ ] Run the final cross-mod compatibility, recipe-viewer, resource-pack, and publication checklist; do not publish until it passes.

## 0.1.1 — Exploration and fishing preparations

- [x] Preserve the completed 0.1.0 build in local Git checkpoint `02c857d` without staging unrelated workspace files.
- [x] Add Diver's Tonic and Angler's Bait as stack-to-16, single-use persistent remedies using the shared application, exclusivity, refresh, milk/Cure-all removal, Creative, interruption, and container infrastructure.
- [x] Implement Diver's Tonic as a 32-tick drink with a 1,800-tick effect and final glass-bottle return.
- [x] Use NeoForge `LivingBreatheEvent` after vanilla Respiration/Oxygen Bonus calculation; alternate only positive-air consumption opportunities and leave refill, maximum air, depleted-air drowning cadence, damage, and HUD behavior unchanged.
- [x] Implement Angler's Bait as a 20-tick brush application with a 1,800-tick effect and no returned container.
- [x] Add a narrow `FishingHook.catchingFish` head/tail mixin that reduces a newly initialized owner-specific positive wait by 25% after Lure subtraction and never rescales an existing wait.
- [x] Preserve fish approach, bite timing, rain/sky modifiers, open-water checks, rod durability, Luck of the Sea, loot, experience, and catch count.
- [x] Add the two approved recipes and discovery advancements. Diver's Tonic uses a crafting-type shapeless serializer that suppresses only the incorporated honey bottle's normal glass-bottle remainder.
- [x] Install both owner-supplied 16×16 item textures byte-for-byte and document temporary vanilla status-effect icons.
- [x] Register both items/effects, creative-tab entries, localization, tooltips, conventional models, and persistent-remedy tag entries.
- [x] Update development version and current documentation to 0.1.1 while preserving the previous fifteen preparations.
- [ ] Complete the manual master gameplay checks below before comprehensive release validation.

### 0.1.1 automated validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Local Git checkpoint | Passed | Commit `02c857d` preserves the completed v0.1.0 balancing build. |
| Java 21 compilation | Passed | `compileJava` completed with Eclipse Temurin 21.0.13 against Minecraft 1.21.1 and NeoForge 21.1.267. |
| NeoForge GameTests | Passed | All 7 required tests passed on 2026-12-01. New coverage verifies durations, stack limits, animations, containers, Creative/interruption/offhand behavior, exclusivity/refresh, milk and Cure-all removal, exact 50-of-100 eligible air consumption, no oxygen refill, ordinary depleted-air and surfacing parameters, pure fishing math, live `FishingHook` initialization with and without Lure, both recipes/yields, and no honey-bottle crafting remainder. Six retained tests cover the previous fifteen preparations. |
| Resource, artwork, build, and runtime audit | Passed | Java 21 `clean build` generated `rootsandremedies-0.1.1.jar`; the development client loaded the mod resource pack and all texture atlases without matching model, texture, mixin, or client-loading errors; the dedicated server loaded 1,308 recipes and 1,417 advancements and reached `Done`; all 73 packaged JSON files parse; required classes/data/assets and 0.1.1 metadata are present; no GameTest class is packaged; and the supplied/project/JAR item-texture hashes match byte-for-byte. Both startup runs were intentionally stopped after validation. |
| Manual underwater/fishing gameplay | Pending | Controlled event and live timer-initialization tests are not a substitute for a timed player dive, visible bubble HUD, natural fishing sequence, multiplayer, or recipe-book UI checks. |

### 0.1.1 outstanding master gameplay checks

- [ ] Time an unenchanted submerged player with and without Diver's Tonic; confirm approximately doubled positive-air duration, normal depletion to zero, ordinary drowning damage/cadence, and ordinary surfacing recovery.
- [ ] Repeat Diver's Tonic checks with Respiration I–III, Water Breathing, Conduit Power, turtle shell, bubble columns, air pockets, Creative mode, effect expiry, and application while partially depleted.
- [ ] Fish repeated natural cycles with and without Angler's Bait and with Lure I–III; verify shorter initial waits but unchanged approach/bite/reel timing, durability, catch count, loot distribution, open-water treasure restrictions, and post-expiry cycles.
- [ ] Verify both items in main/offhand, interrupted use, larger stacks, full inventory, tooltips, status icons, sounds, recipe-book discovery, JEI presentation if installed, save/reload, and two-player dedicated-server play.
- [ ] Replace both temporary status-effect icons when final owner artwork is supplied.

## 0.1.2 — Angler's Bait balancing adjustment

- [x] Increase Angler's Bait's reduction from 25% to 35%, retaining a positive rounded-up wait equal to 65% of the already-Lure-adjusted vanilla value.
- [x] Preserve its 1,800-tick duration, ingredients, output count, brush animation, artwork, consumption behavior, remedy lifecycle, and once-per-new-wait application guard.
- [x] Preserve vanilla rain/sky modifiers, approach timing, bite window, durability, Luck of the Sea, open-water checks, loot, experience, catch count, and reeling.
- [x] Update localization, the authoritative design specification, README, tests, and development version without modifying Diver's Tonic or another preparation.

### 0.1.2 validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Controlled calculation and live FishingHook comparisons | Passed | The actual private `FishingHook.catchingFish` initialization path produced identical-seed untreated→treated comparisons of 449→292 with no Lure, 336→219 with Lure I, 321→209 with Lure II, and 52→34 with Lure III. Every treated value is the rounded-up 65% result. A second invocation advanced only by vanilla per-tick logic, and a forced nonpositive vanilla value remained unchanged. |
| NeoForge regression tests | Passed | All 7 required tests passed on 2026-12-01, including pure 35% calculation boundaries, live initialization across four Lure levels, once-only scaling, nonpositive handling, and the retained preparation regression suite. |
| Java 21 compilation and clean build | Passed | `compileJava` and `clean build` completed with Eclipse Temurin 21.0.13 and produced `rootsandremedies-0.1.2.jar`. |
| Packaged-JAR and artwork audit | Passed | The JAR reports version 0.1.2, contains the fishing helper and mixin, packages the 35% tooltip, and excludes GameTest classes. Angler's Bait and Diver's Tonic texture hashes remain byte-for-byte unchanged. |
| Natural fishing gameplay | Pending | Repeat real fishing cycles to judge the stronger reduction against vanilla timing randomness. |

## 0.2.0 — Herbal Knowledge

- [x] Register eight stack-16, non-craftable manuscripts and one stack-one Herbalist's Guide.
- [x] Add the centralized, reusable eight-discipline mapping covering every one of the 17 preparations exactly once.
- [x] Integrate all nine owner-supplied 16×16 transparent textures byte-for-byte with conventional item models.
- [x] Add localized names, discipline descriptions, associated-preparation tooltips, creative-tab entries, and the shared manuscript tag.
- [x] Add additive data-driven loot rules for all approved chest tables with mutually exclusive outcomes and a maximum of one manuscript.
- [x] Replace the ordinary reward only on a successful 7% Wilds roll from `minecraft:archaeology/trail_ruins_rare`.
- [x] Add the supported fixed-manuscript librarian fallback: approximately 25% actual expert availability, 5–8 emerald payment, four uses.
- [x] Add one persistent 10% wandering-trader roll: 24 emeralds, uniformly random manuscript, one offer, one use, no restock.
- [x] Add the shaped 3×3 Herbalist's Guide recipe and any-manuscript recipe-book unlock.
- [x] Add A Little Knowledge, Folk Wisdom, Well Read, and Master Herbalist advancements using ordinary triggers.
- [x] Record the approved future enhancement design without implementing it.
- [x] Preserve Angler's Bait's 35% timer reduction and all existing preparation behavior.
- [x] Update the development version to 0.2.0.

### 0.2.0 validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Local checkpoint | Passed | Commit `1e7a6a8` preserves the complete v0.1.2 build and existing owner changes. |
| Java 21 compilation | Passed | `compileJava` completed against Minecraft 1.21.1 and NeoForge 21.1.267. |
| NeoForge GameTests | Passed | All 9 required tests passed on 2026-12-02. Two Herbal Knowledge tests cover registration, stack limits, all 17 unique associations, exact shaped crafting and no remainders, duplicate rejection, trade distributions, live loot generation, exclusion of an unapproved table, and the retained seven-preparation regression suite. |
| Loot statistics | Passed | 100,000 actual generated-loot rolls were run for each of the 18 targeted table IDs. Every configured outcome was statistically consistent, no container produced more than one manuscript, ordinary rewards remained present, and rare trail-ruins archaeology returned one reward with Wilds observed at 7.00%. |
| Data loading | Passed | 1,309 recipes and 1,422 advancements loaded after final correction, with no Roots & Remedies parse errors. |
| Clean build and package audit | Passed | Java 21 `clean build` produced `rootsandremedies-0.2.0.jar`. The JAR reports 0.2.0, contains all nine textures/models plus recipe, tags, loot modifier, and advancements, and excludes development GameTests. All source JSON parses. |
| Client and dedicated-server startup | Passed | The development client loaded the mod resource pack, audio, and texture atlases without a matching asset or client-loading error. The dedicated server loaded 1,309 recipes and 1,422 advancements and reached `Done` without client-only class errors; both validation runs were then stopped. |
| Artwork integrity | Passed | Every supplied texture is 16×16 with transparency; owner source, installed resource, and packaged-JAR SHA-256 hashes match byte-for-byte. Existing preparation artwork was not changed. |
| Manual gameplay | Pending | Real-world structure discovery, brushing persistence, recipe-book/JEI UI, trader save/reload/restocking, advancement toast/layout, tooltips, rendered artwork, and multiplayer remain on the master checklist. |

### 0.2.0 acquisition implementation notes

The exact chest IDs are `village/village_temple`, `simple_dungeon`, `woodland_mansion`, `igloo_chest`, `desert_pyramid`, `shipwreck_supply`, both `underwater_ruin_big` and `underwater_ruin_small`, `buried_treasure`, `ruined_portal`, `stronghold_library`, `ancient_city`, `abandoned_mineshaft`, `jungle_temple`, `pillager_outpost`, `village/village_butcher`, and `village/village_shepherd`, all beneath `minecraft:chests/`. Archaeology uses `minecraft:archaeology/trail_ruins_rare`.

The probabilities live in the single global-loot-modifier JSON and are therefore datapack-adjustable. No new mixin was introduced. Librarian tag matching was not technically reliable because vanilla merchant costs require a specific item; the approved fixed-type fallback is used. The 10% wandering roll is attached after normal offer creation and marked in persistent entity data, preserving vanilla trades and preventing interface or reload rerolls.

### 0.2.0 outstanding manual checks

- [ ] Open naturally generated examples of every approved structure container and confirm ordinary loot plus at most one manuscript.
- [ ] Brush rare trail-ruins suspicious gravel across save/reload and confirm exactly one persisted reward per block.
- [ ] Level multiple librarians to Expert; verify fixed accepted manuscript, 5–8 emerald payout, four-use exhaustion, vanilla restocking, and save/reload persistence.
- [ ] Spawn a large natural wandering-trader sample; verify no more than one manuscript offer, 24-emerald cost, one purchase, no restock, and persistence after reconnect/reload.
- [ ] Verify guide recipe discovery from each of the eight manuscript types, shaped recipe-book/JEI display, shift-click consumption, and no remainders.
- [ ] Earn all four advancements naturally and confirm Well Read retains criteria after manuscripts leave inventory and Master Herbalist requires crafting.
- [ ] Inspect all nine models, names, and tooltips in inventory, hands, dropped form, creative tab, and on a dedicated multiplayer client.

## 0.3.0 — Enhanced Preparations

- [x] Preserve the complete v0.2.0 working state in local checkpoint `a38d632` before implementation.
- [x] Add persistent, network-synchronized enhanced item state for all 17 preparations without duplicate item registrations.
- [x] Centralize every approved base/enhanced numerical value and implement the approved three-second base Medicinal Wrap schedule.
- [x] Preserve dose counts, dose-state models, containers, application behavior, Creative behavior, targeting restrictions, persistent-remedy exclusivity, and existing potency.
- [x] Add 17 component-aware shapeless enhancement recipes using the centralized manuscript disciplines and universal guide substitution.
- [x] Reject partial multi-dose, already enhanced, wrong-manuscript, and extra-ingredient inputs; return one reusable knowledge item per craft.
- [x] Add matching manuscript/guide recipe discovery, A Better Remedy, and Master of the Craft.
- [x] Update all manuscript and guide descriptions and enhanced preparation names/tooltips.
- [x] Reuse all existing artwork and dose-sensitive models; use the compatible vanilla glint fallback with golden names and green improved statistics.
- [x] Add ordered, datapack-adjustable conditional base-preparation loot to the eleven approved vanilla chest sources.
- [x] Update the development version and documentation to 0.3.0.

### 0.3.0 implementation and validation record

| Validation | Result | Notes |
| --- | --- | --- |
| Local checkpoint | Passed | Commit `a38d632` preserves the complete v0.2.0 working build and existing project changes. |
| Java 21 compilation | Passed | `compileJava` completed against Minecraft 1.21.1 and NeoForge 21.1.267. |
| Enhancement recipes | Passed | Loaded-recipe tests exercised all 17 matching-manuscript and all 17 guide combinations (34 successes), full three-dose outputs, reusable single/stacked knowledge remainders, component-distinct results, and rejection of wrong manuscripts, partial containers, enhanced inputs, and extra ingredients. |
| Enhanced gameplay values | Passed | Actual completion paths verify Cure-all 3 HP and enhanced-state dose retention; the real healing-effect tick scheduler verifies base Wrap 6 HP/60 ticks/3 reserve, enhanced Wrap 6 HP/40 ticks/2 reserve, and enhanced Dressing 6 HP/200 ticks. Entity interactions verify enhanced Shepherd's Salve 75% maximum-health healing and enhanced Recovery Feed harmful-effect removal plus 4 HP. |
| Existing regressions | Passed | The complete prior preparation, creature-AI, fishing, trade, guide-assembly, manuscript-loot, container, Creative, and exclusivity GameTests remain in the suite. |
| Loot statistics | Passed | 100,000 actual loaded-table rolls per approved source verify existing manuscript probabilities and conditional preparation distributions. Observed per-item rates were within six standard errors; examples include temple Cure-all 1.671%/Antidote 1.748%, shipwreck Tonic 2.027%/Bait 2.024%, and hoglin-stable Repellent 3.971%. At most one combined mod reward appeared, ordinary loot remained, and no enhanced preparation generated. |
| Data loading | Passed | The dedicated GameTest server loaded 1,326 recipes and 1,432 advancements without a Roots & Remedies parse error. |
| Full build/package audit | Passed | Java 21 `clean build` produced `rootsandremedies-0.3.0.jar`. The JAR reports 0.3.0, contains the enhanced component/framework, recipe serializer, all 17 recipes, discovery advancements, two crafting advancements, localization, and loot data, while excluding GameTest classes. All source JSON parses. |
| Client startup/resource reload | Passed | The development client loaded Roots & Remedies 0.3.0, the mod resource pack, sound engine, item/block/effect atlases, models, and client setup without a matching asset or class-loading error; the run was then intentionally stopped. |
| Dedicated-server startup | Passed | The dedicated server loaded 1,326 recipes and 1,432 advancements, opened the world, and reached `Done` without client-only loading errors; it was then intentionally stopped. |
| Manual gameplay/UI | Pending | See the checklist below. |

The standard vanilla glint is the approved compatibility fallback. A separately golden glint would require invasive per-render-layer client hooks or risk changing unrelated enchanted items. Enhanced items still use gold names, green improved-stat text, the gold refinement line, and unchanged owner artwork. No JEI dependency or plugin was added; the recipes remain shapeless and recipe-book compatible at the data level, while actual recipe-book and JEI presentation remain manual checks.

Conditional preparation chances produce these unconditional totals after manuscript selection: temple 3.4%, shepherd 3.4%, dungeon 3.9%, mineshaft 3.6%, shipwreck 4.0%, igloo 2.75%, ruined portal 3.68%, outpost 2.55%, jungle temple 2.8%, mansion 3.0%, and hoglin stable 4.0%. Multi-entry totals are divided uniformly among their listed items.

### 0.3.0 outstanding manual checks

- [ ] Craft every enhancement in Survival using both its manuscript and the guide; inspect recipe-book visibility, repeated/shift-click behavior, stacked inputs, full-inventory remainders, and absence of duplication.
- [ ] Repeat enhancement crafting on a dedicated multiplayer server, reconnect, transfer/drop/pick up items, and reload the world; verify enhanced state and partial doses synchronize and persist.
- [ ] Confirm A Better Remedy triggers only from actual enhancement crafting and Master of the Craft retains each of 17 cumulative criteria without requiring simultaneous possession.
- [ ] Inspect every enhanced variant in inventory, hotbar, main/offhand, dropped form, and creative tab. Confirm gold name, standard glint, green changed statistic, refinement line, correct dose tooltip/model, and unchanged texture.
- [ ] Confirm base and enhanced preparations cannot stack, all final containers match the base item, invalid/interrupted/Creative uses remain non-consuming, and full-inventory containers are returned or dropped once.
- [ ] Exercise all 12 enhanced persistent preparations in gameplay for exact durations, refresh/replacement, milk/Cure-all removal, death behavior, and unchanged protective potency.
- [ ] Open naturally generated examples of all eleven approved containers; confirm ordinary loot plus no more than one full ordinary preparation or manuscript and no reward in unrelated sources.
- [ ] Validate the enhancement recipe presentation with and without JEI installed; confirm JEI communicates the reusable knowledge and full-dose requirement or record the UI limitation.

## Previously completed environmental preparations

- [x] Frost Salve.
- [x] Ember Salve.
- [x] Movement Salve.
- [ ] Environmental compatibility testing.

## Previously completed creature preparations

- [x] Silverfish Repellent.
- [x] Carrion Balm.
- [x] Feline Musk.
- [x] Wolf Musk.
- [x] Hoglin Repellent.
- [x] Creeper Musk.
- [ ] Individual AI compatibility and multiplayer testing.

## 0.9.0 — Release candidate

- [x] Preserve v0.4.0 in local checkpoint `7cd4d73` without staging unrelated workspace files.
- [x] Inventory and compare the complete implementation against `DESIGN_SPEC.md`.
- [x] Confirm all final artwork and active production resources; no temporary icon remains.
- [x] Run the complete automated regression suite and add focused server-player advancement execution coverage.
- [x] Audit recipes, enhancement rejection rules, loot probabilities, merchant construction, persistence mechanisms, event handlers, mixins, and production packaging.
- [x] Validate JEI-enabled and no-JEI client startup while retaining a JEI-free production dependency boundary.
- [x] Validate dedicated-server startup without client-only dependencies.
- [x] Complete static performance, localization, model/texture, secret/path, metadata, and JAR-content audits.
- [x] Update the development version to 0.9.0 and create `RELEASE_CHECKLIST.md`.
- [ ] Complete the release-blocking hands-on Survival, recipe-book, two-player, clean-installation, and representative-modpack checks in `RELEASE_CHECKLIST.md`.
- [ ] Add optional owner-supplied release metadata and approve all deferred limitations.

### 0.9.0 technical audit record

| Area | Result | Notes |
|---|---|---|
| Baseline | Passed | Commit `7cd4d73` preserves the complete v0.4.0 state. Minecraft 1.21.1, NeoForge 21.1.267, Java 21, Gradle 9.2.1, and ModDevGradle 2.0.148 remain unchanged. |
| Implementation inventory | Passed | 26 items, 13 effects, two item components, two recipe serializers, one custom criterion, one loot modifier, 35 recipes, 39 advancements, six mixins, and no custom packet channel. |
| Automated regressions | Passed | Fourteen required GameTests pass. Existing preparation, AI, fishing, crafting, loot, trade, and enhancement coverage remains green; the added test uses a real server player to complete six new outcome advancements and verify cumulative salve criteria. |
| Loot and trades | Passed with live-world checks pending | 100,000 loaded-table rolls per configured source match approved probabilities, preserve ordinary loot, cap mod rewards at one, and never generate enhanced preparations. Trade sampling remains approximately 25% actual expert-librarian availability and 10% wandering offers. Natural generation, restocking, and reload persistence remain manual. |
| Recipe/exploit audit | Passed with UI checks pending | All 17 base and 17 enhancement definitions plus Guide assembly match the specification. Tests cover all 34 knowledge combinations, full-dose outputs, stacked reusable knowledge, wrong/partial/enhanced/extra rejection, distinct components, serialization, and container paths. Actual shift-click/full-inventory menu behavior remains manual. |
| Resources/presentation | Passed with visual checks pending | All 126 JSON resources parse; 131 localization entries cover active static keys; all 42 item models resolve their textures; all 54 PNGs have expected dimensions; all twelve final icons match documented hashes. Dynamic manuscript-prefix detection is intentionally runtime-composed. |
| JEI | Passed with documented limitation | JEI 19.69.0.456 starts and loads resources. Prior v0.4.0 hands-on inspection confirmed ordinary/enhancement display, enhanced output, and reusable Guide input. Enhanced component states are not separately listed without a subtype plugin; transfer/UI matrix remains manual. |
| Performance/code quality | Passed static review | No global entity scan, unbounded static gameplay collection, custom networking loop, repeated particle spam, or production debug logger. Existing mixin/AI compatibility risks and lazy per-creature retaliation pruning are documented. |
| Build and startup | Passed | Java 21 `clean build` produced `rootsandremedies-0.9.0.jar`. The no-JEI client loaded the mod resource pack and all texture atlases without a Roots & Remedies loading error. The dedicated server loaded version 0.9.0 and reached `Done`; both runs were intentionally stopped after validation. |
| Security/package review | Passed | The 207,511-byte production JAR contains 296 entries, 35 recipes, 39 advancements, and 54 PNGs. All 126 JSON files parse, every packaged PNG matches its source byte-for-byte, and the archive contains no GameTests, JEI code, nested JARs, development scripts, credentials, or absolute local paths. SHA-256: `A18B1ACEEE508114F5C6CFEDEB50799A20793FA7040E50229FE298CAC71D0730`. |
| Release readiness | Conditional | No known critical code defect remains, but public release is blocked on the explicitly marked manual checks in `RELEASE_CHECKLIST.md`. |

## 0.9.1 — Cure-all container conservation

- [x] Preserve the v0.9.0 audit baseline in local checkpoint `e66964d`.
- [x] Identify vanilla honey-bottle crafting remainder handling as the source of the duplicate glass bottle.
- [x] Reuse the existing `contained_shapeless` recipe serializer already validated by Diver's Tonic.
- [x] Preserve the milk-bucket remainder and suppress only Cure-all's incorporated honey-bottle remainder.
- [x] Add a real server crafting-menu regression covering ordinary pickup, shift-click, repeated refill, full inventory, both enhancement knowledge sources, all doses, final glass, and Creative behavior.
- [x] Audit all other base recipes; Diver's Tonic already suppresses its incorporated bottle, while Medicinal Wrap and Recovery Feed legitimately return containers not incorporated into their outputs.
- [x] Record the project owner's successful Survival crafting validation of the other sixteen base preparations.
- [ ] Project owner: manually revalidate Cure-all's v0.9.1 crafting presentation and complete the unrelated release checklist.

| Area | Result | Notes |
|---|---|---|
| Root cause | Fixed | Vanilla shapeless crafting returned the honey bottle's glass immediately even though Cure-all later returned the same logical vessel after dose three. |
| Container lifecycle | Passed automated menu test | Crafting produces one full Cure-all plus one bucket and no glass; Survival use transitions 3→2→1→one glass. Full-inventory pickup and failed shift-click conserve inputs. |
| Enhancement and Creative | Passed | Manuscript and Guide are each preserved exactly once; enhanced Cure-all returns one final bottle; Creative consumes no dose and produces no bottle. |
| Other recipes | No equivalent defect found | Diver's Tonic already uses the contained serializer. Medicinal Wrap's glass and Recovery Feed's bucket are legitimate because those outputs do not incorporate the input container. |
| Regression suite | Passed | All 15 required NeoForge GameTests pass, including the new real crafting-menu lifecycle test and all 14 retained regressions. |
| Client/server compatibility | Passed startup validation | The v0.9.1 client loaded with JEI 19.69.0.456 and no recipe/client error. The no-JEI dedicated server loaded all 1,326 recipes and reached `Done`; final recipe-panel and recipe-book interaction remain manual. |
| Clean build/package | Passed | Java 21 `clean build` produced the 207,514-byte `rootsandremedies-0.9.1.jar`. Metadata and the packaged Cure-all recipe report 0.9.1 and `contained_shapeless`; GameTests, JEI code, nested JARs, and artwork changes are absent. SHA-256: `0DED73FB9B329DF0A0EE26B51A563C27E7243F632A0FB49C147BB956DB217402`. |

## 1.0.0 — Public release

- [x] Preserve the complete v0.9.1 working state in local checkpoint `9c89612` before release edits.
- [x] Promote project metadata and the artifact version to 1.0.0 without altering approved mechanics, balance, recipes, loot, trades, or artwork.
- [x] Confirm the Cure-all contained-shapeless correction remains present: crafting returns the milk bucket but not the incorporated honey-bottle glass, and the final dose returns one glass bottle.
- [x] Record the project owner's manual validation of crafting, preparation effects, JEI compatibility, and the Cure-all correction.
- [x] Add the initial public-facing `CHANGELOG.md`.
- [x] Complete and record the final Java 21 GameTest, clean-build, startup, and production-package audit.
- [ ] Publication only after explicit authorization; no upload is part of release preparation.

Live two-client multiplayer, clean end-user installation, representative modpack compatibility, and the exhaustive edge-case matrix remain explicitly unverified rather than represented as passed.

### Final validation performed on 2026-12-14

- All 15 required NeoForge GameTests passed, including the real crafting-menu Cure-all glass-bottle conservation lifecycle.
- A clean Java 21 build completed successfully with Minecraft 1.21.1 and NeoForge 21.1.267.
- The no-JEI client loaded version 1.0.0, reloaded the Roots & Remedies resource pack, and built all texture atlases without a mod or asset loading error.
- The no-JEI dedicated server loaded 1,326 recipes and 1,439 advancements and reached `Done` without client-only loading failure.
- The 207,605-byte production JAR contains 296 entries, 35 recipes, 39 advancements, 42 item models, six tags, one loot modifier, and 54 PNGs. All 126 JSON files parse successfully, and every packaged PNG matches its source byte-for-byte.
- The archive contains no GameTests, JEI classes, nested JARs, development scripts, temporary artwork, debug utilities, credentials, personal information, or absolute local paths.
- Metadata declares version 1.0.0, `All Rights Reserved`, required NeoForge and Minecraft dependencies only, and side `BOTH`. No approved author/contact metadata existed, so none was invented.
- Production SHA-256: `B01B05AE6E5FBE9D258FB906A43C8E9E0ADE4EDC090A225E28310FD32408A455`.

## Required technical investigations

- [x] Determine reliable source attribution for bee- and spider-inflicted Poison: NeoForge `MobEffectEvent.Applicable#getEffectSource` receives the source passed by vanilla `Bee` and `CaveSpider` effect application.
- [x] Catalogue the relevant vanilla slowdown mechanisms: cobweb/berry stuck multipliers, honey speed factor, slime step damping, and no mud slowdown in 1.21.1.
- [x] Verify correct one-time application of residual burning-duration reduction through vanilla's `generic.burning_time` attribute.
- [ ] Determine player-specific undead detection restrictions without global AI side effects.
- [x] Investigate shared creeper fuse state and multiplayer behavior: lock one synchronized policy per natural fuse sequence, preserve fresh manual ignition, and reevaluate only after full cancellation.
- [x] Design conditional, per-player creature avoidance AI using one server-side vanilla avoidance goal per applicable creature plus persistent per-creature/player retaliation expiry data.
- [x] Investigate hoglin brain-based avoidance behavior: use an owner-tracked `AVOID_TARGET` memory and existing AVOID activity, preserving `NEAREST_REPELLENT` and overriding only the piglin-specific adult stop predicate while the owner-tracked player target remains valid.
- [x] Verify crafting remainder behavior for milk and honey containers; the standard shapeless recipe uses the vanilla milk bucket and honey bottle crafting remainders.
- [x] Verify `LivingBreatheEvent` ordering and controls: NeoForge receives consumption after vanilla Oxygen Bonus/Respiration calculation and exposes consumption/refill independently.
- [x] Inspect 1.21.1 fishing initialization: `FishingHook.catchingFish` generates 100–600 ticks, subtracts Lure, then applies rain/sky decrements on later ticks; no supported event exposes only this initialization.
- [x] Prevent Diver's Tonic container duplication with a crafting-type shapeless recipe that suppresses only the incorporated honey bottle's normal remainder.
- [x] Verify JEI handling of component-sensitive preparations: ordinary and enhancement recipes display correctly, while enhanced component variants are not separately enumerated in the ingredient browser without a JEI subtype plugin.

## Known issues and blockers

- The host's default Java is Oracle JDK 26. Gradle 9.2.1 cannot evaluate this project's Groovy scripts when launched on Java 26 (`Unsupported class file major version 70`). Launch Gradle with Java 21, or use the installed Java 17 as the bootstrap JVM; Gradle then selects the provisioned Java 21 toolchain for compilation and game runs.
- On this OneDrive-hosted checkout, Java's ZIP filesystem can intermittently receive `AccessDeniedException` while closing dependency JARs in a Gradle cache stored under OneDrive. A Gradle user home outside OneDrive avoids the build-side lock. Codex's sandbox also requires explicit permission for a launched game process to read that external cache.
- Gradle reports deprecations in the current build/plugin stack that will be incompatible with Gradle 10. This does not block Gradle 9.2.1 or NeoForge 21.1.267.
- JEI 19.69.0.456 is validated as an optional development runtime. Its ingredient browser does not enumerate enhanced component states separately; the production mod remains independent of JEI.
- The 0.0.3 automated regression test validates server-side lifecycle logic and component serialization. Real client/server inventory synchronization, visible tooltip/model transitions, and full world save/reload still require manual in-game confirmation.
- Recipe-book presentation and crafting-grid remainders still require manual in-game verification.
- Several creature remedies may require careful event-, goal-, or AI-level integration. Mixins are not approved by default.
- Movement Salve's two required mixin classes target stable vanilla 1.21.1 methods but may conflict with mods that overwrite `Entity.makeStuckInBlock`, `Entity.getBlockSpeedFactor`, or `SlimeBlock.stepOn`. The injections are conditional and composable, but those paths should be included in future modpack compatibility testing.
- Angler's Bait injects only at the head and tail of Minecraft 1.21.1's private `FishingHook.catchingFish` method. Mods that overwrite that method or replace the vanilla waiting-period state may conflict or bypass the reduction; the hook intentionally does not alter loot or later fishing phases.

## Outstanding test record

| Test | Status | Notes |
|---|---|---|
| Gradle wrapper/version | Passed | Gradle 9.2.1. |
| Java 21 toolchain resolution | Passed | Eclipse Temurin 21.0.13 provisioned locally and selected by Gradle. |
| `compileJava` | Passed | Completed for 0.0.2 on 2026-11-26 with Java 21. |
| Clean `build` | Passed | Completed for 0.0.2 on 2026-11-26; `rootsandremedies-0.0.2.jar` generated. |
| Resource JSON parsing | Passed | All six JSON resources parsed successfully on 2026-11-26. |
| Packaged JAR inspection | Passed | Cure-all classes, models, localization, recipe, advancement, and metadata are present in the 0.0.2 JAR. |
| Development client startup | Passed | NeoForge loaded Roots & Remedies 0.0.2, client setup, resources, rendering, textures, and audio on 2026-11-26; run intentionally stopped after startup validation. |
| Dedicated server startup | Passed | NeoForge loaded Roots & Remedies 0.0.2, recipes, and advancements and reached `Done` on 2026-11-26; run intentionally stopped. |
| Cure-all gameplay lifecycle | Pending | Implementation reviewed, but consumption, healing, effect curing, dose transitions, creative behavior, and final bottle return were not manually exercised in-game. |
| Recipe-book and crafting-grid behavior | Pending | Data loaded successfully; UI visibility and live container returns were not manually exercised. |
| 0.4.0 optional JEI validation | Passed with documented limitation | Ordinary and enhancement recipes display correctly with JEI 19.69.0.456, including enhanced output and reusable Guide input. Enhanced component states are not distinct ingredient-list entries. No-JEI client and server startup both pass. |
| 0.0.3 Java 21 `compileJava` | Passed | Completed on 2026-11-26 after the shared stack-replacement correction. |
| 0.0.3 clean `build` | Passed | Completed with Java 21 on 2026-11-26; the production `rootsandremedies-0.0.3.jar` was generated after removing the temporary GameTest fixture. |
| 0.0.3 dedicated GameTest | Passed | One required test passed on 2026-11-26. It verified 3→2→1→glass, distinct partial replacement stacks, main/offhand use, creative/invalid/interrupted preservation, milk-curable Poison removal, exact 2 HP healing, 2-dose model state, and component serialization. |
| 0.0.3 development client startup | Passed | NeoForge loaded Roots & Remedies 0.0.3, client setup, resources, audio, and texture atlases on 2026-11-26; the run was intentionally stopped after startup validation. |
| 0.0.3 real-player client synchronization | Pending | A real client's tooltip/model updates after server inventory synchronization were not exercised by the GameTest. |
| 0.0.3 full save/exit/reload | Pending | Component codec round-trip passed; a real player inventory was not carried through a full world shutdown and reload. |
| Final Cure-all artwork integrity | Passed | On 2026-11-27, all three owner-supplied 16×16 PNGs were copied byte-for-byte; source and project SHA-256 hashes match. |
| Final Cure-all model mapping | Passed | Resource inspection confirmed 3 doses use `cure_all.png`, 2 doses use `cure_all_2.png` at predicate `0.5`, and 1 dose uses `cure_all_1.png` at predicate `1.0`; all referenced textures exist. |
| Final-art Java 21 `compileJava` and clean build | Passed | Completed on 2026-11-27 with Eclipse Temurin 21.0.13 and the documented Gradle cache outside OneDrive; `rootsandremedies-0.0.3.jar` contains all three models and textures. |
| Final-art development client startup | Passed | On 2026-11-27, NeoForge loaded Roots & Remedies 0.0.3, registered client setup, loaded `mod/rootsandremedies`, and created texture atlases without missing Cure-all model/texture or client-only loading errors; the run was then intentionally stopped. |
| Final-art in-game model/tooltip transitions | Pending | Manually exercise a real Survival player through 3/3→2/3→1/3→glass and confirm each tooltip count matches its visible final texture in inventory and both hands. |
| 0.0.6 focused Shepherd's Salve GameTest | Passed | One required test passed on 2026-11-28, covering exact healing, cap, all three Survival bottle-return paths, Creative, both hands, invalid targets, air use, owned-wolf priority, and tag boundaries. |
| 0.0.6 Java 21 clean build | Passed | Completed on 2026-11-28 with Eclipse Temurin 21.0.13; `rootsandremedies-0.0.6.jar` was generated after removing the temporary GameTest fixture. |
| 0.0.6 development client startup | Passed | Version 0.0.6 loaded mod resources and texture atlases without matching Roots & Remedies errors; the run was intentionally stopped after startup validation. |
| 0.0.6 dedicated-server startup | Passed | Version 0.0.6 loaded 1,296 recipes and 1,405 advancements and reached `Done` without client-only loading errors; the run was intentionally stopped. |
| 0.0.6 release-JAR and artwork audit | Passed | Required classes, model, recipe, advancement, localization, tag, and 0.0.6 metadata are present; no GameTest entries are packaged. The owner source and project 16×16 ARGB PNG have identical SHA-256 hashes. |
| 0.0.7 focused environmental GameTest | Passed | One required test passed on 2026-11-30. It covered shared consumption/container behavior, interruption, Creative, durations, exclusivity, persistence, milk cures, Movement mixin math, Ember ignition/direct damage, Frost counters/unrelated damage, and focused regressions for all five prior preparations. |
| 0.0.7 Java 21 clean build | Passed | Completed on 2026-11-30 with Eclipse Temurin 21.0.13; `rootsandremedies-0.0.7.jar` was generated after removing the temporary GameTest fixture. |
| 0.0.7 development client startup | Passed | Both Movement Salve mixins applied and version 0.0.7 loaded all mod resources and texture atlases without matching errors; the run was intentionally stopped after startup validation. |
| 0.0.7 dedicated-server startup | Passed | Both mixins applied, 1,299 recipes and 1,408 advancements loaded, and the server reached `Done` without client-only loading errors. |
| 0.0.7 release-JAR and artwork audit | Passed | All 27 required entries and version/mixin metadata are present; no GameTest code is packaged. Source, project, and packaged hashes match for all three owner textures, and the three temporary icons match their documented vanilla sources. |
| 0.0.8 focused Recovery Feed GameTest | Passed | One required test passed on 2026-11-30, covering effect-category filtering, multiple harmful removals, beneficial/neutral preservation, Survival/Creative consumption, both hands, invalid and ineligible targets, baby age, no containers, cancellable effect-removal compatibility, and Shepherd's Salve healing/container regression. |
| 0.0.8 Java 21 clean build | Passed | Completed on 2026-11-30 with Eclipse Temurin 21.0.13; `rootsandremedies-0.0.8.jar` was generated with the retained development GameTest excluded. |
| 0.0.8 development client startup | Passed | Version 0.0.8 loaded client setup, mod resources, sound, and texture atlases without matching Recovery Feed or client-only loading errors. |
| 0.0.8 dedicated-server startup | Passed | Version 0.0.8 loaded 1,300 recipes and 1,409 advancements and reached `Done` without client-only loading errors. |
| 0.0.8 release-JAR and artwork audit | Passed | All required entries and 0.0.8 metadata are present, all 35 JSON resources parse, no GameTest class is packaged, and source/project/JAR Recovery Feed texture hashes match. |

## Architecture notes

Milestone 0.0.2 introduces only the framework needed by Cure-all: shared preparation use flow, a multi-dose specialization, and policy hooks for validation and treatment. Dose state is stored as a bounded integer data component with persistent and network codecs; a newly crafted or creative-tab Cure-all starts at three doses. The server revalidates at completion before applying treatment or consuming a dose. Cure-all uses NeoForge's `EffectCures.MILK` semantics and heals up to 2 HP. Its item property maps three, two, and one doses to `0.0`, `0.5`, and `1.0` model states. The recipe remains a standard shapeless recipe so vanilla crafting remainders return the bucket and bottle. No mixins, custom recipe serializer, JEI plugin, persistent remedy effects, or additional preparations were added.

Version 0.0.3 keeps that design unchanged but corrects the partial-use return contract. A successful non-final survival application now returns a copy of the active stack with its dose component decremented. Minecraft therefore installs the returned object into the used hand and follows its normal inventory synchronization path. Creative applications still return the original stack unchanged, invalid or interrupted applications never reach successful consumption, and the final dose still returns a new glass-bottle stack. Tooltip and model code continue to read the same `remaining_doses` component; no custom networking was added.

The project owner's finalized Cure-all artwork was integrated on 2026-11-27 and replaced later that day with revised 16×16 files fitted for the HUD. The full, two-dose, and one-dose models reference `cure_all.png`, `cure_all_2.png`, and `cure_all_1.png` respectively. The latest PNGs were copied byte-for-byte, the temporary vanilla texture fallbacks remain removed, and no gameplay, balance, recipe, predicate, or tooltip logic changed.

Milestone 0.0.6 adds a separate instant entity-targeted path without changing the timed self-application hierarchy. `PlayerInteractEvent.EntityInteract` is used because NeoForge fires it before an entity's own `interact` method; relying only on `Item#interactLivingEntity` would allow owned animals and rideable entities to perform their ordinary action first. The listener is restricted to `EntityTargetedPreparationItem`, cancels only a locally valid treatment, and leaves invalid interactions untouched. The server revalidates, heals once, consumes once, and returns the container. Eligibility is data-driven through `rootsandremedies:healable_animals`, and no mixin or custom networking is used.

Milestone 0.0.7 uses ordinary mob effects for duration, serialization, milk cures, and protective-remedy exclusivity. Ember uses the vanilla burning-time attribute and Frost resets only the frozen-tick counter. Movement requires two mixin classes because no NeoForge event exposes the per-entity parameters for all three vanilla slowdown mechanisms. `EntityMovementMixin` changes `Entity.makeStuckInBlock` only for cobweb/berry multipliers and changes `Entity.getBlockSpeedFactor` only when honey is the effective speed-factor block. `SlimeBlockMixin` changes only the horizontal multiplier passed by `SlimeBlock.stepOn`. Every path requires a player with Movement Salve; the mixins do not replace block classes, affect global state, or touch excluded movement systems.

Milestone 0.0.8 reuses the Shepherd's Salve event and eligibility architecture. Recovery Feed snapshots holders for active effects whose registered category is `HARMFUL`, then calls the standard `LivingEntity.removeEffect` method for each holder. This avoids concurrent modification, supports compatible modded effects by category, and preserves NeoForge's cancellable removal event. The shared targeted lifecycle now reports a server-side treatment failure instead of unconditionally canceling it, so a target whose harmful effects are all protected consumes nothing and retains ordinary server interaction behavior. Successful Survival use delegates to the existing replacement-stack helper with an empty remainder; Creative use stays unchanged. No networking, mixin, custom recipe type, or additional animal system was added.

Milestone 0.0.9 adds Carrion Balm to the existing multi-dose and persistent-remedy frameworks. A narrow `TargetingConditions` expression mixin scales only the ranged acquisition check from 100% to 40% when a tagged attacker evaluates a player with Carrion Balm. This retains vanilla visibility scaling and minimum-distance behavior while avoiding global follow-range mutation, entity scans, target clearing, or custom networking. Vanilla target continuation and range-less retaliation paths remain unchanged. Default affected undead are data-driven, so compatible modded entity types may opt in through the tag; custom AI that bypasses vanilla ranged `TargetingConditions` is not automatically affected.

Milestone 0.0.10 adds Creeper Musk through the shared multi-dose and persistent-remedy frameworks. NeoForge exposes no event that can change both server fuse timing and client swelling coherently, so `CreeperMixin` adds one vanilla-synchronized boolean and modifies only `Creeper.tick` and `Creeper.getSwelling` reads of the configured fuse threshold. At the start of a natural swell, the server locks whether the current target player has Creeper Musk; the locked threshold is twice the configured fuse and the client receives the same state through ordinary entity-data synchronization. The decision remains fixed through target changes or effect removal until explosion or full cancellation, preventing repeated resets and sudden transition explosions. A fresh manually ignited creeper is never extended. Explosion radius, damage calculation, charged multiplier, movement, pursuit, swell direction, and the stored configured fuse remain untouched. Mods overwriting these Creeper methods or using a different fuse implementation may conflict or bypass the behavior.

Milestone 0.0.11 adds Feline Musk and Wolf Musk through the shared multi-dose and persistent-remedy frameworks. A server-only entity-join listener installs one priority-3 `AvoidEntityGoal` specialization on each creeper and each tagged `PathfinderMob`; the goal uses the protected player's effect and the creature's retaliation data as selection filters while retaining vanilla away-position generation and navigation. Existing native cat, ocelot, and wolf goals remain registered and, because they were inserted first at the same priority, retain precedence when both are usable. A successful post-damage event records the responsible player's UUID and a game-time expiry in that creature's persistent data; direct attacks and owned projectiles qualify, the entry refreshes for 300 ticks, and expired entries are pruned. This permits that creature to engage that attacker without clearing targets or disabling protection from other creatures or players. Entries survive save/reload, while elapsed world time continues toward expiry. Tagged modded entities must extend `PathfinderMob` and use ordinary goal navigation to participate; AI replacements and goal-priority changes remain compatibility risks. No mixin, custom networking, or global entity scan was added.

Milestone 0.0.12 completes the fifteen approved base preparations. `HoglinAiMixin` injects at the head of `HoglinAi.updateActivity` to update an owner-tracked player `AVOID_TARGET`, using the Brain's existing visible-entity memory and seven-block distance rather than an additional world scan. It also makes `wantsToStopFleeing` return false only while that owner-tracked repellent target remains valid, because vanilla's adult stop rule is specifically based on piglin/hoglin group counts. The existing AVOID behavior supplies the actual away walk target and navigation. Native `NEAREST_REPELLENT`, non-owned avoid targets, breeding, group attack broadcast, and zombification are not replaced. The shared post-damage listener records a 300-tick exception for the attacked hoglin and player; on the next update only the owner-tracked avoidance memory is removed, permitting vanilla combat.

Silverfish Repellent extends the existing `TargetingConditionsMixin` with a head check limited to a Silverfish attacker, protected player target, and positive-range conditions. This rejects ranged natural acquisition completely, rather than relying on Carrion Balm's two-block minimum visibility distance. Native target continuation does not call this path, and `HurtByTargetGoal` uses range `-1`, so retaliation and its direct ally-alert target assignment remain unchanged. Spawning, infested-block emergence/merging, friend wake-up, movement, and endermites are not modified. These mixins add no custom networking or global state. A mob still has one physical Brain/target state, so incompatible simultaneous multiplayer pressures resolve through ordinary nearest-visible and vanilla activity selection.

Milestone 0.1.1 adds two ordinary persistent remedies through a shared single-use application class. Diver's Tonic uses NeoForge's `LivingBreatheEvent` after vanilla breathing and Respiration calculations, alternating only positive air-consumption opportunities while leaving maximum air, refill, depleted-air behavior, and drowning cadence untouched. Angler's Bait requires one narrow `FishingHook.catchingFish` mixin because NeoForge exposes no event for the initial wait assignment; it scales a newly initialized, already-Lure-adjusted positive wait once and leaves later weather, approach, bite, loot, durability, and open-water logic vanilla. Diver's Tonic uses a registered shapeless-recipe serializer solely to suppress the honey bottle's normal glass remainder because that container is incorporated into the tonic; other ingredient remainders retain vanilla behavior. No custom networking or global entity scan was added.

## Milestone 0.4.0 — Polish & Presentation

Status: implementation and automated validation complete; final hands-on gameplay checklist remains.

### Completed

- Installed all twelve owner-supplied 18×18 status-effect icons byte-for-byte and removed the temporary vanilla icon declarations.
- Added seven gameplay advancements, bringing the Herbal Knowledge branch to thirteen: Field Medic, Man's Best Friend, Below the Surface, Gone Fishing, Natural Defenses, Against the Elements, and Prepared for Anything.
- Tied advancement criteria to completed server-authoritative outcomes rather than item possession alone.
- Added restrained local feedback for an actually prevented supported venom effect.
- Reordered the creative tab so base/enhanced preparation pairs remain adjacent and the Guide precedes the ordered manuscripts.
- Audited active dynamic tooltips against shared values and component state; no gameplay-stat or balance correction was required.
- Added optional JEI 19.69.0.456 to the development runtime, with a property to remove it completely for compatibility testing. No production JEI dependency or plugin is present.
- Documented datapack customization surfaces and future server-configuration recommendations without introducing a configuration system.

### Verification performed on 2026-12-07

- Java 21 compilation and clean production build passed; `rootsandremedies-0.4.0.jar` was generated with JEI disabled.
- Thirteen required GameTests passed, including the new advancement data/criteria audit and all prior remedy regressions.
- Controlled Angler's Bait initialization remained correct across Lure 0–3 (`449→292`, `336→219`, `321→209`, `52→34`).
- Client startup with JEI passed. JEI loaded 1,325 recipes and 1,717 ingredients; filtering to Roots & Remedies showed all 26 registered item identities. Base and Guide enhancement recipe displays were inspected, including the enhanced Cure-all output and reusable Guide input.
- Client startup without JEI passed with only Minecraft, NeoForge, and Roots & Remedies loaded, demonstrating no mandatory client dependency or classloading issue.
- Dedicated-server startup without JEI passed on Java 21. It loaded Roots & Remedies 0.4.0, 1,326 recipes, and 1,439 advancements and reached `Done` without client-only loading failure.
- All twelve installed effect PNGs are 18×18 transparent ARGB images and match their owner-source SHA-256 hashes.
- Production-JAR audit passed: version 0.4.0, all twelve final effect icons with matching source/JAR hashes, all seven new advancement resources, no GameTest entries, no JEI entries, and no artwork-generation scripts. All 126 source resource JSON files parse successfully.
- Vanilla recipe data audit found 35 recipe definitions (17 base, 17 enhancement, and the Guide) plus 26 recipe-discovery advancements. Existing crafting GameTests cover matching, full-dose output, reusable knowledge, and partial-dose rejection; live recipe-book presentation remains manual.

### Outstanding manual validation

- Earn each of the seven new advancements in normal Survival play and confirm its parent, toast, title, description, and one-time behavior.
- Confirm the venom-prevention particles and quiet sound are noticeable but restrained, do not reveal the attacker, and do not play for unsupported or unprevented effects.
- Inspect every final effect icon in both the HUD and inventory at normal GUI scales, including simultaneous vanilla effects and effect expiry/refresh.
- Review all preparation and manuscript tooltips in Survival, Creative, and enhanced/dose states for wrapping, color, localization, and numerical agreement.
- Exercise the vanilla recipe book for all ordinary and enhancement recipes: discovery, display, shift-click, reusable manuscript/Guide remainder, partial-dose rejection, full inventory, and multiplayer crafting.
- Repeat those crafting checks through JEI recipe transfer where supported. JEI correctly displays enhancement outputs, but its ingredient list treats base/enhanced component variants as duplicate creative entries rather than separate identities.
- Run the future master gameplay checklist for all remedy effects, targeting/retaliation exceptions, container returns, save/reload, and multiplayer synchronization.

### Technical limitations

- JEI's ingredient browser does not enumerate every enhanced component state as a separate ingredient. Adding a subtype interpreter would require a JEI-specific plugin; this remains deliberately optional because recipe display is correct and the production mod has no JEI dependency.
- Custom advancement runtime triggering has focused data and lifecycle coverage, but actual toast/layout presentation can only be confirmed in normal player gameplay.
- Recipes, loot tables, and entity/effect/item tags are datapack-customizable. Merchant chances and gameplay constants remain code-defined until a separately approved server configuration milestone.
