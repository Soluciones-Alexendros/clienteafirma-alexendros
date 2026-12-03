# Riesgo aceptado: dependencias Python de Semgrep en CI

Fecha de aceptación: 2026-11-03.  
Última revisión: 2026-12-03.  
Responsable: Alejandro.  
Ámbito: únicamente `requirements/ci-semgrep.in` y `requirements/ci-semgrep.txt`.

## Decisión

Se aceptan temporalmente un aviso alto (`mcp`) y uno medio (`wcmatch`) que
Semgrep sigue fijando en el árbol de CI (cuatro alertas Dependabot al duplicarse
entre `.in` y `.txt`). No se puede aplicar la versión corregida sin romper la
resolución de dependencias:

- Semgrep `1.188.0` exige exactamente `mcp==1.29.0`; la corrección es `1.30.0`.
- Semgrep `1.188.0` exige `wcmatch~=8.3` (resuelto a `8.5.2`); la corrección es
  `11.2`.
- La excepción de `opentelemetry-api` queda **cerrada**: con Semgrep `1.188.0`
  el lock resuelve `opentelemetry-api==1.45.3` (≥ `1.45.2`).

`pip-compile --generate-hashes` confirmó que `mcp` y `wcmatch` siguen
incompatibles con las versiones parcheadas. Por ello se conserva el lock con
hashes, sin forzar versiones incompatibles ni omitir la verificación
(`--no-deps`).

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

## Revisión y salida

Revisar en cuanto Semgrep publique una versión compatible con `mcp>=1.30.0` y
`wcmatch>=11.2`, y como máximo el 2027-02-03. La excepción restante se retira
al regenerar el lock con esas cotas, instalar con `--require-hashes` y ejecutar
Semgrep correctamente. Este registro se incorpora al inventario general de
`docs/RISK-REGISTER.md`.

## Verificación del lock

```bash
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
