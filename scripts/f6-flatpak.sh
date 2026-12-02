#!/usr/bin/env bash
# Construye un Flatpak a partir del JAR de afirma-simple. No lo publica.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$ROOT/afirma-simple/target/autofirma.jar"
MANIFEST="$ROOT/packaging/flatpak/org.autofirma.Autofirma2026.yml"
test -f "$JAR"
command -v flatpak-builder >/dev/null
APP_ID=es.gob.afirma.Autofirma2026
WORK="$ROOT/packaging/flatpak-build"
REPO="$ROOT/packaging/flatpak-repo"
OUT="$ROOT/packaging/${APP_ID}.flatpak"
rm -rf "$WORK" "$REPO"
flatpak-builder --user --disable-rofiles-fuse --force-clean --repo="$REPO" "$WORK" "$MANIFEST"
flatpak build-bundle "$REPO" "$OUT" "$APP_ID"
echo "FLATPAK: $OUT"
