# H4 · Dossier de candidata (P11)

**Fecha:** 2026-12-08  
**Host:** Omarchy / x86_64  
**Candidata ID:** `1.9.2-sdd-h4.1`  
**Tag h4 (histórico fallido):** `v1.9.2-sdd-h4` → `9a70143d95544fc251094c846562a87b23abfd0a`  
**Tag h4.1:** `v1.9.2-sdd-h4.1` → `44cb728c330821f4713439449c9476d55596de2e` (firmado SSH)  
**Draft remoto:** **no existe.** Release [47973365054](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973365054) **cancelled** (timeout 90 min en `mvn clean install`). **Sin promote.**

## H4.1 · Remediación SSL

| Campo | Valor |
|-------|-------|
| Causa raíz h4 | `StrictSslChecksTest.permissiveAppliesOnlyToThatRequestAndWarns` ([47969647910](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47969647910)) |
| Fix | Reset SSL en test; `DISABLE_SSL_CHECKS_PROPERTY_REASON`; aviso en `UrlHttpManagerImpl` |
| Lab / Release validate | **PASA** en h4.1 |

## H5 / H5.2 · Puertas y cierre

Matriz vigente (sin «PASA (parcial)»): [MANIFIESTO.md](MANIFIESTO.md) §5f. Resumen:

| Campo | Valor |
|-------|-------|
| D1–D6, D8–D10 | **OMITIDO** (tag ≠ punta; sin draft; install/Orca/T20/T23 pendientes) |
| D7 imagen DSS | ensayo Trivy **verde** [47973488717](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973488717); puerta D7 **OMITIDO** por SpongyCastle CONTENER |
| D7 SpongyCastle | **CONTENER** |
| Release h4.1 | **cancelled** timeout · paso `Build all release modules with tests` |

## Identidades

| Identidad | Valor |
|-----------|-------|
| Baseline / producto | `1.9.1` |
| Maven monorepo | `1.9.2` |
| Legible histórico | `1_9_1` (no renombrado) |
| Base git tag h4.1 | `44cb728c330821f4713439449c9476d55596de2e` |
| Digests lab | `dist/h4-candidate/` — freeze sobre árbol sucio `59e52bdc1`; **no** ligados a h4.1 ni a punta `095ad55e8` |

## Digests lab (SHA-256) · historial no ligado a HEAD

Fuente: `dist/h4-candidate/SHA256SUMS` (`scripts/h4-freeze-and-pregates.sh`). No usar para D1/D2/D10 de la punta.

| Artefacto | SHA-256 |
|-----------|---------|
| `autofirma.jar` (build1 = build2, T22 lab sucio) | `70d523ec6ff38571150ea905a4be05b333d563a953a794339f08159fa6e068e3` |
| `autofirma-2026_1.9.2_all.deb` | `d26c212c1091be6535cf2c68a38e72d858c940ff92c5454bad1f2a00fb600697` |
| `autofirma-alexendros-1.9.2-1-any.pkg.tar.zst` | `cea70727123ea7c1fecbbb191f65d942cb182aefb0abb87321a6832eb8c298b9` |
| `bom.json` (CycloneDX) | `516ab35189d1b1a343f21bf8c10ec0bd7a9bb7e1ac544bf901b3322ae63aa75f` |

## Draft remoto

| Tag | Resultado |
|-----|-----------|
| `v1.9.2-sdd-h4` | Release FALLA SSL; sin assets |
| `v1.9.2-sdd-h4.1` | Release **cancelled** (timeout 90 min); sin GitHub Release |

**Prohibido:** `isDraft=false` / promote. Nuevo tag candidato solo tras sí.

## Decisión

**Retener / no promover.** Ver [MANIFIESTO.md](MANIFIESTO.md) §5f.
