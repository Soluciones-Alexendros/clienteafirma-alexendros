# Tareas vivas — Autofirma comunitaria

### Propósito de este documento

- **Objetivos:** Tablero único de trabajo (Hecho / En curso / Pendiente) con criterio comprobable.
- **Estructura:** Bloques por prioridad y por fase F0–F10.
- **Contenido a integrar según contexto:** Actualizar al cerrar PRs o fases. Complementa [ROADMAP](integration/ROADMAP.md) y [ESTADO-FASES](ESTADO-FASES.md).

**Canónico:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros).
**Refresco:** 2026-12-08 · punta `0349be7`. Informe: [informe-programa-2026-12-07.md](informe-programa-2026-12-07.md). Lo abierto está en el hito «Programa vivo».
**Contrato del candidato:** [SDD.md](SDD.md) · corte: [corte/MANIFIESTO.md](corte/MANIFIESTO.md) · checklist: [../tasks/todo.md](../tasks/todo.md).

---

## En curso

_(vacío tras honesty-pass pre-merge #199 — retener; sin promote)_

---

## Hecho (reciente)

| ID | Tarea | Criterio | Evidencia |
|----|-------|----------|-----------|
| T-SDD-HONESTY | Pre-merge #199 | Matriz D1–D10 sin «PASA (parcial)»; `make test`/`test-sdd` ejecuta ensayos SDD; cotejo P09 falla si digests difieren; `discardSession` + almacén en fila; H2 identidad = modelo; clean-code | [MANIFIESTO.md](corte/MANIFIESTO.md) §5f · `Makefile` · `scripts/p09-cotejo-jar-deb.sh` |
| T-SDD-H5.2 | Cierre H5 | Release cancelado documentado; §5f; retener | [MANIFIESTO.md](corte/MANIFIESTO.md) §5f |
| T-SDD-H5-D7 | Trivy DSS busybox | CVE-2026-140044 ≥ `1.37.0-r32` | [47973488717](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973488717) **success** |
| T-SDD-H5-D8 | Suite a11y | `make test-accessibility` PASA; Orca OMITIDO | [F7-ACCESIBILIDAD.md](F7-ACCESIBILIDAD.md) |
| T-SDD-H5-D10 | Digests draft | OMITIDO sin draft | Release [47973365054](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973365054) cancelled |
| T-SDD-H4.1-FIX | StrictSslChecks / validate | `StrictSslChecksTest` + `make validate` verdes | afirma-core SSL · `d32836eb2` |
| T-SDD-H4.1-TAG | Tag `v1.9.2-sdd-h4.1` | Firmado @ `44cb728c3` | tag empujado; Release timeout |
| T-SDD-H4.1-DOC | Dossier §5e/§5f | D1/D2/D7/D8/D10; retener | H4-CANDIDATE + manifiesto |
| T-SDD-H4-PRE | Pre-gates T18/D7/D8 | Prefix install; DSS/SC; a11y | [corte/H4-CANDIDATE.md](corte/H4-CANDIDATE.md) |
| T-SDD-H4-P11 | Freeze + artefactos | Dual build, DEB+PKGBUILD, SBOM, SUMS | `scripts/h4-freeze-and-pregates.sh` |
| T-SDD-H4-DOORS | Matriz D1–D10 | Ligada a digests locales | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5d |
| T-SDD-H4 | Decisión H4 | Retener borrador; sin promote | §5d + H4-CANDIDATE |
| T-SDD-H3-P07 | Recorrido de firma | Búsqueda #566; revisión; resultado por documento | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5c |
| T-SDD-H3-P08 | Diseño + a11y | FlatLaf opt-in #568; acta/suite Orca | [F7-ACCESIBILIDAD.md](F7-ACCESIBILIDAD.md) · §5c |
| T-SDD-H3-P09 | Distribución Linux | JAR/DEB cotejado; Arch=PKGBUILD | `packaging/arch/` · §3/§5c |
| T-SDD-H3-P10 | Sede sintética | Devolución + validación T18 parcial | `portal-prueba` · §5c |
| T-SDD-H3-P14 | Recuperación mínima | SAF accionables + cancelación sin éxito | [corte/P14-SAF-CATALOG.md](corte/P14-SAF-CATALOG.md) |
| T-SDD-H3 | Hito H3 (acta + sede sintética) | Firma/devolución en lab; no sede real | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5c |
| T-SDD-H2-P03a | Fragmentos por sesión | Dos sesiones no mezclan `request`/`toSend` | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5b · `FragmentIsolationTest` |
| T-SDD-H2-P03b | WebSocket v3 con versión negociada | Manager propaga `ProtocolVersion` | §5b · `ProtocolVersionRetentionTest` |
| T-SDD-H2-P03c | Versión sin estático global | `ThreadLocal` en despacho/`finally` | §5b |
| T-SDD-H2-P02 | Identidad hasta autorización | Huella+almacén; T03 contexto/PIN | §5b · `SelectedCertificateIdentityTest` |
| T-SDD-H2-P04 | Fixtures NSS / perfiles | Descubridor nativo-Snap-XDG | §5b · `FirefoxProfilePathDiscoveryTest` |
| T-SDD-H2-P05 | PDF multifirma real | 2–3 firmantes sintéticos; revisión máxima | §5b · `PdfMultiSignerRevisionTest` |
| T-SDD-H2-P06 | Inventario dependencias | SpongyCastle documentado; `make security-material` | [corte/P06-DEPENDENCY-INVENTORY.md](corte/P06-DEPENDENCY-INVENTORY.md) |
| T-SDD-H2 | Hito H2 (tres invariantes) | Identidad, sesiones, PDF revisión máxima | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5b |
| T-SDD-P01 | Manifiesto de corte y tres identidades de versión | SHA, Maven `1.9.2`, legible `1_9_1`, baseline `1.9.1` | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §1–3 |
| T-SDD-P02 | Homónimos + fila omitida en el selector | Alias/huella de la fila visible | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5 |
| T-SDD-P03 | Caracterizar v3 y aislamiento de fragmentos | Socket conserva versión; mezcla documentada | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §4–5 |
| T-SDD-P05 | PDF campos permutados (helper) | Revisión firmada máxima | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5 |
| T-SDD-P06 | Detector PEM benigno/positivo | `make security-material` | [corte/MANIFIESTO.md](corte/MANIFIESTO.md) §5 |
| T-P0 | Alineación de contrato de repositorio | README/SECURITY/CI P0 | PR [#1](https://github.com/Alexendros/clienteafirma/pull/1) |
| T-P1-DOCS | Informes P1 (BC, tests, TLS, roadmap) | Docs bajo `docs/integration/` | PR [#2](https://github.com/Alexendros/clienteafirma/pull/2) |
| T-BC | SpongyCastle → BouncyCastle 1.78.1 + harness | Build + F2 verdes en monorepo | PR [#3](https://github.com/Alexendros/clienteafirma/pull/3) |
| T-XXE | `SecureXmlBuilder` en sinks XML de usuario/servidor | Compila; remediación SEC-007/008 | PR [#4](https://github.com/Alexendros/clienteafirma/pull/4) |
| T-MONO | Absorber Autofirma-2026 como monorepo | `make validate` + MVP + gates 360 | PR [#5](https://github.com/Alexendros/clienteafirma/pull/5) |
| T-F0…T-F6, T-F8, T-F9 | Fases de programa (salvo a11y Orca) | Ver ESTADO-FASES | Docs + scripts en árbol |
| T-A11Y | Nombres accesibles (cert list, PIN, confirm) | Mergeado + CI verde | Rama `a11y/signing-flows` |
| T-TLS | `strictSslChecks` activado por defecto | El código de `master` lo deja a verdadero | Issue [#92](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/92) |
| T-PREFS | Casilla de SSL estricto en Preferencias | `rg -l strictSsl afirma-simple` encuentra la casilla y el test | [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181) cerrada; PR [#190](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/190) |
| T-ORG | Repo transferido a `Soluciones-Alexendros/clienteafirma-alexendros` | Remoto canónico = nueva URL | Transfer completada |
| T-RELEASE | Release v1.9.1-autofirma-alexendros publicado | Tag con DEB, JAR y `SHA256SUMS` | GitHub Release v1.9.1-autofirma-alexendros |
| T-PACK-DEB | DEB, JAR y checksums publicados | Esos tres ficheros están en la release 1.9.1 | Assets de `v1.9.1-autofirma-alexendros` |
| T-DRAFT-192 | Borrador 1.9.2 con AppImage, RPM, Flatpak y firmas | El borrador trae AppImage, RPM, Flatpak, `.asc`, DEB, JAR, SBOM y checksums | `v1.9.2-autofirma-alexendros` sigue en borrador; [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183) cerrada; PR [#194](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/194) |
| T-CI-TESTS | Tests de validación cripto en CI | Job de CI fusionado | PR [#123](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/123) |
| T-CI-RONDA | Borrador de release, Renovate, Scorecard y plantillas | PR fusionados | [#110](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/110)–[#113](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/113), [#117](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/117), [#122](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/122), [#124](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/124) |
| T-CTT-573 | Seguimiento de BouncyCastle en el CTT | La issue upstream está cerrada | [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada; [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) sin fusionar |
| T-JACOCO | Publicar el informe JaCoCo en CI | Un job sube el artefacto `jacoco-afirma-core` | [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182) cerrada; PR [#189](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/189) |
| T-VER-192 | Alinear la versión 1.9.2 | El `pom` raíz y el nombre del DEB dicen 1.9.2 | [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184) cerrada; PR [#192](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/192) |
| T-DSS-LIBFONTENC | Pin `libfontenc` en imagen DSS | Workflow `dss-image` en verde tras el pin | [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186) cerrada; run [46783814188](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/46783814188) |
| T-ARCHIFY | Suite Archify programa 2026-12-07 | Cinco diagramas + SUITE-SUMMARY | [`.archify/20261207-132241-programa-objetivos/`](../.archify/20261207-132241-programa-objetivos/SUITE-SUMMARY.json) |
| T-ARCHIVE | Meta `Alexendros/Autofirma-2026` archivado | El nombre ya no existe | `gh repo view Alexendros/Autofirma-2026` no responde |

---

## Pendiente

| ID | Tarea | Criterio | Notas |
|----|-------|----------|-------|
| T-ORCA | Sesión real con Orca en los 3 flujos | Informe F7 con fecha, persona y resultado | [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180). No bloquea el merge |
| T-OPENPDF | Coordinar PAdES con `openpdf-afirma` | Enlace público y sin fork paralelo | [#185](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/185). F10 AF2026-4 |
| T-CTT-590 | Sustituir el borrador CTT #590 por aportes acotados | PRs temáticos al CTT; F10 actualizado | [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) abierto en borrador; **no fusionar** — ver [informe-programa-2026-12-07.md](informe-programa-2026-12-07.md) §4 |
| T-REL-192-PUB | Publicar 1.9.2 tras revisión humana del borrador | `isDraft=false` con assets revisados | El borrador ya existe; no se publica desde este tablero |

---

## Fases F0–F10 (resumen)

| Fase | Estado tablero | Cómo comprobarlo |
|------|----------------|------------------|
| F0 Manifiesto | Hecho | `propuesta-autofirma-2026.md` |
| F1 Línea base 1.9.1 | Hecho | `docs/BASELINE.txt` |
| F2 Vectores | Hecho | `bash scripts/f2-regression.sh` |
| F3 Cadena de suministro | Hecho | Workflows con SHA pins + `make quality` |
| F4 Cripto | Hecho en fork (BC en `master`) | Inventario + PR #3. [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada; [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) sin fusionar |
| F5 JDK 21 runtime | Hecho (informe) | `docs/F5-JDK21.md` |
| F6 Paquetes Linux | Hecho (borrador ampliado) | Release 1.9.1 DEB; borrador 1.9.2 con RPM/Flatpak/AppImage |
| F7 Accesibilidad | En curso | T-A11Y + T-ORCA |
| F8 Trifásico | Hecho (informe/WAR) | `docs/F8-TRIFASICA.md` |
| F9 Integr@/FIRe | Hecho (con bloqueo Integr@) | `docs/F9-INTEGRA-FIRE.md` |
| F10 Upstream | Tabla viva | [F10-UPSTREAM.md](F10-UPSTREAM.md) · borrador [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) |

---

## Comandos rápidos de verificación

```bash
make validate          # contrato + quality + tests + smoke
make review360-r2      # gates revisión 360 R2
make remediation360    # gates remediación
bash scripts/mvp.sh    # build + F2 + empaquetado best-effort
```
