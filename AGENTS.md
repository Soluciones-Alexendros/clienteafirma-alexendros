## Learned User Preferences

- Responder en español; labels, workflows, commits y nombres de checks en inglés técnico cuando aplique a GitHub/CI.
- Al implementar un plan de Cursor: no editar el fichero del plan; reutilizar los to-dos ya creados y completarlos hasta el final.
- Antes de mutaciones de plataforma (crear repo remoto, push inicial, tag/draft de release, promote o publicación, archivar repo), pedir confirmación explícita y proceder solo tras un sí; retener candidata sin promote si no hay sí.
- Documentación orientada a contraste con Autofirma oficial (tablas comparativas) y a objetivos comprobables por fase; en revisiones amplias, informe dual (suite Archify HTML + markdown claro con tablas).
- Los planes deben recuperar el programa original con revisión crítica (correcciones, ampliaciones y adiciones) antes de ejecutar oleadas nuevas.
- Versionar artefactos Archify bajo `.archify/` (no añadirlos a `.gitignore`).
- Cuando pida auditorías/revisiones «desde aquí sin subagentes», ejecutarlas en el agente padre y cerrar con gates/tests medibles y evidencia, no solo narrativa.
- En remediaciones post-auditoría: documentar primero playbook, método y tests de validación; implementar después.
- Datos de prueba solo inventados (`@example.invalid`, «Ejemplo S.L.»); certificados y documentos firmados se generan en el propio test, nunca reales ni `.p12` ajenos.
- El código heredado del cliente oficial no se modifica salvo corrección marcada; un CI verde no acredita cumplimiento gubernamental.
- Distinguir afirmaciones «compila», «funciona en laboratorio» y «aceptado por una sede»; la última solo tras prueba autorizada del servicio concreto.
- En remediaciones Dependabot de locks CI: no forzar transitivas con `--no-deps` ni descartar alertas; documentar excepciones abiertas/cerradas en `docs/dependabot-ci.md`.

## Learned Workspace Facts

- Repo canónico comunitario: `https://github.com/Soluciones-Alexendros/clienteafirma-alexendros` (monorepo). El traslado desde `Alexendros/clienteafirma` ya está hecho. Rama por defecto `master`; prefijo `cursor/` para agentes Cloud (CONTRIBUTING); en flujos locales desde default se ha usado `cursor-alexendros/`.
- Clone local preferido del mantenedor: directorio hermano `clienteafirma-alexendros` bajo `Aplicaciones/Fuentes/` (no usar el clone legacy `clienteafirma` ni anidar bajo el meta archivado `Alexendros/Autofirma-2026`, que no es el working tree).
- Cliente construible/auditable/sustituible respecto a Autofirma 1.9.x (mismos formatos y protocolo `afirma://`); identidades de versión: baseline/producto `1.9.1`, Maven monorepo `1.9.2`, legible histórico `1_9_1`. No sustituye `@firma`, VALIDe, TS@, Port@firmas ni Cl@ve.
- Comparativa fork↔CTT: `docs/COMPARATIVA-FORK-CTT.md`; tareas: `docs/TASKS.md`; hoja de ruta: `docs/integration/ROADMAP.md`; informe programa+#590: `docs/informe-programa-2026-12-07.md`. Borrador CTT `#590` abierto: no fusionar; sustituir por PRs temáticos (`docs/F10-UPSTREAM.md`).
- Clones locales opcionales `integra/`, `fire/`, toolchains en `tools/` y `dist/` están en `.gitignore`.
- Pin de sync upstream: `docs/BASELINE.txt` (`UPSTREAM=ctt-gob-es/clienteafirma`, `BASELINE_COMMIT`).
- Fachada P0: `make lint` / `make quality` / `make test` / `make test-community` / `make smoke` / `make validate`. Jobs CI: `quality`, `test`, `community`, `build`, `smoke` + `build-baseline` (JAR+F2). Excepciones de locks CI (p. ej. semgrep→mcp/wcmatch): `docs/dependabot-ci.md` y `requirements/ci-semgrep.*`.
- Contrato del candidato: `docs/SDD.md` (P01–P15, T01–T24, D1–D10); corte/evidencia en `docs/corte/MANIFIESTO.md` (§5 oleadas H2–H5); dossier P11 `docs/corte/H4-CANDIDATE.md`; freeze `scripts/h4-freeze-and-pregates.sh`. Arch Linux = PKGBUILD (`packaging/arch/`); FlatLaf opt-in `#568`. Fases históricas F0–F10 en `docs/ESTADO-FASES.md` («Hecho» no acredita D1–D10). Manifiesto original: `docs/historico/propuesta-autofirma-2026.md`. MVP: `docs/MVP.md` / `bash scripts/mvp.sh` → `dist/MVP-EVIDENCE.txt`.
- SpongyCastle→BouncyCastle: F2 verde en `master` del monorepo; rama histórica `crypto/bouncycastle-jdk18on`; PR upstream `ctt-gob-es/clienteafirma#573` cerrada sin merge; seguimiento en `#572`. `strictSslChecks` va **activado por defecto** (#92); se puede desactivar en Preferencias o con `-DstrictSslChecks=false`. `strictTriphaseToken` y `strictWebSocketSession` siguen en `false` por defecto hasta T20.
- Licencia conservada GPL-2.0+ / EUPL-1.1.
- Archify: skill en `~/.cursor/skills/archify`; artefactos bajo `.archify/` (suite canónica 5 tipos) con texto visible en español sencillo.
- Revisión/remediación 360º: `docs/CODE-REVIEW-360.md` (+ R2), `docs/REMEDIATION-360.md`, gates `make review360` / `make review360-r2` / `make remediation360`; batería en `docs/VALIDATION-TESTS.md`. Inventario de dead code no público: `scripts/inventory-dead-private.py` y `docs/CLEAN-CODE-INVENTORY.md`.
