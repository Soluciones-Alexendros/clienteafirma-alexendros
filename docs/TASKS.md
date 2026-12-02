# Tareas vivas — Autofirma comunitaria

### Propósito de este documento

- **Objetivos:** Tablero único de trabajo (Hecho / En curso / Pendiente) con criterio comprobable.
- **Estructura:** Bloques por prioridad y por fase F0–F10.
- **Contenido a integrar según contexto:** Actualizar al cerrar PRs o fases. Complementa [ROADMAP](integration/ROADMAP.md) y [ESTADO-FASES](ESTADO-FASES.md).

**Canónico:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros).
**Refresco:** 2026-12-01. Lo abierto está en el hito «Programa vivo». No hay nada en curso.

---

## Hecho (reciente)

| ID | Tarea | Criterio | Evidencia |
|----|-------|----------|-----------|
| T-P0 | Alineación de contrato de repositorio | README/SECURITY/CI P0 | PR [#1](https://github.com/Alexendros/clienteafirma/pull/1) |
| T-P1-DOCS | Informes P1 (BC, tests, TLS, roadmap) | Docs bajo `docs/integration/` | PR [#2](https://github.com/Alexendros/clienteafirma/pull/2) |
| T-BC | SpongyCastle → BouncyCastle 1.78.1 + harness | Build + F2 verdes en monorepo | PR [#3](https://github.com/Alexendros/clienteafirma/pull/3) |
| T-XXE | `SecureXmlBuilder` en sinks XML de usuario/servidor | Compila; remediación SEC-007/008 | PR [#4](https://github.com/Alexendros/clienteafirma/pull/4) |
| T-MONO | Absorber Autofirma-2026 como monorepo | `make validate` + MVP + gates 360 | PR [#5](https://github.com/Alexendros/clienteafirma/pull/5) |
| T-F0…T-F6, T-F8, T-F9 | Fases de programa (salvo a11y Orca) | Ver ESTADO-FASES | Docs + scripts en árbol |
| T-A11Y | Nombres accesibles (cert list, PIN, confirm) | Mergeado + CI verde | Rama `a11y/signing-flows` |
| T-TLS | `strictSslChecks` activado por defecto | El código de `master` lo deja a verdadero | Issue [#92](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/92). La casilla de Preferencias sigue en [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181) |
| T-ORG | Repo transferido a `Soluciones-Alexendros/clienteafirma-alexendros` | Remoto canónico = nueva URL | Transfer completada |
| T-RELEASE | Release v1.9.1-autofirma-alexendros publicado | Tag con DEB, JAR y `SHA256SUMS` | GitHub Release v1.9.1-autofirma-alexendros |
| T-PACK-DEB | DEB, JAR y checksums publicados | Esos tres ficheros están en la release 1.9.1 | Assets de `v1.9.1-autofirma-alexendros` |
| T-DRAFT-192 | Borrador 1.9.2 con AppImage y firmas | El borrador trae AppImage, `.asc`, DEB, JAR, SBOM y checksums | `v1.9.2-autofirma-alexendros` sigue en borrador |
| T-CI-TESTS | Tests de validación cripto en CI | Job de CI fusionado | PR [#123](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/123) |
| T-CI-RONDA | Borrador de release, Renovate, Scorecard y plantillas | PR fusionados | [#110](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/110), [#111](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/111), [#112](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/112), [#113](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/113), [#117](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/117), [#122](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/122), [#124](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/124). El [#91](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/91) se cerró sin fusionar |
| T-CTT-573 | Seguimiento de BouncyCastle en el CTT | La issue upstream está cerrada | [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada como hecha el 2026-09-30. El PR [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) se cerró sin fusionar. El fork conserva BouncyCastle |
| T-ARCHIFY | Suite Archify post-canon | `.archify/20261001-canon-org-release/` | 5 diagramas + SUITE-SUMMARY |
| T-ARCHIVE | Meta `Alexendros/Autofirma-2026` archivado | El nombre ya no existe | `gh repo view Alexendros/Autofirma-2026` no responde |
| T-VER-192 | Alinear la versión 1.9.2 | El `pom` raíz y el nombre del DEB dicen 1.9.2 | [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184). El borrador ya publicado no se rehace aquí |

---

## Pendiente

| ID | Tarea | Criterio | Notas |
|----|-------|----------|-------|
| T-ORCA | Sesión real con Orca en los 3 flujos | Informe F7 con fecha, persona y resultado | [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180). No bloquea el merge |
| T-PREFS | Casilla de SSL estricto en Preferencias | Casilla rehecha sobre `master` | [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181). No se fusiona `prefs/strict-ssl` |
| T-JACOCO | Publicar el informe JaCoCo en CI | Un job sube el informe | [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182) |
| T-RPM-FLATPAK | RPM y Flatpak en una release | Esos dos ficheros aparecen en los assets | [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183). AppImage y `.asc` ya están en el borrador 1.9.2 |
| T-OPENPDF | Coordinar PAdES con `openpdf-afirma` | Enlace público y sin fork paralelo | [#185](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/185). F10 AF2026-4 |
| T-DSS | Job programado DSS image en verde | La ejecución programada termina en `success` | [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186) |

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
| F6 Paquetes Linux | Hecho (dev) | `packaging/` + MVP |
| F7 Accesibilidad | En curso | T-A11Y + T-ORCA |
| F8 Trifásico | Hecho (informe/WAR) | `docs/F8-TRIFASICA.md` |
| F9 Integr@/FIRe | Hecho (con bloqueo Integr@) | `docs/F9-INTEGRA-FIRE.md` |
| F10 Upstream | Tabla viva | [F10-UPSTREAM.md](F10-UPSTREAM.md) |

---

## Comandos rápidos de verificación

```bash
make validate          # contrato + quality + tests + smoke
make review360-r2      # gates revisión 360 R2
make remediation360    # gates remediación
bash scripts/mvp.sh    # build + F2 + empaquetado best-effort
```
