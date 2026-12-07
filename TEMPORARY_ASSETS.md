# Temporary assets

The project owner supplied the finalized Cure-all artwork on 2026-11-27 and replaced it later that day with revised 16×16 files fitted for the HUD.

The latest three owner-authored textures are installed without modification:

- Three doses: `rootsandremedies:item/cure_all`
- Two doses: `rootsandremedies:item/cure_all_2`
- One dose: `rootsandremedies:item/cure_all_1`

The vanilla honey-bottle, experience-bottle, and glass-bottle model fallbacks used during milestone 0.0.2 have been removed. Cure-all no longer has a temporary asset. Preserve these finalized PNGs exactly unless the project owner explicitly supplies replacements.

Milestone 0.0.4 does not add a temporary status-effect icon. The shared
`healing_treatment` effect is intentionally hidden from the HUD and inventory,
with particles and its icon disabled for both Medicinal Wrap and Wound Dressing.

The project owner supplied the three finalized 16×16 Herbal Antidote item textures for milestone 0.0.5. They are installed byte-for-byte as `herbal_antidote.png`, `herbal_antidote_2.png`, and `herbal_antidote_1.png`.

Herbal Antidote still needs an owner-supplied final 18×18 status-effect icon. During development, `textures/mob_effect/herbal_antidote.png` is an unchanged copy of Minecraft 1.21.1's vanilla Poison icon. This clearly temporary vanilla asset must be replaced when final effect artwork is supplied; it is not final Roots & Remedies artwork.

The project owner supplied the finalized 16×16 Shepherd's Salve item texture for milestone 0.0.6. It is installed byte-for-byte as `textures/item/shepherds_salve.png`. Shepherd's Salve uses no temporary item artwork and requires no status-effect icon.

The project owner supplied the finalized 16×16 Recovery Feed item texture for milestone 0.0.8. It is installed byte-for-byte as `textures/item/recovery_feed.png`. Recovery Feed uses no temporary item artwork and requires no status-effect icon.

The project owner supplied finalized 16×16 Movement Salve, Ember Salve, and Frost Salve item textures for milestone 0.0.7. They are installed byte-for-byte as `movement_salve.png`, `ember_salve.png`, and `frost_salve.png` and must not be edited without authorization.

Dedicated 18×18 status-effect icons for these three environmental salves remain outstanding. Development builds use unchanged Minecraft 1.21.1 icons as explicit temporary placeholders:

- Movement Salve: vanilla Speed icon.
- Ember Salve: vanilla Fire Resistance icon.
- Frost Salve: vanilla Resistance icon.

These placeholders are not final Roots & Remedies artwork and must be replaced when the project owner supplies dedicated effect icons.

The project owner supplied nine finalized 16×16 transparent Herbal Knowledge item textures for milestone 0.2.0. They are installed byte-for-byte and are not temporary:

- `herbalists_guide.png`: `E94109542F8526DF35BC2504BD866CE51922395E706F1EA921DBB3E836E8DF42`
- `manuscript_restoration.png`: `1B6D540828B59FF3044922E52F84998493FC2F3CFF2C17A5A49ECF02FF873799`
- `manuscript_purification.png`: `C80E4D570D7C3A0D2D77BF7D77FBF1EA4641D510282604CD9899B5D4B49D9394`
- `manuscript_adaptation.png`: `5A317DB22F007CB4DE14869A1BC6C379278C6AB0A57EE5F050060DA506FF3FD7`
- `manuscript_temperance.png`: `2843A7815B6BCED1A4628B20338F9E0F03AAE8AF02D7F60745D40619C5F367D3`
- `manuscript_undead.png`: `BF245DB5A41BCC9E7A59BBC3AB3CB89C928452B3B47367B555DD34D5F6C22887`
- `manuscript_deterrence.png`: `4694916067F395C510A0393CB4E0ABC62F8CC592E3459B92EA1B1E018DD057C0`
- `manuscript_husbandry.png`: `8A0E781FE78DB877D125016E1C25D0411540961D0900D4D78A123A741C831FA9`
- `manuscript_wilds.png`: `5C28C62AC52FCBA5DF308C9533EF006E7B72CF45C128CD4B79935CB1E5A0B0F0`

The owner source files, installed resources, and packaged assets must retain these hashes unless explicit replacements are supplied. Milestone 0.3.0 creates no enhanced-preparation artwork: enhanced variants deliberately reuse every existing base and dose-sensitive texture unchanged, with presentation supplied by item-component state, text styling, and the standard vanilla glint.

