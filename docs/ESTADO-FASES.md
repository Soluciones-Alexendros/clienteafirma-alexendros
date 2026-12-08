# Autofirma comunitaria — estado de fases

**Canónico:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros). El traslado desde `Alexendros/clienteafirma` ya está hecho.  
**Punta de `master`:** `0349be7` (2026-12-08) · **Refresco:** 2026-12-08  
**SDD (candidato comunitario):** [SDD.md](SDD.md) · manifiesto de corte: [corte/MANIFIESTO.md](corte/MANIFIESTO.md) · primer lote: [../tasks/todo.md](../tasks/todo.md)  
**Informe del programa:** [informe-programa-2026-12-07.md](informe-programa-2026-12-07.md)  
**MVP operativo:** [docs/MVP.md](MVP.md) — `bash scripts/mvp.sh`  
**Tareas vivas:** [TASKS.md](TASKS.md) · **Hoja de ruta:** [integration/ROADMAP.md](integration/ROADMAP.md) · **Comparativa CTT:** [COMPARATIVA-FORK-CTT.md](COMPARATIVA-FORK-CTT.md)  
**BouncyCastle en el fork:** integrado en `master` (PR #3); rama histórica `crypto/bouncycastle-jdk18on` ya no es el tip canónico. Ver [W2-BOUNCYCASTLE-PREFLIGHT.md](W2-BOUNCYCASTLE-PREFLIGHT.md).  
**Revisión 360º:** [CODE-REVIEW-360.md](CODE-REVIEW-360.md) — `bash scripts/verify-code-review-360.sh`  
**Revisión 360º R2:** [CODE-REVIEW-360-R2.md](CODE-REVIEW-360-R2.md) — `make review360-r2`  
**Remediación 360º:** [REMEDIATION-360.md](REMEDIATION-360.md) — `make remediation360`  
**XXE (XML malicioso) en el fork:** PR [#4](https://github.com/Alexendros/clienteafirma/pull/4) @ `fee3debe1`  
**Archify vigente (programa 2026-12-07):** [`.archify/20261207-132241-programa-objetivos/`](../.archify/20261207-132241-programa-objetivos/SUITE-SUMMARY.json)  
**Nota Archify histórico:** las suites enlazadas antes de #119 se retiraron del árbol; el mapa canónico actual es el de arriba.  
**Meta histórico:** `Alexendros/Autofirma-2026` ya no existe con ese nombre. No queda pendiente de archivar.  
**Borrador CTT:** [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) abierto; no fusionar — ver informe §4.

| Fase | Estado | Evidencia |
|------|--------|-----------|
| F0 Manifiesto | Hecho | `propuesta-autofirma-2026.md` |
| F1 Línea base 1.9.1 | Hecho | `docs/BASELINE.txt`, `docs/build-f1.log` |
| F2 Vectores | Hecho | `scripts/f2-regression.sh`, `vectors/` |
| F3 Cadena suministro | Hecho | `.github/workflows/` (SHA pins), Renovate, actionlint |
| F4 Inventario cripto | Hecho en el fork | `docs/F4-INVENTARIO-CRIPTO.md` + BC 1.86 en `master` (migración PR #3 a 1.78.1; bump CVE a 1.86); reintegración CTT pendiente (#572/#573) |
| F5 JDK 21 runtime | Hecho | `docs/F5-JDK21.md` |
| F6 Paquetes Linux | Hecho (borrador ampliado) | Release 1.9.1 DEB+JAR; borrador 1.9.2 con RPM/Flatpak/AppImage (#183/#194) |
| F7 Accesibilidad | En curso | `docs/F7-ACCESIBILIDAD.md` (nombres accesibles en integración; sesión Orca #180 pendiente) |
| F8 Trifásico | Hecho | WAR 2.9.1 + `docs/F8-TRIFASICA.md` |
| F9 Integr@/FIRe | Hecho | FIRe OK; Integr@ bloqueado iText HTTP — `docs/F9-INTEGRA-FIRE.md` |
| F10 Upstream | Tabla | `docs/F10-UPSTREAM.md` · borrador [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) |
