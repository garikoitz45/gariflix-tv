#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"
mkdir -p dist
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle no está instalado. Instala Gradle/Android Studio y vuelve a ejecutar este script." >&2
  exit 2
fi
echo "== Android TV release =="
(cd android-tv && gradle :app:assembleRelease)
cp android-tv/app/build/outputs/apk/release/app-release.apk dist/Garyflix-release.apk

echo "== Desktop =="
if [ ! -d desktop/node_modules ]; then (cd desktop && npm install); fi
(cd desktop && npm run dist)

echo "Artefactos en dist/"
ls -lh dist/
