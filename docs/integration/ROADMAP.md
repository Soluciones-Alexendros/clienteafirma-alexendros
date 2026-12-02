# Hoja de ruta de integración — Autofirma comunitaria

**Fecha de refresco:** 2026-12-01 · **Versión:** 3.2
**Repositorio canónico:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros), rama `master`.

Este documento recoge solo lo que se puede comprobar hoy en `master` o en GitHub. Cada punto marcado como hecho tiene al final una comprobación concreta. Si algo no se puede comprobar, no se da por hecho. El tablero diario está en [TASKS.md](../TASKS.md).

La actualización del 2026-12-01 prevalece sobre el inventario del 2026-11-03 en los puntos que nombra. El trabajo abierto está en las issues #180–#186.

---

## Actualización OT Fase 1 · Cierre (2026-11-03)

La fuente detallada de esta ejecución es [`docs/informe-fase2.md`](../informe-fase2.md). Las secciones posteriores conservan el inventario histórico del 2026-11-01; esta actualización prevalece cuando difieran.

| Etapa | Estado comprobado | Referencia |
| --- | --- | --- |
| E0.1 · Contención de release histórica | Notas y comando preparados; Alejandro aún no los ejecuta | PR #141 |
| E0.3 · Registro de riesgos | H1–H15, ini4j, Dependabot, Scorecard y BinaryArtifacts registrados | PR #140, `docs/RISK-REGISTER.md` |
| E1.1–E1.3 · Gates bloqueantes | Implementados; PR rojo #145 demostró SBOM y `ci-gate` en fallo | PR #144, run 41653635499 |
| E1.4 · Huella Semgrep | Huella de contenido con tests de desplazamiento y cambio | PR #142 |
| E1.5 · Comprobación documental | `check-docs-truth.sh` y notas derivadas del inventario | PR #143 |
| E2.1/E2.2/E2.4/E2.6 · Release fiable | Implementada; firma real pendiente de secreto y entorno protegido | PR #146 |
| E2.7 · Notas = assets | Generador/validador implementado y conectado al workflow de T5 | PR #143 y #146 |
| Retirada ini4j | Exclusión implementada y prueba de proxy verde | PR #138 |
| Dependencias Python CI | Actualización incompatible con el pin de Semgrep; riesgo aceptado y 0 alertas abiertas | PR #139, `docs/dependabot-ci.md` |
| Cierre de la OT | Pendiente de fusiones, release firmada de prueba y PR final | No completado |

E3, E4.2 y E5 continúan fuera de alcance. No se declara ninguna release nueva como validada ni libre de SpongyCastle.

---

## Resumen del estado

| ID | Qué es | Estado real | Dónde se ve |
|----|--------|-------------|-------------|
| P0 | Alineación del repositorio y CI mínima | Hecho | PR #1, `ci.yml` |
| P1-BC | Migración de SpongyCastle a BouncyCastle 1.86 | Hecho en el fork | PR #3 y subida a 1.86. [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada como hecha el 2026-09-30. [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) cerrada sin fusionar |
| P1-TEST | Batería de pruebas de validación en módulos cripto | Hecho | [TEST-PORTING-MAP.md](TEST-PORTING-MAP.md). En CI desde el PR #123 |
| P1-TLS | Comprobaciones SSL estrictas | Hecho a medias | Por defecto activo. Falta la casilla: [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181) |
| P2-A11Y | Nombres accesibles (certificado, PIN, confirmar) | Hecho en `master`; prueba real con lector de pantalla pendiente | [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180) |
| P2-PACK | Empaquetado Linux | DEB publicado. AppImage y firmas en el borrador. Faltan RPM y Flatpak | [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183) |
| P3-ORG | Repositorio dentro de la organización `Soluciones-Alexendros` | Hecho | La URL canónica de arriba |
| P3-ARCHIVE | Retirar el repositorio meta `Alexendros/Autofirma-2026` | Hecho (ya no existe con ese nombre) | Ver criterios |
| P3-TRIPHASE | Servidor trifásico (firma en tres pasos con servidor) | Experimental | Informe F8; no bloquea el núcleo |
| R1 | Ronda 1 de seguridad (zip slip, sincronización con el oficial) | Hecho | PR 105, 106, 107 |
| R2 | Ronda 2 (releases como borrador, Renovate, Scorecard, plantillas) | Hecho | PR 110, 111, 112, 113 y 117 fusionados el 2026-11-01. No hay PRs de `renovate[bot]` |
| REL-1.9.2 | Versión 1.9.2 | El código dice 1.9.2. El borrador antiguo no se rehace | [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184). No se publica |

