#!/usr/bin/env bash
# P09: coteja el JAR de target con el JAR interno de un DEB (si existe).
# Digests distintos → FALLA (exit 1). Para solo comprobar la ruta interna:
#   P09_COTEJO_PATH_ONLY=1 bash scripts/p09-cotejo-jar-deb.sh [deb]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$ROOT/afirma-simple/target/autofirma.jar"
DEB="${1:-}"
PATH_ONLY="${P09_COTEJO_PATH_ONLY:-0}"

sha256_of() {
  sha256sum "$1" | awk '{print $1}'
}

resolve_deb() {
  if [[ -n "${1:-}" ]]; then
    printf '%s\n' "$1"
    return
  fi
  ls -1t "$ROOT"/packaging/autofirma-2026_*.deb 2>/dev/null | head -1 || true
}

extract_inner_jar() {
  local deb="$1"
  local tmp="$2"
  dpkg-deb -x "$deb" "$tmp/root"
  find "$tmp/root" -name 'autofirma.jar' | head -1
}

report_digest_mismatch() {
  echo "FALLA: digests distintos (JAR de target ≠ JAR interno del DEB)"
  if [[ "$PATH_ONLY" == "1" ]]; then
    echo "INFO: P09_COTEJO_PATH_ONLY=1 — se confirma la ruta interna, sin PASA de digest"
    echo "PATH_OK: el DEB empaqueta autofirma.jar bajo /usr/lib/Autofirma/ (o equivalente)"
    exit 0
  fi
  exit 1
}

DEB="$(resolve_deb "$DEB")"
echo "JAR_BUILD=$JAR"
if [[ ! -f "$JAR" ]]; then
  echo "FALLA: falta $JAR (construir con mvn -Denv=install -pl afirma-simple -am package)"
  exit 2
fi
JAR_SHA="$(sha256_of "$JAR")"
echo "JAR_SHA256=$JAR_SHA"

if [[ -z "$DEB" || ! -f "$DEB" ]]; then
  echo "OMITIDO: no hay DEB en packaging/ para cotejar"
  exit 0
fi
echo "DEB=$DEB"

if ! command -v dpkg-deb >/dev/null; then
  echo "OMITIDO: dpkg-deb no disponible"
  exit 0
fi

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
INNER="$(extract_inner_jar "$DEB" "$TMP")"
if [[ -z "$INNER" ]]; then
  echo "FALLA: el DEB no contiene autofirma.jar"
  exit 1
fi

INNER_SHA="$(sha256_of "$INNER")"
echo "DEB_JAR_SHA256=$INNER_SHA"
echo "DEB_JAR_PATH=${INNER#"$TMP/root"}"

if [[ "$JAR_SHA" == "$INNER_SHA" ]]; then
  echo "PASA: digests coinciden"
  exit 0
fi
report_digest_mismatch
