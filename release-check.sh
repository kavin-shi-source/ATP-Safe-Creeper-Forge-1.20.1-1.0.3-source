#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"

echo '[1/3] Verifying source invariants...'
python3 tools/verify_source.py

echo '[2/3] Running real Gradle, Forge API, Access Transformer, JUnit and JAR gates...'
./gradlew clean check build --no-daemon

release_jar='build/release/hfc_safe_creeper-1.20.1-1.0.3.jar'
if [ ! -f "$release_jar" ]; then
  echo "Expected verified JAR is missing: $release_jar" >&2
  exit 1
fi
if [ ! -f "$release_jar.sha256" ]; then
  echo "Expected checksum is missing: $release_jar.sha256" >&2
  exit 1
fi

echo '[3/3] Release artifact prepared.'
echo "Verified JAR: $release_jar"
echo "Checksum: $release_jar.sha256"