---

## P1-BC — BouncyCastle (hecho en el fork)

SpongyCastle era una copia antigua de la biblioteca criptográfica BouncyCastle. El fork usa BouncyCastle 1.86 (`jdk18on`) con los mismos formatos de firma. Detalle en [BC-DIFF-ANALYSIS.md](BC-DIFF-ANALYSIS.md), [BC-NOISE-REPORT.md](BC-NOISE-REPORT.md) y [BC-STRATEGY.md](BC-STRATEGY.md).

El oficial no fusionó la PR #573. El trabajo vive en este repositorio.

---

## P1-TLS — Comprobaciones SSL estrictas (hecho a medias)

Lo que hay en `master`:

- La opción de arranque `strictSslChecks` existe (`UrlHttpManagerImpl` y `SslSecurityManager`) y vale `true` por defecto. Con ella activa, el programa nunca desactiva la validación SSL.
- Se puede desactivar con `-DstrictSslChecks=false` si una sede lo necesita.
- Hay un test: `StrictSslChecksTest`.

Lo que **no** hay en `master`:

- Una casilla en Preferencias para cambiarla. Ese trabajo está en la rama `prefs/strict-ssl`, que es anterior a la migración a BouncyCastle. Fusionarla tocaría unos 97 archivos y desharía esa migración. **No se fusiona.** Si se quiere la casilla, se rehace desde cero sobre `master`.

Análisis: [TLS-OVERLAP-ANALYSIS.md](TLS-OVERLAP-ANALYSIS.md).

---

## P2-A11Y — Accesibilidad

- Hecho en `master`: nombres accesibles para la lista de certificados, el campo PIN y el diálogo de confirmar.
- La CI tiene el flujo `accessibility.yml` con dos trabajos: una comprobación de código y otro llamado "Accessibility (Orca GUI - Experimental)", que arranca Orca en una pantalla virtual. Ese segundo trabajo es experimental y no bloquea.
- Pendiente: una sesión real con Orca hecha por una persona y documentada. Hasta entonces no se da por validada la accesibilidad.

---

## P2-PACK — Empaquetado Linux

| Formato | Estado real | Prueba |
|---------|-------------|--------|
| DEB | Funcional | Publicado en la release `v1.9.1-autofirma-alexendros` |
| JAR | Funcional | Publicado en la misma release, con `SHA256SUMS` |
| RPM | Pendiente | Hay ficheros `.spec` en `afirma-simple-installer/linux/`. Ni la release publicada ni el borrador traen un `.rpm` |
| AppImage | En el borrador, no está en la release publicada | El borrador `v1.9.2-autofirma-alexendros` trae `Autofirma-x86_64.AppImage`. No está en la release publicada |
| Flatpak | Pendiente | Solo hay un manifiesto en `packaging/flatpak/` |
| Firmas GPG (`.asc`) en la release | En el borrador, no está en la release publicada | El borrador `v1.9.2-autofirma-alexendros` trae `.asc`. No está en la release publicada |

Las notas del borrador las genera `scripts/ci/release_notes.py` a partir de los ficheros que de verdad se adjuntan. RPM y Flatpak siguen fuera: [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183).

---

## Ronda 1 de seguridad (hecho)

