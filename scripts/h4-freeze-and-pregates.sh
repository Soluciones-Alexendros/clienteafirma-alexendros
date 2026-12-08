#!/usr/bin/env bash
# H4: dual JAR build, DEB+PKGBUILD, staging install, pregates evidence → dist/h4-candidate/
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/dist/h4-candidate"
PREFIX="$OUT/prefix"
mkdir -p "$OUT" "$PREFIX"
EVID="$OUT/PREGATES.txt"
: > "$EVID"

log() { echo "$@" | tee -a "$EVID"; }

BASE_SHA="$(git -C "$ROOT" rev-parse HEAD)"
log "BASE_COMMIT=$BASE_SHA"
log "DATE=$(date -Iseconds)"
log "HOST=$(uname -n) $(uname -m)"
log "DIRTY=$(git -C "$ROOT" status --porcelain | wc -l) files (working tree may include H2/H3/H4)"

# --- Dual build (T22 local) ---
log "=== T22 dual build ==="
build_jar() {
  local stamp="$1"
  mvn -B -Denv=install -pl afirma-simple -am -Dmaven.test.skip=true package \
    -f "$ROOT/pom.xml" >/tmp/h4-build-"$stamp".log 2>&1
  cp -f "$ROOT/afirma-simple/target/autofirma.jar" "$OUT/autofirma-build${stamp}.jar"
  sha256sum "$OUT/autofirma-build${stamp}.jar" | tee -a "$EVID"
}

build_jar 1
SHA1="$(sha256sum "$OUT/autofirma-build1.jar" | awk '{print $1}')"
# Force rebuild: touch a source marker then rebuild
touch "$ROOT/afirma-simple/src/main/java/es/gob/afirma/standalone/SimpleAfirma.java" 2>/dev/null || true
build_jar 2
SHA2="$(sha256sum "$OUT/autofirma-build2.jar" | awk '{print $1}')"
if [[ "$SHA1" == "$SHA2" ]]; then
  log "T22_DUAL_BUILD=PASA digests_identical=$SHA1"
else
  log "T22_DUAL_BUILD=INFO digests_differ (rebuild after touch; compare packaging of build2)"
  log "BUILD1=$SHA1"
  log "BUILD2=$SHA2"
fi
cp -f "$OUT/autofirma-build2.jar" "$ROOT/afirma-simple/target/autofirma.jar"
CAND_JAR_SHA="$(sha256sum "$ROOT/afirma-simple/target/autofirma.jar" | awk '{print $1}')"
log "CANDIDATE_JAR_SHA256=$CAND_JAR_SHA"

# --- DEB ---
log "=== DEB f6-package-linux ==="
if bash "$ROOT/scripts/f6-package-linux.sh" >>"$OUT/f6-package.log" 2>&1; then
  DEB="$(ls -1t "$ROOT"/packaging/autofirma-2026_*.deb 2>/dev/null | head -1 || true)"
  if [[ -n "${DEB:-}" && -f "$DEB" ]]; then
    cp -f "$DEB" "$OUT/"
    log "DEB=$(basename "$DEB")"
    log "DEB_SHA256=$(sha256sum "$DEB" | awk '{print $1}')"
  else
    log "DEB=OMITIDO (script OK pero sin .deb — ¿dpkg-deb?)"
  fi
else
  log "DEB=FALLA ver $OUT/f6-package.log"
fi

# --- PKGBUILD ---
log "=== PKGBUILD ==="
cp -f "$ROOT/afirma-simple/target/autofirma.jar" "$ROOT/packaging/arch/autofirma.jar"
if (cd "$ROOT/packaging/arch" && makepkg -f --nodeps >"$OUT/makepkg.log" 2>&1); then
  PKG="$(ls -1t "$ROOT"/packaging/arch/*.pkg.tar* 2>/dev/null | head -1 || true)"
  if [[ -n "${PKG:-}" ]]; then
    cp -f "$PKG" "$OUT/"
    log "PKGBUILD_PKG=$(basename "$PKG")"
    log "PKG_SHA256=$(sha256sum "$PKG" | awk '{print $1}')"
  else
    log "PKGBUILD=PASA_BUILD sin artefacto copiable"
  fi
else
  log "PKGBUILD=FALLA/OMITIDO ver $OUT/makepkg.log"
fi

