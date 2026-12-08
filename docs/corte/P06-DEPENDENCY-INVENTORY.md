# P06 · Inventario de cadena (H2)

**Fecha:** 2026-12-08  
**Host:** Omarchy / x86_64 · OpenJDK 17 · Maven 3.10  
**Ámbito:** inventario y decisión; **sin** migración masiva ni adopción de OpenPDF/iText nuevo.

## Árbol efectivo SpongyCastle (`afirma-simple`, `-Denv=install`)

```text
es.gob.afirma:afirma-ui-simpleafirma:jar:1.9.2
\- es.gob.afirma:afirma-crypto-pdf:jar:1.9.2:compile
   \- es.gob.afirma.lib:afirma-lib-itext:jar:1.7:compile
      +- com.madgag.spongycastle:core:jar:1.56.0.0:compile
      +- com.madgag.spongycastle:prov:jar:1.56.0.0:compile
      \- com.madgag.spongycastle:bcpkix-jdk15on:jar:1.56.0.0:compile
```

Comando: `mvn -B -pl afirma-simple -Denv=install dependency:tree -Dincludes=com.madgag.spongycastle`

## JAR sombreado `autofirma.jar`

| Métrica | Valor |
|---------|--------|
| Artefacto local | `afirma-simple/target/autofirma.jar` (build H2) |
| Entradas `org/spongycastle/` o `madgag` | **3669** rutas (`jar tf … \| rg -ic 'spongycastle\|madgag'`) |
| Declarado en POM | BouncyCastle `jdk18on` **1.86** |
| Arrastre | iText empaquetado `afirma-lib-itext` 1.7 |

## Decisión H2

| Tema | Decisión |
|------|----------|
| SpongyCastle transitivo | **Contener** (documentado; no eliminar en H2) |
| Migración SC→BC en iText | **Después** (fuera de H2; enlaza F10 / OpenPDF) |
| OpenPDF / iText nuevo | **No adoptar** en H2 |
| Detector PEM | `make security-material` **PASA** (14 mutaciones) |

## Imagen DSS / Trivy (D7)

| Run | Conclusión | Nota |
|-----|------------|------|
| [47973488717](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973488717) (tag `dss-image-v1.9.2-h5-busybox`, H5) | **success** | Pin `busybox`/`busybox-binsh`/`ssl_client` ≥ `1.37.0-r32` (CVE-2026-140044); Trivy HIGH/CRITICAL fixable limpio |
| [47823161380](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47823161380) (schedule 2026-12-07) | **failure** | Trivy: busybox 1.37.0-r31 → fix 1.37.0-r32 (HIGH×3) |
| [46783814188](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/46783814188) (tras pin libfontenc) | success | Verde previo en `master` vía `workflow_dispatch` |

Clasificación SDD H5/H5.1: imagen DSS **PASA** (run enlazado). SpongyCastle transitivo sigue **CONTENER** (no migrado). D7 de candidata = imagen PASA + SC CONTENER (no equivale a promote).

## Evidencia H2 ligada

- `make security-material` → código 0, `pasaron=14`
- Este inventario enlazado desde [MANIFIESTO.md](MANIFIESTO.md) §5 oleada H2 y [TASKS.md](../TASKS.md)
