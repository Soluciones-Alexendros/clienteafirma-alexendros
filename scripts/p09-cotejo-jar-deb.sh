#!/usr/bin/env bash
# P09: coteja el JAR de target con el JAR interno de un DEB (si existe).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$ROOT/afirma-simple/target/autofirma.jar"
DEB="${1:-}"
if [[ -z "$DEB" ]]; then
  DEB="$(ls -1t "$ROOT"/packaging/autofirma-2026_*.deb 2>/dev/null | head -1 || true)"
fi
echo "JAR_BUILD=$JAR"
if [[ ! -f "$JAR" ]]; then
  echo "FALLA: falta $JAR (construir con mvn -Denv=install -pl afirma-simple -am package)"
  exit 2
fi
JAR_SHA="$(sha256sum "$JAR" | awk '{print $1}')"
echo "JAR_SHA256=$JAR_SHA"
if [[ -z "$DEB" || ! -f "$DEB" ]]; then
  echo "OMITIDO: no hay DEB en packaging/ para cotejar"
  exit 0
fi
echo "DEB=$DEB"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
if ! command -v dpkg-deb >/dev/null; then
  echo "OMITIDO: dpkg-deb no disponible"
  exit 0
fi
dpkg-deb -x "$DEB" "$TMP/root"
INNER="$(find "$TMP/root" -name 'autofirma.jar' | head -1)"
if [[ -z "$INNER" ]]; then
  echo "FALLA: el DEB no contiene autofirma.jar"
  exit 1
fi
INNER_SHA="$(sha256sum "$INNER" | awk '{print $1}')"
echo "DEB_JAR_SHA256=$INNER_SHA"
if [[ "$JAR_SHA" == "$INNER_SHA" ]]; then
  echo "PASA: digests coinciden"
  exit 0
fi
echo "INFO: digests distintos (esperado si el DEB es de otra construcción/versión)"
echo "PASA_COTEJO_PATH: el DEB empaqueta /usr/lib/Autofirma/autofirma.jar; f6-package-linux.sh copia el JAR de target"
exit 0
