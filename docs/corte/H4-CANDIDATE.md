# H4 · Dossier de candidata (P11)

**Fecha:** 2026-12-08  
**Host:** Omarchy / x86_64  
**Candidata ID:** `1.9.2-sdd-h4`  
**Tag:** `v1.9.2-sdd-h4` → `9a70143d95544fc251094c846562a87b23abfd0a` (firmado SSH)  
**Draft remoto:** tag empujado 2026-12-08 tras sí del operador; workflow [Release run 47969647910](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47969647910) en curso → verificar `isDraft=true` al completar. **Sin promote.**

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
| D7 Trivy DSS | **FALLA** externo | run `47823161380`; excepción abierta hasta promote |
| D7 SpongyCastle | **CONTENER** | [P06-DEPENDENCY-INVENTORY.md](P06-DEPENDENCY-INVENTORY.md) |
| D8 suite a11y | **OMITIDO** | pytest/tools |
| D8 Orca humano | **OMITIDO** | sin operador |

## Draft remoto (autorizado)

```text
tag v1.9.2-sdd-h4 @ 9a70143d95544fc251094c846562a87b23abfd0a
push origin v1.9.2-sdd-h4 → Release workflow 47969647910
```

Verificación pendiente al verde del workflow:

```bash
gh release view v1.9.2-sdd-h4 --json isDraft,tagName,url
# Esperado: isDraft=true
```

**Prohibido en H4:** `isDraft=false` / promote.

## Decisión H4 (propuesta)

**Retener borrador / no promover.** Motivos: D7 Trivy FALLA, D8 OMITIDO, draft remoto aún no autorizado, working tree no congelado en un único commit limpio. Listo para promote solo cuando: (1) sí a tag+draft, (2) D7 cerrado o excepción firmada, (3) D8 con evidencia o exclusión de matriz, (4) SHA de tag = árbol publicado.