The project owner supplied finalized 16×16 item textures for Diver's Tonic and Angler's Bait in milestone 0.1.1. They are installed byte-for-byte as `textures/item/divers_tonic.png` (SHA-256 `2FF2B367EB33007DC96052BDB736F58D0980B16684CCACC8A04418666F0F40B5`) and `textures/item/anglers_bait.png` (SHA-256 `09CA3E6E78CF59587DC3C6C0407B58804C598FC94BFABD7C412A50A3F106D156`). These item textures are final and must not be edited without authorization.

Dedicated 18×18 status-effect icons for both preparations remain outstanding. Development builds use unchanged Minecraft 1.21.1 icons as explicit temporary placeholders:

- Diver's Tonic: vanilla Water Breathing icon, SHA-256 `ACA71BB909882EA11FAEAF2C89713EFC0B2EF446AC0ECA7D237DD54A1AABA5BE`.
- Angler's Bait: vanilla Luck icon, SHA-256 `6289A3A1C99042F5B98CC7F635AC1A4C1D313E88DE71667690452FB9095D0B18`.

These placeholders are not final Roots & Remedies artwork and must be replaced when the project owner supplies dedicated effect icons.

The project owner supplied the three finalized 16×16 Carrion Balm item textures for milestone 0.0.9. They are installed byte-for-byte as `carrion_balm.png`, `carrion_balm_2.png`, and `carrion_balm_1.png`. These item textures are final and must not be edited without authorization.

Carrion Balm still needs an owner-supplied final 18×18 status-effect icon. During development, `textures/mob_effect/carrion_balm.png` is an unchanged copy of Minecraft 1.21.1's vanilla Invisibility icon (SHA-256 `F74509EEA6EAA42218D49CD7763197E6613F85AA74F6CDA597F7E8D9866330B5`). This placeholder is not final Roots & Remedies artwork.

The project owner supplied the three finalized 16×16 Creeper Musk item textures for milestone 0.0.10. They are installed byte-for-byte as `creeper_musk.png`, `creeper_musk_2.png`, and `creeper_musk_1.png`. These item textures are final and must not be edited without authorization.

Creeper Musk still needs an owner-supplied final 18×18 status-effect icon. During development, `textures/mob_effect/creeper_musk.png` is an unchanged copy of Minecraft 1.21.1's vanilla Bad Omen icon (SHA-256 `5B9875AC4AE397A5CEECD0C51197B66783FC8A9F8EB1051307799B6D488A2971`). This placeholder is not final Roots & Remedies artwork.

The project owner supplied the six finalized 16×16 Feline Musk and Wolf Musk item textures for milestone 0.0.11. They are installed byte-for-byte as `feline_musk.png`, `feline_musk_2.png`, `feline_musk_1.png`, `wolf_musk.png`, `wolf_musk_2.png`, and `wolf_musk_1.png`. These item textures are final and must not be edited without authorization.

Dedicated status-effect icons remain outstanding. Development builds use unchanged Minecraft 1.21.1 icons as explicit temporary placeholders:

- Feline Musk: vanilla Night Vision icon, 18×18, SHA-256 `1BECF03263AFBEA3AA8615F9BDBA5AF86F8E73577C430E8A25D6C4FCBFC9D0B3`.
- Wolf Musk: vanilla Strength icon, 18×18, SHA-256 `2F12F31477EC7E241212924F564816DE737EB639E18139297960248852F21A4F`.

These placeholders are not final Roots & Remedies artwork and must be replaced when the project owner supplies dedicated effect icons.

The project owner supplied the six finalized 16×16 Hoglin Repellent and Silverfish Repellent item textures for milestone 0.0.12. They are installed byte-for-byte as `hoglin_repellent.png`, `hoglin_repellent_2.png`, `hoglin_repellent_1.png`, `silverfish_repellent.png`, `silverfish_repellent_2.png`, and `silverfish_repellent_1.png`. These item textures are final and must not be edited without authorization.

Dedicated status-effect icons remain outstanding. Development builds use unchanged Minecraft 1.21.1 icons as explicit temporary placeholders:

- Hoglin Repellent: vanilla Strength icon, 18×18, SHA-256 `2F12F31477EC7E241212924F564816DE737EB639E18139297960248852F21A4F`.
- Silverfish Repellent: vanilla Invisibility icon, 18×18, SHA-256 `F74509EEA6EAA42218D49CD7763197E6613F85AA74F6CDA597F7E8D9866330B5`.

These placeholders are not final Roots & Remedies artwork and must be replaced when the project owner supplies dedicated effect icons.