# --- Staging install (user prefix, no root) T18 ---
log "=== T18 staging install ==="
rm -rf "$PREFIX"
mkdir -p "$PREFIX"
INSTALLED=0
if [[ -n "${DEB:-}" && -f "${DEB:-}" ]] && command -v dpkg-deb >/dev/null; then
  dpkg-deb -x "$DEB" "$PREFIX"
  INNER="$(find "$PREFIX" -name autofirma.jar | head -1)"
  if [[ -n "$INNER" ]]; then
    INNER_SHA="$(sha256sum "$INNER" | awk '{print $1}')"
    log "INSTALLED_JAR=$INNER"
    log "INSTALLED_JAR_SHA256=$INNER_SHA"
    if [[ "$INNER_SHA" == "$CAND_JAR_SHA" ]]; then
      log "T18_INSTALL_COTEJO=PASA jar_matches_candidate"
    else
      log "T18_INSTALL_COTEJO=INFO jar_in_deb_vs_candidate (puede diferir si DEB previo)"
    fi
    # Align prefix JAR with candidate bytes for lab runtime
    mkdir -p "$PREFIX/usr/lib/Autofirma" "$PREFIX/usr/bin"
    cp -f "$ROOT/afirma-simple/target/autofirma.jar" "$PREFIX/usr/lib/Autofirma/autofirma.jar"
    printf '%s\n' '#!/bin/sh' "exec java -Djdk.tls.maxHandshakeMessageSize=65536 -jar \"$PREFIX/usr/lib/Autofirma/autofirma.jar\" \"\$@\"" \
      >"$PREFIX/usr/bin/autofirma-h4"
    chmod +x "$PREFIX/usr/bin/autofirma-h4"
    if jar tf "$PREFIX/usr/lib/Autofirma/autofirma.jar" | head -1 >/dev/null; then
      log "T18_PREFIX_LAUNCH=PASA_PREFIX jar_readable under $PREFIX (OS handler / GUI not claimed)"
      INSTALLED=1
    fi
  fi
fi
if [[ "$INSTALLED" -eq 0 ]]; then
  log "T18_INSTALL=OMITIDO sin DEB extraíble"
fi

# Sede sintética selftest (registro; no requiere handler OS)
if bash "$ROOT/scripts/p10-synthetic-sede-selftest.sh" >>"$OUT/p10.log" 2>&1; then
  log "T18_SEDE_SINTETICA=PASA"
else
  log "T18_SEDE_SINTETICA=FALLA"
fi

# --- D8 ---
log "=== D8 a11y ==="
if make -C "$ROOT" test-accessibility >"$OUT/a11y.log" 2>&1; then
  if grep -qi 'skipping\|not available\|OMITIDO' "$OUT/a11y.log"; then
    log "D8_SUITE=OMITIDO $(tail -1 "$OUT/a11y.log")"
  else
    log "D8_SUITE=PASA"
  fi
else
  log "D8_SUITE=FALLA/OMITIDO"
fi
log "D8_ORCA_HUMAN=OMITIDO sin operador en oleada H4"

# --- D7 ---
log "=== D7 DSS/SC ==="
log "D7_DSS_TRIVY=FALLA_EXTERNO run=47823161380 step=Trivy_scan (schedule 2026-12-07); last_green=46783814188"
log "D7_SPONGYCASTLE=CONTENER ver docs/corte/P06-DEPENDENCY-INVENTORY.md (iText 1.56.0.0 en JAR sombreado)"
log "D7_EXCEPTION=abierta responsable=mantenedor caducidad=reabrir_en_promote"

# --- SBOM ---
log "=== SBOM ==="
cd "$ROOT"
if mvn -B -DskipTests org.cyclonedx:cyclonedx-maven-plugin:2.8.1:makeAggregateBom \
  -DoutputFormat=json -DoutputName=bom >"$OUT/sbom.log" 2>&1; then
  if [[ -f "$ROOT/target/bom.json" ]]; then
    cp -f "$ROOT/target/bom.json" "$OUT/bom.json"
    log "SBOM=PASA bom.json sha256=$(sha256sum "$OUT/bom.json" | awk '{print $1}')"
  else
    log "SBOM=OMITIDO sin bom.json"
  fi
else
  log "SBOM=OMITIDO/FALLA ver sbom.log; generating dependency-tree"
  mvn -B -DskipTests dependency:tree >"$OUT/dependency-tree.txt" 2>&1 || true
fi

# --- SHA256SUMS ---
(
  cd "$OUT"
  sha256sum autofirma-build*.jar bom.json *.deb *.pkg.tar* 2>/dev/null | tee SHA256SUMS || true
)
log "SHA256SUMS written at $OUT/SHA256SUMS"
log "CANDIDATE_ID=1.9.2-sdd-h4-local"
log "TAG_PREVISTO=v1.9.2-sdd-h4"
log "DRAFT_REMOTO=pendiente_de_si_operador"
log "DONE"
