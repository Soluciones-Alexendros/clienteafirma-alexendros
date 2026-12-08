#!/usr/bin/env bash
# P10 / T18 parcial: comprueba que la sede sintética declara id + devolución + validación en HTML
# y ejecuta interop-selftest si Make lo permite. No acredita sede real.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PORTAL="$ROOT/packaging/portal-prueba/index.html"
echo "PORTAL=$PORTAL"
test -f "$PORTAL"
grep -q 'txid' "$PORTAL"
grep -q 'simulateReturn' "$PORTAL"
grep -q 'signatureRef' "$PORTAL"
grep -q 'RETURNED' "$PORTAL"
echo "PASA: portal sintético con id + devolución + validación de registro"
if [[ -f "$ROOT/Makefile" ]] && grep -q 'interop-selftest' "$ROOT/Makefile"; then
  if make -C "$ROOT" interop-selftest; then
    echo "PASA: make interop-selftest"
  else
    echo "OMITIDO/FALLA: make interop-selftest (ver log; D3–D5 no PASA)"
  fi
else
  echo "OMITIDO: target interop-selftest no encontrado"
fi
