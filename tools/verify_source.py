#!/usr/bin/env python3
"""Offline source-integrity checks. This does not replace Gradle/Forge compilation."""
from __future__ import annotations

import hashlib
import json
import re
import sys
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
checks = 0


def require(condition: bool, message: str) -> None:
    global checks
    checks += 1
    if not condition:
        raise AssertionError(message)


required_files = [
    "build.gradle",
    "gradle.properties",
    "settings.gradle",
    "gradlew",
    "gradlew.bat",
    "gradle/wrapper/gradle-wrapper.jar",
    "gradle/wrapper/gradle-wrapper.properties",
    "src/main/resources/META-INF/accesstransformer.cfg",
    "src/main/templates/META-INF/mods.toml",
    "src/main/java/com/kavinshi/atpsafecreeper/event/SafeCreeperEvents.java",
    "src/main/java/com/kavinshi/atpsafecreeper/migration/LegacyDatapackMigrationService.java",
    "release-check.bat",
    "release-check.sh",
]
for relative in required_files:
    require((ROOT / relative).is_file(), f"missing required file: {relative}")

java_files = sorted((ROOT / "src/main/java").rglob("*.java"))
require(bool(java_files), "no production Java sources")
source = "\n".join(path.read_text(encoding="utf-8") for path in java_files)

for token in (
    "net.minecraft.client.",
    "new Thread(",
    "Executors.",
    "Thread.sleep(",
    "GameRules.RULE_MOBGRIEFING",
    "getAllEntities()",
    "saveWithoutId(",
    "serializeNBT()",
):
    require(token not in source, f"forbidden architecture token: {token}")

for token in (
    "EventPriority.HIGHEST",
    "EventPriority.LOWEST",
    "directSource.getType() == EntityType.CREEPER",
    "directSource.getType() == EntityType.FIREBALL",
    "event.getAffectedBlocks().clear()",
    "event.getAffectedEntities().clear()",
    "entity.discard()",
    "HARMLESS_FIREWORK_KEY",
):
    require(token in source, f"missing protection invariant: {token}")

at = (ROOT / "src/main/resources/META-INF/accesstransformer.cfg").read_text(encoding="utf-8")
require("f_32274_" in at, "missing Creeper.DATA_IS_POWERED AT")
require("f_32272_" in at, "missing Creeper.explosionRadius AT")
at_lines = {line.strip() for line in at.splitlines() if line.strip() and not line.lstrip().startswith("#")}
require("public net.minecraft.world.entity.monster.Creeper f_32274_" in at_lines,
        "unexpected Creeper.DATA_IS_POWERED AT declaration")
require("public net.minecraft.world.entity.monster.Creeper f_32272_" in at_lines,
        "unexpected Creeper.explosionRadius AT declaration")
require(len(at_lines) == 2, "Access Transformer must expose only the two required Creeper fields")

metadata = (ROOT / "src/main/templates/META-INF/mods.toml").read_text(encoding="utf-8")
require('displayTest="IGNORE_SERVER_VERSION"' in metadata, "missing server-only display test")

props = (ROOT / "gradle.properties").read_text(encoding="utf-8")
require("minecraft_version_range=[1.20.1,1.20.2)" in props, "Minecraft range is not pinned")
require("forge_version_range=[47.4.10,48)" in props, "Forge range is not pinned")
require("mod_version=1.0.3" in props, "unexpected mod version")

property_values: dict[str, str] = {}
for line in props.splitlines():
    stripped = line.strip()
    if stripped and not stripped.startswith("#") and "=" in stripped:
        key, value = stripped.split("=", 1)
        property_values[key.strip()] = value.strip()

generated_metadata = metadata
for key, value in property_values.items():
    generated_metadata = generated_metadata.replace("${" + key + "}", value)
