# Riesgo aceptado: dependencias Python de Semgrep en CI

Fecha de aceptación: 2026-11-03.  
Última revisión: 2026-12-08.  
Responsable: Alejandro.  
Ámbito: únicamente `requirements/ci-semgrep.in` y `requirements/ci-semgrep.txt`.

## Decisión

Se aceptan temporalmente un aviso alto (`mcp`) y uno medio (`wcmatch`) que
Semgrep sigue fijando en el árbol de CI (cuatro alertas Dependabot al duplicarse
entre `.in` y `.txt`). A 2026-12-08 no existe ninguna versión publicada de
Semgrep que admita las versiones corregidas:

- `semgrep` `1.188.0` (última estable en PyPI y GitHub, 2026-12-02) exige
  exactamente `mcp==1.29.0`; la corrección es `1.30.0`.
- Todas las versiones 1.x de `semgrep` publicadas hasta `1.188.0` exigen
  `wcmatch~=8.3` (resuelto a `8.5.2`); la corrección es `11.2`.
- La excepción de `opentelemetry-api` queda **cerrada**: con Semgrep `1.188.0`
  el lock resuelve `opentelemetry-api==1.45.3` (≥ `1.45.2`).
- Seguimiento upstream: [semgrep#11992](https://github.com/semgrep/semgrep/issues/11992)
  y [semgrep#12057](https://github.com/semgrep/semgrep/pull/12057) (`mcp`),
  [semgrep#12098](https://github.com/semgrep/semgrep/issues/12098) (`wcmatch`) y
  [semgrep#12018](https://github.com/semgrep/semgrep/issues/12018) (bloqueo
  general de Dependabot). Ninguno está fusionado.

`pip install --dry-run semgrep==1.188.0 mcp==1.30.0 wcmatch==11.2` y
`pip-compile --generate-hashes` con esos pins fallan con
`ResolutionImpossible: semgrep 1.188.0 depends on mcp==1.29.0`. Por ello se
conserva el lock con hashes, sin forzar versiones incompatibles ni omitir la
verificación (`--no-deps`/`--override`), que la política del repositorio
prohíbe.

## Justificación y límites

Las dependencias solo se instalan en un runner efímero para ejecutar
`semgrep scan` sobre el código del repositorio. CI no expone un servidor MCP ni
utiliza los transports cliente/servidor afectados, y no aplica patrones
`wcmatch` multi-estrella sobre nombres no confiables fuera del propio Semgrep.
No hay credenciales de producción ni datos reales en estos tests. Esto reduce
la exposición, pero no elimina la vulnerabilidad de los paquetes; por eso las
alertas se documentan como **riesgo tolerable**, no como corregidas. No se
descartan alertas en esta revisión.

| Alertas `.in` / `.txt` | Paquete | Aviso | Versión corregida | Motivo de aceptación |
| --- | --- | --- | --- | --- |
| 25 / 23 | `mcp 1.29.0` (high) | GHSA-qx49-fqc8-xw99 · CVE-2026-115563 | 1.30.0 | Cliente OAuth MCP podría enviar credenciales a un AS elegido por el servidor; CI no usa ese flujo OAuth. |
| 26 / 24 | `wcmatch 8.5.2` (medium) | GHSA-53pm-wgxf-c6qf · CVE-2026-132276 | 11.2 | ReDoS polinómico con patrones multi-`*`; Semgrep fija `wcmatch~=8.3`. |

### Excepción cerrada

| Alertas `.in` / `.txt` | Paquete | Aviso | Estado |
| --- | --- | --- | --- |
| 22 / 21 | `opentelemetry-api` | GHSA-mf5v-w3w3-f6cg · CVE-2026-126360 | Cerrada en el lock con `opentelemetry-api==1.45.3` (Semgrep `1.188.0`). |

## Revalidación 2026-12-08

- PyPI y GitHub confirman que `1.188.0` es la última versión estable de Semgrep;
  su metadata mantiene `mcp==1.29.0` y `wcmatch~=8.3`.
- El lock actual (`mcp==1.29.0`, `wcmatch==8.5.2`) instala con
  `pip install --require-hashes` en Python 3.14 y `semgrep --version` devuelve
  `1.188.0`.
- Una prueba con overrides (`uv pip install semgrep==1.188.0` con
  `mcp==1.30.0` y `wcmatch==11.2`) arranca y devuelve `1.188.0`; sugiere que
  solo la metadata bloquea, pero no se adopta porque exige saltarse el resolver.
- `semgrep-core` aborta con señal `-11` en este host incluso con el lock
  canónico, así que el `semgrep scan` local no es concluyente; el job de CI
  (`codeql-semgrep.yml` y `semgrep-diff-gate`) es la verificación válida.

## Revisión y salida

Revisar en cuanto Semgrep publique una versión compatible con `mcp>=1.30.0` y
`wcmatch>=11.2`, y como máximo el 2027-02-03. La excepción se retira al
regenerar el lock con esas cotas, instalar con `--require-hashes` y ejecutar
Semgrep correctamente; hasta entonces las alertas #23–#26 permanecen abiertas y
no se descartan. Este registro se incorpora al inventario general de
`docs/RISK-REGISTER.md`.

## Verificación del lock

```bash
# Debe fallar mientras upstream mantenga los pins; si resuelve, ya se puede subir el lock.
pip install --dry-run semgrep==1.188.0 mcp==1.30.0 wcmatch==11.2
pip-compile -P semgrep==1.188.0 \
  -P opentelemetry-api \
  -P opentelemetry-sdk \
  -P opentelemetry-exporter-otlp-proto-http \
  -P opentelemetry-instrumentation-requests \
  -P opentelemetry-instrumentation-threading \
  -P opentelemetry-instrumentation-logging \
  --generate-hashes \
  --output-file=requirements/ci-semgrep.txt \
  requirements/ci-semgrep.in
python3.14 -m venv /tmp/clienteafirma-semgrep-venv
/tmp/clienteafirma-semgrep-venv/bin/pip install \
  --require-hashes -r requirements/ci-semgrep.txt
/tmp/clienteafirma-semgrep-venv/bin/semgrep --version
```