- **Zip slip corregido (PR 105, fusionado).** Las 6 alertas de extracción insegura de ZIP se cerraron. Hay una única utilidad común: `afirma-core/.../misc/ZipSecurePaths.java`.
- **Sincronización con el oficial (PR 106 y 107, fusionados).** Se trajeron 3 cambios del oficial (NSS y paquete DEB). El registro está en [upstream-sync.md](../upstream-sync.md), incluida la diferencia deliberada en `KeyStoreUtilities`.

## Ronda 2 (fusionada el 2026-11-01)

| PR | Qué hace | Estado |
|----|----------|--------|
| 110 | Las releases se crean como borrador | Fusionado. `release.yml` llama a `gh release create --draft` |
| 111 | Configuración de Renovate afinada | Fusionado. No hay PRs de `renovate[bot]`; instalar la app sigue siendo una decisión de la organización |
| 112 | OpenSSF Scorecard en CI | Fusionado. Existe `.github/workflows/scorecard.yml` |
| 113 | Plantilla de PR con lista de seguridad | Fusionado |
| 117 | Plantilla de issue para alertas de seguridad (sustituye al PR 91) | Fusionado. El PR 91 se cerró sin fusionar |

**Cobertura JaCoCo:** el plugin está en el `pom.xml` raíz y el umbral de `afirma-core` entró con el PR #122. Ningún workflow publica el informe. Sigue en [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182).

**Versión 1.9.2:** el `pom.xml` raíz está en 1.9.2 y `scripts/f6-package-linux.sh` nombra el DEB `autofirma-2026_1.9.2_all.deb`. El borrador ya subido el 2026-11-03 sigue con los ficheros viejos hasta que se reconstruya, y no se publica. [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184).

---

## Próximos pasos

Comprobado el 2026-12-01.

| Orden | Qué hay que hacer | Cierre comprobable | Estado |
|---:|---|---|---|
| 1 | Fusionar PR 110, 111, 112, 113 y 117 | `gh pr view <n> --json state` devuelve `MERGED` | Hecho el 2026-11-01 |
| 2 | Cerrar PR 91 sin fusionar | `mergedAt` vacío y estado `CLOSED` | Hecho |
| 3 | Sacar 1.9.2 como borrador | `gh release view v1.9.2-autofirma-alexendros --json isDraft` devuelve `true` | Hecho. El código no coincide: [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184) |
| 4 | Decidir si se instala la app de Renovate | Aparecen PRs de `renovate[bot]` | Pendiente. No hay ninguno. No se instala desde esta puesta al día |
| 5 | Notas que solo anuncian lo adjunto | `scripts/ci/release_notes.py` contrasta las notas con los ficheros | Hecho en el generador. El borrador 1.9.2 lista los ficheros que trae |
| 6 | RPM y Flatpak | Una release, aunque siga en borrador, trae `.rpm` y Flatpak | Pendiente [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183). AppImage y `.asc` ya están en el borrador |
| 7 | Publicar el informe JaCoCo en CI | Hay un artefacto de cobertura | Pendiente [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182) |
| 8 | Sesión real con Orca documentada | Documento F7 con fecha y resultado | Pendiente [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180) |
| 9 | Casilla de SSL estricto en Preferencias, rehecha sobre `master` | `rg -l strictSsl afirma-simple` encuentra `HttpManager` y el test. `prefs/strict-ssl` no se fusiona | Hecho. La casilla ya era «Aceptar sólo conexiones con sitios seguros»; ahora escribe `strictSslChecks` con nombre accesible y test |
| 10 | El job programado DSS image termina en verde | La ejecución programada queda en `success` | Pendiente [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186) |

No se reescribe el historial y no se publica ninguna release sin borrador previo.

---

## Criterios de éxito (comprobables)

Cada punto lleva el comando y el resultado esperado. Se ejecutan en un clon de `master`.

