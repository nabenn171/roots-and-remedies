# Repository Instructions

These instructions apply to the entire Roots & Remedies project.

1. Read `DESIGN_SPEC.md` and `ROADMAP.md` before implementing features.
2. Treat `DESIGN_SPEC.md` as the authoritative gameplay specification.
3. Do not silently change approved gameplay mechanics, recipes, durations, or balancing values.
4. Report technical blockers and propose solutions when implementation limitations arise.
5. Verify APIs against Minecraft 1.21.1 and the selected NeoForge version.
6. Prefer vanilla and NeoForge APIs over mixins.
7. Justify narrowly scoped mixins before introducing them.
8. Keep gameplay logic server-authoritative.
9. Avoid unnecessary custom networking.
10. Reuse common functionality instead of duplicating implementations.
11. Keep client-only code isolated from dedicated-server code.
12. Prefer data-driven recipes, tags, localization, and advancements.
13. Maintain optional JEI compatibility.
14. Compile and test after each implementation milestone.
15. Update `ROADMAP.md` to reflect actual completed work, outstanding tasks, and known issues.
16. Do not implement features beyond the currently requested scope.
17. Never claim a feature has been tested unless the relevant test was actually performed.
18. Preserve user-created textures and assets.
19. Do not publish, upload, or distribute the mod without explicit authorization.
20. Keep architecture appropriately sized for a small independent Minecraft mod.

## Project identity

- Display name: Roots & Remedies
- Mod ID: `rootsandremedies`
- Base package: `dev.rootsandremedies`
- Minecraft: 1.21.1
- NeoForge: 21.1.x (currently 21.1.267)
- Java: 21
- Distribution target: CurseForge, only after explicit authorization

## Planned architecture

The approved direction is shared preparation-item functionality, a custom dose data component, custom mob effects for persistent remedies, shared persistent-effect replacement logic, data-driven entity and block tags, limited server-side balancing configuration, standard shapeless recipes, and vanilla-compatible client model predicates. These are plans, not authorization to implement future milestones.
