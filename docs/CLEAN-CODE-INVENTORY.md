# Inventario Clean Code — purga de helpers inalcanzables

**Estado:** oleadas 1–3 cerradas · `candidates: 0` · rama de trabajo `chore/clean-code-purge` (sobre `origin/master`).

**Contrato conservado:** firmas públicas, `afirma://`, formatos CAdES/XAdES/PAdES, plugins vivos, `serialVersionUID` y métodos JVM.  
**Herramienta:** [`scripts/inventory-dead-private.py`](../scripts/inventory-dead-private.py) (solo lectura / informe; no auto-borra).

```bash
python3 scripts/inventory-dead-private.py --visibility all --candidates-only
python3 scripts/inventory-dead-private.py --visibility all --apply-report docs/CLEAN-CODE-LAST-REPORT.json
```

## Alcance

| Zona | Tratamiento |
|------|-------------|
| crypto / protocol / plugins / resto `src/main/java` | Elegibles |
| `src/test`, `tests/`, `target/`, `dist/`, `tools/`, `integra/`, `fire/`, `docs/` (índice de nombres) | Excluidos |
| `public` / `protected` / campos de `interface` | Fuera |
| package-private de instancia | Sin `@Override` y indentación de cuerpo de clase |

**Prueba:** `private` → refs locales = 1; package → refs globales = 1; no en literales/config runtime; no JVM/genérico. Cascada hasta `candidates: 0` (sin tope).

## Resumen de purgas

| Oleada | Qué |
|--------|-----|
| 1 | Helpers `private` (`isParent`, DER muertos) |
| 2 | package-static + fichero `CMSInformation.java` + cascada UI |
| 3 | Cripto/protocolo/plugins/UI/applet + 162 claves i18n `CMSInformation.*` |

Categorías oleada 3: timeouts trifásicos huérfanos, bloque TSA_* sin usos en `PdfExtraParams`, getters package-private sin refs, i18n applet.

## Diferidos / fuera

| Motivo | Acción |
|--------|--------|
| API `public`/`protected` | No tocar |
| Overrides (`@Override`) | Conservar |
| Síntesis `ProtocolInvocationLauncher*` / Swing↔keystores | Backlog; no es purga |
| Validación/SEC endurecida | Backlog separado |
| Applet / enveloper / standalone fuera de reactor | Compile **not_run** si deps no resolubles |

## Verificación (última pasada)

| Comando | Estado |
|---------|--------|
| `inventory-dead-private.py --candidates-only` | **pass** (`0`) |
| Compile reactor `env=install` (módulos tocados + `afirma-simple`) | **pass** |
| `make test` | **pass** |
| `bash scripts/f2-regression.sh` | **pass** |
| `make test-crypto` (validation-harness) | **not_run** (artefactos 1.9.2 no en Central) |
| Compile applet / enveloper / standalone | **not_run** (fuera de `env=install`) |

Informe regenerable con `--apply-report` (no versionar dumps vacíos de candidatos).
