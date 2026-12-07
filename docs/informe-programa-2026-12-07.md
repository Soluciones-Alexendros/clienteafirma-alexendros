# Informe del programa comunitario · 2026-12-07

**Repositorio:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros)  
**Punta de `master` comprobada:** `93aa30a5c695ab26216a129bfccfd62f37256350` (2026-12-03)  
**Manifiesto contrastado (sin reescribir):** [historico/propuesta-autofirma-2026.md](historico/propuesta-autofirma-2026.md) (23-sep-2026)  
**Suite Archify de este informe:** [`.archify/20261207-132241-programa-objetivos/`](../.archify/20261207-132241-programa-objetivos/SUITE-SUMMARY.json)  
**PR upstream revisado:** [ctt-gob-es/clienteafirma#590](https://github.com/ctt-gob-es/clienteafirma/pull/590)

### Propósito

Contrasta el programa F0–F10 y las metas a 12 meses del manifiesto con lo comprobable hoy en `master`, documenta el delta desde el refresco del 2026-12-01 y deja una revisión crítica del borrador #590 hacia el CTT. Un CI verde del fork **no** acredita cumplimiento gubernamental.

---

## 1. Recuperación crítica F0–F10

| Fase | Objetivo (propuesta) | Criterio de salida (propuesta) | Estado 2026-12-07 | Evidencia | Hueco |
|------|----------------------|--------------------------------|-------------------|-----------|-------|
| F0 | Manifiesto alineado con hechos | Documento y programa dicen lo mismo | **Hecho** | [propuesta-autofirma-2026.md](historico/propuesta-autofirma-2026.md); este informe | Mantener el contraste al cerrar oleadas |
| F1 | Línea base Autofirma 1.9.x | Fork con remoto upstream; `mvn` en verde con JDK 8 | **Hecho** | [BASELINE.txt](BASELINE.txt) (`PRODUCT_VERSION=1.9.1`, `JDK_TARGET=1.8`) | Maven del fork ya dice 1.9.2; la línea base upstream pinéa 1.9.1 |
| F2 | No-regresión de formatos | Vectores CAdES/XAdES/PAdES/FacturaE/cofirma/contrafirma | **Hecho** | `scripts/f2-regression.sh`, `vectors/`, job `build-baseline` | Comprueba integridad local; no demuestra paridad bit a bit con el binario oficial 1.9.1 |
| F3 | Cadena de suministro mínima | CI, SBOM, release firmada con checksums | **Hecho (parcial en publicación)** | Workflows con SHA pins; SBOM CycloneDX; borrador `v1.9.2-autofirma-alexendros` con `.asc` y `SHA256SUMS` | La release publicada `v1.9.1-autofirma-alexendros` no lleva el mismo conjunto de firmas/AppImage; el borrador 1.9.2 sigue sin publicarse |
| F4 | Dependencias cripto sin cambiar la firma | BC `jdk18on` con vectores verdes **o** informe de bloqueo | **Hecho en el fork** | BC **1.86** en `pom.xml`; PR comunitario #3; inventario [F4-INVENTARIO-CRIPTO.md](F4-INVENTARIO-CRIPTO.md) | SpongyCastle **sigue sombreado** en el JAR de `mvn -Denv=install`. [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) cerrada sin merge; [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada como hecha en CTT |
| F5 | JDK 21 como runtime | Cliente firma en JDK 21 LTS; mismos vectores y `afirma://` | **Hecho (informe)** | [F5-JDK21.md](F5-JDK21.md) | Compilación del cliente sigue en JDK 8 |
| F6 | Paquete Linux y portales | `.deb`/`.rpm` con `afirma://`; trámite de prueba | **Hecho (borrador ampliado)** | Release 1.9.1: DEB+JAR. Borrador 1.9.2: RPM, Flatpak, AppImage, `.asc` ([#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183) cerrada; #194) | No sustituye instaladores de firmaelectronica.gob.es; borrador sin publicar |
| F7 | Accesibilidad de flujos de firma | EN 301 549 en elegir certificado / PIN / confirmar | **En curso** | Nombres accesibles en `master`; hoja de sesión en [F7-ACCESIBILIDAD.md](F7-ACCESIBILIDAD.md) | Sesión real con Orca abierta: [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180) |
| F8 | Servidor trifásico compatible | WAR compatible 1.8/1.9 | **Hecho (laboratorio)** | [F8-TRIFASICA.md](F8-TRIFASICA.md); modos estrictos de token/websocket aún `false` por defecto hasta T20 | No es despliegue de producción |
| F9 | Pista Integr@ / FIRe | Build de ambos; nota de Red SARA | **Hecho con bloqueo Integr@** | [F9-INTEGRA-FIRE.md](F9-INTEGRA-FIRE.md); FIRe OK | Integr@ bloqueado por iText vía HTTP |
| F10 | Reintegración | PR upstream de cambios genéricos + tabla pública; el merge del Estado **no** es criterio | **Tabla viva** | [F10-UPSTREAM.md](F10-UPSTREAM.md); borrador [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) documentado aquí | El #590 no es un aporte revisable (ver §4); openpdf-afirma sigue en [#185](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/185) |

---

## 2. Objetivos a 12 meses (manifiesto §5)

| # | Meta | Estado | Prueba |
|---|------|--------|--------|
| 1 | Release firmada, con SBOM, que en Linux firma CAdES/XAdES/PAdES y un portal de prueba la invoca por `afirma://` | **Parcial** | Borrador `v1.9.2-autofirma-alexendros` (`isDraft=true`) trae JAR, DEB histórico, RPM, Flatpak, AppImage, SBOM, `.asc` y checksums. La release publicada 1.9.1 trae DEB+JAR+`SHA256SUMS`. Portal/MVP: `bash scripts/mvp.sh` |
| 2 | Vectores F2 en CI: ningún cambio de dependencia entra si rompen | **Hecho** | `build-baseline` + `scripts/f2-regression.sh` |
| 3 | JDK 21 ejecuta el cliente sin cambiar formatos ni el protocolo | **Hecho (informe)** | [F5-JDK21.md](F5-JDK21.md); compilación del cliente en JDK 8 |
| 4 | Informe EN 301 549 de los tres flujos, con fallos de teclado y lector corregidos o fechados | **Parcial** | Código + checklist en F7; sesión Orca sin fecha/persona ([#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180)) |
| 5 | PR upstream abierto y nota pública de Integr@/FIRe | **Parcial / problemático** | Nota F9 existe. [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) está abierto como borrador, pero empaqueta el historial comunitario entero (ver §4). [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) ya se cerró sin merge |
| 6 | Documento ciudadano corto: qué firma, qué no valida, cómo comprobar la release | **Hecho** | [CIUDADANO.md](CIUDADANO.md) |

---

## 3. Delta de `master` desde el refresco 2026-12-01

Refresco previo del tablero: [TASKS.md](TASKS.md) / [ROADMAP.md](integration/ROADMAP.md) con fecha 2026-12-01 (`e705c2efc`, #187). Punta actual: `93aa30a` (#197).

| Commit / PR | Qué aporta | Issue |
|-------------|------------|-------|
| #189 `c22827e` | Publica el informe JaCoCo de `afirma-core` en CI | [#182](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/182) **cerrada** |
| #190 `0bebd7f` | La casilla de Preferencias escribe `strictSslChecks` | [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181) **cerrada** |
| #191 `a610aff` | Hoja para la sesión real con Orca | [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180) **abierta** |
| #192 `2a2fa91` | Versión Maven 1.9.2 y nombre del DEB | [#184](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/184) **cerrada** |
| #188 `47cd895` | `libfontenc` ≥ 1.1.10 en la imagen DSS | [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186) **cerrada** |
| #194 `babcbda` | Construcción RPM y ruta del manifiesto Flatpak; assets en el borrador 1.9.2 | [#183](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/183) **cerrada** |
| #195 `e0c9131` | Purga de helpers no públicos inalcanzables | — |
| #196 `b155e5f` | Semgrep 1.188.0; cierre de excepción OpenTelemetry | `docs/dependabot-ci.md` |
| #197 `93aa30a` | Numeración de alertas Dependabot (#23–#26) | — |

### #186 y el job DSS image

- Issue [#186](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/186) cerrada como `COMPLETED` el 2026-12-02.
- Run programado previo al arreglo: [46423796551](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/46423796551) → **failure** (2026-11-30).
- Tras #188: `workflow_dispatch` [46783814188](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/46783814188) → **success** (2026-12-02).
- El [CHANGELOG](../CHANGELOG.md) aún anuncia que el escaneo puede fallar ante otras vulnerabilidades altas corregibles. Ese aviso documental **no** se convierte aquí en PASS residual: el cierre de #186 acredita el pin de `libfontenc` y una ejecución verde del workflow, no la ausencia perpetua de CVEs en la imagen base.

### Issues del hito «Programa vivo» (comprobado 2026-12-07)

| Issue | Estado |
|-------|--------|
| #180 Sesión Orca | **OPEN** |
| #181 Casilla SSL | CLOSED |
| #182 JaCoCo en CI | CLOSED |
| #183 RPM y Flatpak | CLOSED (en el borrador; no en la release publicada) |
| #184 Versión 1.9.2 | CLOSED |
| #185 openpdf-afirma | **OPEN** |
| #186 DSS image | CLOSED |

---

## 4. Revisión del PR [ctt-gob-es/clienteafirma#590](https://github.com/ctt-gob-es/clienteafirma/pull/590)

### Identidad

| Campo | Valor |
|-------|-------|
| Título | Plan/clienteafirma fase2 |
| Estado | **OPEN**, **draft**, sin revisiones, sin checks, cuerpo vacío |
| Base | `ctt-gob-es/clienteafirma` `master` @ `bd9254be` |
| Head | `Soluciones-Alexendros/clienteafirma-alexendros` rama `plan/clienteafirma-fase2` @ `4d7d02d` (2026-11-08) |
| Volumen | 122 commits · 460 ficheros · +36985 / −16019 |
| Mergeable (GitHub) | `MERGEABLE` / `CLEAN` |
| Creado / actualizado | 2026-11-03 / 2026-11-08 |

La punta local `plan/clienteafirma-fase2` coincide con el head del PR. **No** es ancestro de `master` comunitario. Ancestro común con `master`: `e01bbf7` (2026-11-03). Desde entonces `master` incorporó, entre otros, el squash ASVS [#178](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/pull/178) (2026-11-18) y los cambios #187–#197; el PR se quedó en los commits sueltos T2–T10 (#166–#177). Diff árbol `master`…`fase2`: 130 ficheros / +1734 / −1461.

### Por qué no es un aporte revisable para el CTT

1. **Historial comunitario entero.** El primer commit del PR es la alineación P0 del fork (#1). No es un parche acotado: arrastra gobernanza, CI, packaging, docs, Archify, ASVS y la migración SpongyCastle→BouncyCastle.
2. **BC ya ofrecida y no fusionada.** [#573](https://github.com/ctt-gob-es/clienteafirma/pull/573) cerrada sin merge; el seguimiento [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) se cerró como hecha en el lado CTT. Reenviar BC embebida en 460 ficheros no aclara el alcance.
3. **Superficie propia del fork.** Workflows, Renovate, Scorecard, empaquetado comunitario y puertas `make validate` no son el contrato de producto del CTT.
4. **Desfase temporal.** Congelado el 8-nov; `master` comunitario el 3-dic ya diverge (ASVS squash, packaging, Semgrep, docs).
5. **Sin descripción ni gates.** Borrador vacío, cero reviews, cero status checks en el remoto CTT.

### Relación con `docs/informe-fase2.md`

[informe-fase2.md](informe-fase2.md) es el **cierre de la OT Fase 1** (rama `plan/clienteafirma-fase1`, 2026-11-03). **No** documenta el PR #590 ni la rama `plan/clienteafirma-fase2`. El homónimo induce confusión: la «fase2» del título del PR alude a la oleada ASVS T2–T10 en el fork, no a ese informe.

### Recomendación

| Acción | Decisión |
|--------|----------|
| Fusionar #590 en `ctt-gob-es/clienteafirma` | **No** |
| Mantenerlo como borrador de referencia | Sí, hasta decidir cierre o reemplazo |
| Ofertas futuras a CTT | PRs **pequeños** y genéricos (un tema: XXE sink, zip slip, sync puntual), no el monorepo |
| Criterio F10 | Tabla pública + aporte preparado; el merge del Estado **no** cierra la fase |

Un CI verde en el fork comunitario no acredita que el CTT deba aceptar este árbol ni que el producto cumpla requisitos de contratación pública.

---

## 5. Objetivos y metas operativas (tablero)

| Prioridad | Meta comprobable | Estado |
|-----------|------------------|--------|
| Mantener F2 y `make validate` | Vectores y fachada P0 verdes en `master` | Hecho / a vigilar |
| Publicar 1.9.2 solo desde borrador revisado | `gh release view … --json isDraft` → `false` tras revisión humana | Abierto (borrador existe) |
| Cerrar F7 con sesión Orca | Tabla F7 con fecha, persona y resultado | Abierto (#180) |
| Coordinar PAdES con `openpdf-afirma` | Enlace público sin fork paralelo | Abierto (#185) |
| Sustituir #590 por aportes acotados | PRs temáticos al CTT; actualizar F10 | Pendiente de decisión del mantenedor |
| Suite Archify vigente | Cinco HTML en `.archify/20261207-132241-programa-objetivos/` | Este informe |

---

## 6. Límites que no se diluyen

- El fork **genera** firmas; **no** sustituye `@firma`, VALIDe, TS@, Port@firmas ni Cl@ve.
- SpongyCastle sombreado permanece en el JAR de escritorio aunque el POM declare BouncyCastle 1.86.
- `strictTriphaseToken` y `strictWebSocketSession` siguen en `false` por defecto hasta T20.
- Licencia conservada GPL-2.0+ / EUPL-1.1; no se relicencia.
- Código heredado del cliente oficial solo se toca con corrección marcada.

---

*Informe dual (markdown + suite Archify). Evidencia leída en sesión el 2026-12-07.*