require("${" not in generated_metadata, "unexpanded placeholder in generated mods.toml")
parsed_metadata = tomllib.loads(generated_metadata)
mod_entries = parsed_metadata.get("mods", [])
require(len(mod_entries) == 1, "generated mods.toml must contain exactly one mod entry")
require(mod_entries[0].get("modId") == "hfc_safe_creeper", "generated mod id mismatch")
require(mod_entries[0].get("version") == "1.0.3", "generated mod version mismatch")
require(mod_entries[0].get("displayTest") == "IGNORE_SERVER_VERSION", "generated server-only display test mismatch")
dependencies = parsed_metadata.get("dependencies", {}).get("hfc_safe_creeper", [])
require(len(dependencies) == 2, "generated mods.toml dependency count mismatch")
require(any(dep.get("modId") == "forge" and dep.get("versionRange") == "[47.4.10,48)" for dep in dependencies),
        "generated Forge dependency range mismatch")
require(any(dep.get("modId") == "minecraft" and dep.get("versionRange") == "[1.20.1,1.20.2)" for dep in dependencies),
        "generated Minecraft dependency range mismatch")

pack_metadata = json.loads((ROOT / "src/main/resources/pack.mcmeta").read_text(encoding="utf-8"))
require(pack_metadata.get("pack", {}).get("pack_format") == 15, "unexpected 1.20.1 resource pack format")

visual_source = (ROOT / "src/main/java/com/kavinshi/atpsafecreeper/service/VisualFireworkService.java").read_text(encoding="utf-8")
match = re.search(r"public static boolean isProtectedVisualFirework\(Entity entity\) \{(.*?)\n    \}", visual_source, re.S)
require(match is not None, "visual firework protection method missing")
require("SafeCreeperConfig" not in match.group(1), "in-flight firework protection must not consult live config")
require("HARMLESS_FIREWORK_KEY" in match.group(1), "harmless snapshot marker is not enforced")

wrapper = ROOT / "gradle/wrapper/gradle-wrapper.jar"
wrapper_hash = hashlib.sha256(wrapper.read_bytes()).hexdigest()
require(wrapper_hash == "2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046",
        f"unexpected Gradle wrapper hash: {wrapper_hash}")
wrapper_props = (ROOT / "gradle/wrapper/gradle-wrapper.properties").read_text(encoding="utf-8")
require("gradle-8.12.1-bin.zip" in wrapper_props, "unexpected Gradle distribution")
require("distributionSha256Sum=8d97a97984f6cbd2b85fe4c60a743440a347544bf18818048e611f5288d46c94" in wrapper_props,
        "missing Gradle distribution checksum")

build_script = (ROOT / "build.gradle").read_text(encoding="utf-8")
for token in (
    "dependsOn tasks.named('check')",
    "dependsOn tasks.named('resetReleaseDirectory')",
    "dependsOn tasks.named('verifyBuiltJar')",
    "dependsOn tasks.named('prepareRelease')",
    "metadata.contains('${')",
):
    require(token in build_script, f"missing fail-closed release gate: {token}")

# Optional: if a CI workflow is present it must publish only the gated release artifacts.
ci = ROOT / ".github/workflows/build.yml"
if ci.is_file():
    ci_text = ci.read_text(encoding="utf-8")
    require("build/release/*.jar" in ci_text, "CI must publish only the gated release JAR")
    require("build/release/*.sha256" in ci_text, "CI must publish the gated checksum")
    require("build/libs/*.jar" not in ci_text, "CI must not publish ordinary build/libs output")

release_bat = (ROOT / "release-check.bat").read_text(encoding="utf-8")
release_sh = (ROOT / "release-check.sh").read_text(encoding="utf-8")
require("%RELEASE_JAR%.sha256" in release_bat, "Windows release gate does not require checksum")
require("$release_jar.sha256" in release_sh, "POSIX release gate does not require checksum")

generated_roots = {"build", ".gradle", "run", ".idea"}
for path in ROOT.rglob("*"):
    relative_path = path.relative_to(ROOT)
    if relative_path.parts and relative_path.parts[0] in generated_roots:
        continue
    relative = relative_path.as_posix()
    require("\x00" not in relative, f"NUL in path: {relative}")
    if path.is_file():
        require(path.suffix != ".class", f"compiled class outside generated directories: {relative}")

print(f"PASS offline source integrity checks={checks}")
print("NOTE Gradle/Forge compilation and dedicated-server testing remain separate required gates.")
