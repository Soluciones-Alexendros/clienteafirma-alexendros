# H4 · Dossier de candidata (P11)

**Fecha:** 2026-12-08  
**Host:** Omarchy / x86_64  
**Candidata ID:** `1.9.2-sdd-h4`  
**Tag:** `v1.9.2-sdd-h4` → `9a70143d95544fc251094c846562a87b23abfd0a` (firmado SSH)  
**Draft remoto H4:** [Release 47969647910](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47969647910) **FALLA** (`StrictSslChecksTest`); **no hay** GitHub Release. **Sin promote.**

## H4.1 · Remediación (2026-12-08)

| Campo | Valor |
|-------|-------|
| Causa raíz | `make validate` en Release: `StrictSslChecksTest.permissiveAppliesOnlyToThatRequestAndWarns` (WARNING `propiedad disableSslChecks` no capturado; flake por SSL global entre tests) |
| Fix | Reset SSL en `@Before`/`@After`; constante `DISABLE_SSL_CHECKS_PROPERTY_REASON`; aviso redundante en `UrlHttpManagerImpl` |
| Lab | `JAVA_HOME=…/java-8-openjdk` · `mvn -pl afirma-core -Dtest=StrictSslChecksTest` PASA · **`make validate` PASA** |
| Tag h4.1 | `v1.9.2-sdd-h4.1` → `44cb728c330821f4713439449c9476d55596de2e` (firmado SSH; no reescribe h4) |
| Draft h4.1 | Release [47973365054](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973365054) en curso → verificar `isDraft=true` |

## Identidades

| Identidad | Valor |
|-----------|-------|
| Baseline / producto | `1.9.1` |
| Maven monorepo | `1.9.2` |
| Legible histórico | `1_9_1` (no renombrado) |
| Base git (commit / tag) | `9a70143d95544fc251094c846562a87b23abfd0a` (`v1.9.2-sdd-h4`) |
| Digests locales previos | `dist/h4-candidate/` (pueden diferir del JAR del workflow CI) |

## Digests (SHA-256)

Fuente: `dist/h4-candidate/SHA256SUMS` (generado por `scripts/h4-freeze-and-pregates.sh`).

| Artefacto | SHA-256 |
|-----------|---------|
| `autofirma.jar` (build1 = build2, T22) | `70d523ec6ff38571150ea905a4be05b333d563a953a794339f08159fa6e068e3` |
| `autofirma-2026_1.9.2_all.deb` | `d26c212c1091be6535cf2c68a38e72d858c940ff92c5454bad1f2a00fb600697` |
| `autofirma-alexendros-1.9.2-1-any.pkg.tar.zst` | `cea70727123ea7c1fecbbb191f65d942cb182aefb0abb87321a6832eb8c298b9` |
| `bom.json` (CycloneDX) | `516ab35189d1b1a343f21bf8c10ec0bd7a9bb7e1ac544bf901b3322ae63aa75f` |

Comando: `bash scripts/h4-freeze-and-pregates.sh` → código 0.

## Primer perfil (anunciado)

| Formato | Estado lab |
|---------|------------|
| DEB | Construido + extraído a prefijo usuario (`dist/h4-candidate/prefix`) |
| PKGBUILD | `makepkg -f` PASA |
| AppImage / RPM / Flatpak | **NO APLICA** a D6 del primer perfil |

## Pre-gates

| Gate | Estado | Evidencia |
|------|--------|-----------|
| T22 dual build | **PASA** | digests idénticos |
| T18 prefix install + cotejo JAR | **PASA** (prefijo; no handler OS) | `PREGATES.txt` |
| T18 sede sintética | **PASA** | `p10-synthetic-sede-selftest` |
| T18 cliente sistema + GUI | **OMITIDO** | sin install root / sesión GUI |
| D7 Trivy DSS | **en curso H5** | pin busybox ≥ `1.37.0-r32` (CVE-2026-140044); run tag [47973488717](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973488717); fallo previo `47823161380` |
| D7 SpongyCastle | **CONTENER** | [P06-DEPENDENCY-INVENTORY.md](P06-DEPENDENCY-INVENTORY.md) |
| D8 suite a11y | **PASA** (lab H5) | `make test-accessibility` 3/3 |
| D8 Orca humano | **OMITIDO** | sin operador |

## Draft remoto

| Tag | Resultado |
|-----|-----------|
| `v1.9.2-sdd-h4` | Release FALLA; sin assets draft |
| `v1.9.2-sdd-h4.1` | Tag empujado; Release [47973365054](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973365054) en curso |

**Prohibido:** `isDraft=false` / promote.

## Decisión

**Retener / no promover.** H5 cierra puertas bloqueantes; sin promote.