- [x] **BouncyCastle en uso:** `rg '^import org\.spongycastle' --type java` → sin resultados (el nombre solo queda en comentarios).
- [x] **SSL estricto por defecto:** `rg -n 'JAVA_PARAM_STRICT_SSL_CHECKS, Boolean.TRUE' afirma-core/src/main/java` → aparece en `UrlHttpManagerImpl` y `SslSecurityManager`.
- [x] **Casilla de SSL estricto en Preferencias:** `rg -l strictSsl afirma-simple` encuentra `HttpManager.java` y `StrictSslChecksPreferenceTest.java`. La casilla es «Aceptar sólo conexiones con sitios seguros». `prefs/strict-ssl` no se fusiona. Issue [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181).
- [x] **Zip slip unificado:** `rg -l ZipSecurePaths --type java` → incluye `afirma-core/src/main/java/es/gob/afirma/core/misc/ZipSecurePaths.java`; `gh api repos/Soluciones-Alexendros/clienteafirma-alexendros/code-scanning/alerts?state=open` → ninguna alerta de zip slip.
- [x] **Sincronización con el oficial registrada:** existe `docs/upstream-sync.md`.
- [x] **Repositorio en la organización:** `gh repo view Soluciones-Alexendros/clienteafirma-alexendros` → responde.
- [x] **Meta antiguo retirado:** `gh repo view Alexendros/Autofirma-2026` → no existe.
- [ ] **CI de `master` en verde:** `gh run list -b master -L 5` incluye el fallo programado de DSS image del 2026-11-30 ([ejecución 46423796551](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/46423796551)). Issue [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186).
- [x] **Releases como borrador:** `rg -n -- '--draft' .github/workflows/release.yml` encuentra la bandera en `gh release create`. El borrador `v1.9.2-autofirma-alexendros` tiene `isDraft=true`.
- [x] **Scorecard:** existe `.github/workflows/scorecard.yml` (PR #112, fusionado).
- [ ] **Renovate activo:** hay PRs de `renovate[bot]`. Hoy no hay ninguno. La configuración está fusionada (#111); instalar la app no se decide aquí.
- [ ] **Paquetes:** la release publicada trae `.deb` y no trae `.rpm` ni Flatpak. El borrador 1.9.2 trae `.AppImage` y `.asc`, y tampoco trae `.rpm` ni Flatpak. Issue [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183).
- [ ] **Cobertura en CI:** `rg -n jacoco .github/workflows` → hoy sin resultados. Issue [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182).
- [x] **Versión 1.9.2:** `rg -m1 '<version>' pom.xml` → `1.9.2`. El DEB que construye el script lleva esa versión en el nombre. El borrador ya subido no se rehace en este cambio. Issue [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184).

---

## Riesgos

| Riesgo | Probabilidad | Impacto | Qué lo reduce |
|--------|--------------|---------|---------------|
| Incompatibilidad con la API de BouncyCastle | Media | Alta | Vectores F2 y pruebas de validación |
| Fusionar por error `prefs/strict-ssl` y deshacer la migración | Media | Alta | No se fusiona; se rehace sobre `master` |
| Conflictos al traer cambios del oficial | Alta | Media | Registro en `upstream-sync.md` |
| Notas de release que prometen paquetes que no se publican | Baja | Media | `scripts/ci/release_notes.py` solo lista los ficheros adjuntos |
| Retraso del empaquetado RPM y Flatpak | Alta | Baja | No bloquea el núcleo. AppImage y `.asc` ya están en el borrador 1.9.2 |

---

## Fase 1 — Base sólida (avance 2026-11-01)

- Tests cripto en CI: PR #123, fusionado el 2026-11-01. `make test` incluye core y los módulos `afirma-crypto-*`.
- Umbral JaCoCo afirma-core: 14 % (PR #122, fusionado). El informe aún no se publica en CI ([#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182)).
- SECURITY.md con plazos de respuesta (PR #120, fusionado).
- Sync con el oficial documentado (PR #121, fusionado).
- Limpieza de `.archify` (PR #119, fusionado).
- Releases firmadas: PR #124, fusionado el 2026-11-01.
- Renovate reordenado (PR #111, fusionado). No hay PRs de `renovate[bot]`.
- Scorecard: PR #112, fusionado.
- Plantillas PR/issue: PR #113 y #117, fusionados. El PR #91 se cerró sin fusionar.
- Protección de ramas verificada (rulesets 26286141 y 26288299).
