# H4 · Dossier de candidata (P11)

**Fecha:** 2026-12-08  
**Host:** Omarchy / x86_64  
**Candidata ID:** `1.9.2-sdd-h4-local`  
**Tag previsto:** `v1.9.2-sdd-h4`  
**Draft remoto:** **pendiente de sí** del operador (norma AGENTS: no tag/push/release sin confirmación)

## Identidades

| Identidad | Valor |
|-----------|-------|
| Baseline / producto | `1.9.1` |
| Maven monorepo | `1.9.2` |
| Legible histórico | `1_9_1` (no renombrado) |
| Base git (commit) | `59e52bdc1ba3af92d9decd3febc36b67bbdde263` |
| Working tree | sucio (~37 rutas H2/H3/H4); digests de artefactos = fuente de verdad del candidato local |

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

## Draft remoto (bloqueado hasta sí)

Tras confirmación explícita del operador:

```bash
# Solo tras «sí» en el chat:
git tag -s v1.9.2-sdd-h4 <freeze-commit>
git push origin v1.9.2-sdd-h4
# release.yml crea draft; verificar:
gh release view v1.9.2-sdd-h4 --json isDraft,tagName,assets
```

**Prohibido en H4:** `isDraft=false` / promote.

## Decisión H4 (propuesta)

**Retener borrador / no promover.** Motivos: D7 Trivy FALLA, D8 OMITIDO, draft remoto aún no autorizado, working tree no congelado en un único commit limpio. Listo para promote solo cuando: (1) sí a tag+draft, (2) D7 cerrado o excepción firmada, (3) D8 con evidencia o exclusión de matriz, (4) SHA de tag = árbol publicado.
