# Changelog

## 1.0.3

- 修正发布门禁顺序：只有完整 `check` 生命周期（架构、JUnit、JAR 检查）全部通过后，才写入 `build/release`。
- 每次 `check` 开始前删除旧 `build/release`，后续门禁失败时不会遗留上一轮可误部署的发布物。
- CI 只上传 `build/release` 中的 JAR 与 SHA-256，不再上传普通 `build/libs` 输出。

- Snapshot visual-firework damage immunity onto each spawned rocket, so a live config reload cannot change an in-flight rocket from harmless to damaging or vice versa.
- Clarified firework sound configuration wording.
- Re-ran the complete offline validation suite and refreshed release-gate documentation.

## 1.0.2

- Explicitly discards canceled legacy fireball-helper armor stands before join cancellation.
- Added exhaustive policy/migration validation across all modes and legacy-tag combinations.
- Added an offline source-integrity verifier and a Gradle `verifyArchitecture` gate.
- Added reproducible archive settings and pinned JUnit with an explicit BOM.
- Kept the Forge/ModDevGradle toolchain reproducibly pinned; no silent dependency upgrades.
- Re-ran Java 17 strict compilation and all integration harnesses after the final fixes.

## 1.0.1

- Replaced the datapack's per-tick entity/NBT scans with Forge explosion and entity lifecycle events.
- Added exact vanilla entity-type guards so modded creeper/fireball subclasses are not modified.
- Added two-phase explosion filtering: protected targets are removed at `HIGHEST` and re-cleared at `LOWEST`.
- Added safe migration for legacy ATP tags, stale Unluck marker effects, and fireball-tracking armor stands.
- Normalized legacy creeper `ExplosionRadius` to vanilla stored value `3`, including powered creepers.
- Preserved the old `sc_spawn_test` one-time roll marker without rerolling migrated entities.
- Added generation tokens to the optional sound scheduler.
- Added pure policy tests, migration tests, Gradle wrapper checksum validation, and CI build workflow.
- Narrowed compatibility metadata to Minecraft 1.20.1 and Forge 47.4.10–47.x.
