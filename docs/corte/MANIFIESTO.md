# Manifiesto de corte — primer lote SDD

**Fecha de cálculo:** 2026-12-08  
**Contrato:** [docs/SDD.md](../SDD.md)  
**Candidato:** `1.9.2-sdd-h4.1` (tag `v1.9.2-sdd-h4.1` @ `44cb728c3`; dossier [H4-CANDIDATE.md](H4-CANDIDATE.md); Release cancelado por timeout; **retener**, sin promote)

Ninguna puerta D1–D10 obtiene PASA por este manifiesto. Los estados «Hecho» de F0–F10 son históricos y no sustituyen evidencia de candidata. La matriz **vigente** es la de §5f; las secciones §4–§5e son historial de oleada.

## 1. Referencias recalculadas en esta sesión

| Referencia | Valor observado | Comando / fuente |
|------------|-----------------|------------------|
| `HEAD` | `095ad55e8866ff7967ab7f0deb4c7f82387bd71e` | `git rev-parse HEAD` (punta de caracterización; tip de honesty-pass puede avanzar) |
| Corte de auditoría del SDD | `93aa30a5c695ab26216a129bfccfd62f37256350` | citado en SDD §2 |
| Relación HEAD ↔ corte | `93aa30a` es antepasado de `HEAD`; tag h4.1 `44cb728c3` es antepasado (4 commits detrás de la punta documentada) | `git merge-base --is-ancestor` + `git rev-list` |
| Tag comunitario `v1.9.2-autofirma-alexendros` | commit `e01bbf7d3578a4edba278e1f7629e44667458bc2` | `git show -s --format=%H v1.9.2-autofirma-alexendros` |
| POM en ese tag | `<version>1.9.1</version>`, `clienteafirma.version=1.9.1`, `afirma.legible.version=1_9_1` | `git show e01bbf7d…:pom.xml` |
| Baseline sync | `BASELINE_COMMIT=0d7f3cf01fb65d2be5b245622d2c8f490f36e718`, `PRODUCT_VERSION=1.9.1` | [docs/BASELINE.txt](../BASELINE.txt) |
| Host de cálculo | Omarchy / Arch, `x86_64`, OpenJDK 17.0.21.1, Maven 3.10.0 | `uname -m`, `java -version`, `mvn -v` |

### Tres identidades de versión (árbol actual)

| Identidad | Valor en `HEAD` | Consumidores / notas |
|-----------|-----------------|----------------------|
| Baseline / producto documentado frente a CTT | `1.9.1` | `docs/BASELINE.txt` `PRODUCT_VERSION` |
| Versión Maven del monorepo | `1.9.2` | `pom.xml` `<version>` y `clienteafirma.version` |
| Nombre legible histórico | `1_9_1` | `afirma.legible.version` — **no renombrado en esta oleada** |
| Identificador de candidata | `pendiente` | se asigna al preparar el corte de publicación |

### Inventario de consumidores de `1_9_1` / `afirma.legible.version`

| Ruta | Uso |
|------|-----|
| `pom.xml` (`afirma.legible.version`) | Propiedad raíz `1_9_1` |
| `afirma-ui-miniapplet/pom.xml` | `finalName` / `injar` con `${afirma.legible.version}` |
| `afirma-ui-simple-webstart/pom.xml` | Redefine `afirma.legible.version` a `V${project.version}` |
| `afirma-ui-miniapplet-deploy/src/main/webapp/firma_masiva.html` | Script `js/autoscript_1_9_1.js` |

## 2. Activos públicos inspeccionados por digest

### Release pública `v1.9.1-autofirma-alexendros`

`gh release view` · `isDraft=false` · `isPrerelease=true` · `targetCommitish=master`

| Activo | Digest SHA-256 |
|--------|----------------|
| `autofirma-2026_1.9.1-autofirma-alexendros_all.deb` | `1e6f6a8356fa003c3b5dd89d9b6c051b9aefbf960e690f05cefb27b2780addf8` |
| `autofirma-v1.9.1-autofirma-alexendros.jar` | `2021737b79176d38e7c02cc474127ebf30e16b44ea7581e8657b061a6c0b69f5` |
| `SHA256SUMS` | `51d7d5330a3875320c17ac91c26f887579fd3f3dd552fef1d08d46dc0744ebcf` |

### Borrador `v1.9.2-autofirma-alexendros`

`gh release view` · `isDraft=true` · `isPrerelease=false`

| Activo | Digest SHA-256 |
|--------|----------------|
| `autofirma-v1.9.2-autofirma-alexendros.jar` | `862ac6d8c3a69d02cedd86b6f23b939d5a4d4cb2a2fbeef3a241d7693802e4be` |
| `autofirma-2026_1.9.1-autofirma2026.0_all.deb` | `95a9041864a5472fa32e2872bfe5260f713ae7244342c996df948884e4246c2f` |
| `autofirma-2026-1.9.2-1.noarch.rpm` | `b6e558db61c153b1911b9e39180a761c465aec3fd91d517099fb255e778e7ca6` |
| `Autofirma-x86_64.AppImage` | `5e5e5f4bcfe5925da2e3aa621a2c643696f5af0c9c7a07aa6d17b7d0587d269f` |
| `es.gob.afirma.Autofirma2026.flatpak` | `96d424f6fcfed563e5f4277d963a3f1dc2b2be54ed030a6b4074d034b4c12406` |
| `bom.json` | `0612829eabec213bfc199ee78829e3c21e76d646312d14432e0ecf3d36b59a83` |
| `SHA256SUMS` | `b13cbddcee9ab9e1a4c3ef05f65f643fa5af2dcef68c76563cfe6b596ad35364` |

RPM, Flatpak y AppImage del borrador quedan fuera de la matriz anunciada del primer perfil (capacidades condicionadas del SDD).

## 3. Matriz del primer perfil (celdas en OMITIDO)

Formato Arch: **PKGBUILD** (`packaging/arch/`, P09 H3). Perfil anunciado: Debian/Ubuntu x86-64 + DEB; Arch x86-64 + PKGBUILD. Sin publicación AUR.

| Sistema | Arquitectura | Formato | Navegador | JDK runtime | Flujo | Estado |
|---------|--------------|---------|-----------|-------------|-------|--------|
| Debian/Ubuntu | x86-64 | DEB | Firefox | 21 (propuesto) / 8 build | Escritorio local | OMITIDO (instalación limpia T16) |
| Debian/Ubuntu | x86-64 | DEB | Chromium | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Debian/Ubuntu | x86-64 | DEB | Firefox | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO (cliente instalado) |
| Debian/Ubuntu | x86-64 | DEB | Chromium | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO |
| Arch | x86-64 | PKGBUILD | Firefox | 21 (propuesto) / 8 build | Escritorio local | OMITIDO (makepkg verificado en lab; no instalado como sistema) |
| Arch | x86-64 | PKGBUILD | Chromium | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Arch | x86-64 | PKGBUILD | Firefox | 21 (propuesto) / 8 build | Portal → cliente | parcial lab (sede sintética + Firefox presente) |
| Arch | x86-64 | PKGBUILD | Chromium | 21 (propuesto) / 8 build | Portal → cliente | parcial lab (sede sintética + Chromium presente) |

Fuera de lo anunciado en esta candidata: ARM64, macOS, Windows, RPM, Flatpak, AppImage, Edge, DNIe, PKCS#11, servicios remotos.

## 4. Hallazgos de caracterización (historial H1 · supersedido por §5b)

Estado al cierre de H1. Tras H2 (§5b) P03-WS-V3, P03-STATIC y fragmentos quedaron corregidos en código. No usar esta tabla como matriz vigente.

| ID | Hallazgo | Estado al cierre H1 |
|----|----------|---------------------|
| P03-WS-V3 | WebSocket v3 sin `ProtocolVersion` negociada | FALLA (corregido en H2) |
| P03-STATIC | `requestedProtocolVersion` estático compartido | FALLA (corregido en H2) |
| P02-INDEX | Índice visible desalineado tras omitir filas | corregido |
| P05-REV0 | `signNames.get(0)` como revisión más reciente | corregido |
| P06-PEM | Menciones PEM en código de lectura como secreto | corregido |

## 5. Evidencia de ensayos del primer lote

Fecha de ejecución: 2026-12-08. D1–D10 siguen abiertas.

| Ensayo | Comando | Código | Estado | Notas |
|--------|---------|--------|--------|-------|
| P02 selector | `mvn -B -Denv=install -pl afirma-ui-core-jse-keystores -am test -Dtest=OmittedRowSelectionTest -Dsurefire.failIfNoSpecifiedTests=false` | 0 | PASA | 1 test; fila omitida no desplaza alias/huella |
| P03 retención v3 | `mvn -B -Denv=install -pl afirma-simple -Dtest=ProtocolVersionRetentionTest -Dsurefire.failIfNoSpecifiedTests=false test` (tras `… -am -Dmaven.test.skip=true install`) | 0 | PASA | socket conserva v3; WS v3 sin ProtocolVersion documentado |
| P03 fragmentos | `mvn -B -Denv=install -pl afirma-simple -Dtest=FragmentIsolationTest …` | 0 | PASA (caracterización FALLA de aislamiento) | el búfer estático mezcla sesiones; el ensayo lo deja constancia |
| P03 canal existente | mismos comandos con `HttpChannelIntegrationTest,WebSocketChannelIntegrationTest` | 0 | PASA | 10 + 9 tests previos |
| P05 PDF | `mvn -B -pl afirma-crypto-validation -am test -Dtest=PdfLatestRevisionSelectionTest -Dsurefire.failIfNoSpecifiedTests=false` | 0 | PASA | 2 tests; revisión máxima con campos permutados |
| P06 detector | `make security-material` | 0 | PASA | 14 mutaciones incl. `pem-bloque-positivo` y `pem-lectura-benigna` |

### Resumen de caracterizaciones abiertas (no bloquean este checkpoint documental)

| ID | Estado tras oleada |
|----|--------------------|
| P03-WS-V3 | FALLA de producto: WebSocket v3 sin versión negociada (ensayo de caracterización en verde) |
| P03-STATIC | FALLA de producto: `requestedProtocolVersion` estático (sin arreglo en esta oleada) |
| P03 fragmentos globales | FALLA de producto: `request`/`toSend` estáticos (caracterizado) |
| P02-INDEX | corregido |
| P05-REV0 | corregido (`selectLatestSignedRevisionName`) |
| P06-PEM | corregido (exige `-----BEGIN … PRIVATE KEY-----`) |

## 5b. Evidencia oleada H2 · Corrección de invariantes

Fecha de ejecución: 2026-12-08. Host: Omarchy / x86_64. **D1–D10 siguen abiertas** (ninguna PASA solo por H2).

### Tres invariantes del criterio H2 (§7 SDD)

| Invariante | Evidencia | Estado |
|------------|-----------|--------|
| Identidad (modelo + fila) | `SelectedCertificateIdentityTest` + `OmittedRowSelectionTest`; huella SHA-256 DER y alias de la fila visible; almacén derivado del prefijo del alias | **demostrado en modelo** — el camino de firma **no** recomprueba la huella con `stillAuthorized` antes de usar la clave (T02/T03 de punta a punta pendientes) |
| Dos sesiones sintéticas no mezclan fragmentos | `FragmentIsolationTest`: aislamiento por `idSession` vía `ChannelFragmentBuffers`; `discardSession` al cerrar/caducar | **demostrado** |
| PDF 2–3 firmantes / campos permutados → revisión máxima | `PdfMultiSignerRevisionTest` (1) + `PdfLatestRevisionSelectionTest` (helper) | **demostrado** (sin validador independiente ni PDF alterado) |

### Ensayos H2

| Ensayo | Comando | Código | Estado | Notas |
|--------|---------|--------|--------|-------|
| P03 aislamiento | `mvn -B -Denv=install -pl afirma-simple -Dtest=FragmentIsolationTest,ProtocolVersionRetentionTest -Dsurefire.failIfNoSpecifiedTests=false test` | 0 | PASA | 2 + 3 tests; fragmentos por sesión; WS v3 con `ProtocolVersion`; versión en `ThreadLocal` |
| P02 identidad | `mvn -B -pl afirma-core -Dtest=SelectedCertificateIdentityTest …` y `mvn -B -Denv=install -pl afirma-ui-core-jse-keystores -am -Dtest=OmittedRowSelectionTest …` | 0 | PASA | 4 + 1; huella+alias; fila omitida |
| P04 NSS/perfiles | `mvn -B -pl afirma-keystores-mozilla -am -Dtest=FirefoxProfilePathDiscoveryTest -Dsurefire.failIfNoSpecifiedTests=false test` | 0 | PASA | 3 tests; nativo/Snap/XDG; Snap real de lab **OMITIDO** |
| P05 multifirma | `mvn -B -pl afirma-crypto-validation -am -Dtest=PdfMultiSignerRevisionTest -Dsurefire.failIfNoSpecifiedTests=false test` | 0 | PASA | PDF sintético 2→3 firmantes `@example.invalid` |
| P06 detector | `make security-material` | 0 | PASA | 14 mutaciones |
| P06 inventario | ver [P06-DEPENDENCY-INVENTORY.md](P06-DEPENDENCY-INVENTORY.md) | — | documentado | SC 1.56 vía iText; **contener**; DSS Trivy schedule **FALLA** (D7 pendiente) |

### Hallazgos H1 actualizados tras H2

| ID | Estado tras H2 |
|----|----------------|
| P03-WS-V3 | **corregido** (manager propaga `ProtocolVersion` al ctor v3) |
| P03-STATIC | **corregido** (`ThreadLocal` + `clear` en `finally` de `launch`) |
| P03 fragmentos globales | **corregido** (`ChannelFragmentBuffers` por sesión) |
| P02 identidad/huella | **modelo corregido** (`SelectedCertificateIdentity` + almacén desde alias); uso de clave sin `stillAuthorized` |
| P04 descubrimiento | **iniciado** (fixtures + unificación de rutas; DNIe físico OMITIDO) |
| P05 PDF real | **corregido** (test con firmas sintéticas) |
| P06 SpongyCastle | inventariado; decisión contener; no PASA D7 |
| DSS imagen | FALLA externo Trivy en run `47823161380` → D7 pendiente |

### Declaración de hito H2

Los invariantes de fragmentos y revisión PDF quedan demostrados en laboratorio. El de identidad queda demostrado en **modelo y selector**, no en el uso efectivo de la clave. El candidato de publicación y las puertas D1–D10 **no** se cierran en esta oleada.

## 5c. Evidencia oleada H3 · Integración del producto

Fecha de ejecución: 2026-12-08. Host: Omarchy / x86_64 · Firefox 161 · Chromium 158 · `makepkg` disponible. **D1–D10 siguen abiertas**.

### Criterio H3 (SDD §7)

| Requisito | Evidencia | Estado |
|-----------|-----------|--------|
| Acta por flujo local + portal→cliente (lab) | Este §5c + [F7-ACCESIBILIDAD.md](../F7-ACCESIBILIDAD.md) H3; versiones anotadas | **demostrado en laboratorio** (no sede real) |
| Firma / devolución a sede sintética (T18 parcial) | `packaging/portal-prueba/index.html` + `scripts/p10-synthetic-sede-selftest.sh` + `make interop-selftest` | **demostrado** (registro invoke→return; cripto vía interop; cliente *instalado* OMITIDO) |
| Arch = PKGBUILD | `packaging/arch/PKGBUILD`; `makepkg -f` compiló `autofirma-alexendros 1.9.2-1` en lab | **anunciado**; celdas install siguen OMITIDO |
| Orca | Suite `make test-accessibility` → OMITIDO (sin pytest); sesión humana OMITIDO | D8 **no** PASA |
| Ninguna D1–D10 PASA solo por H3 | — | cumplido |

### Ensayos H3

| Ensayo | Comando | Código | Estado | Notas |
|--------|---------|--------|--------|-------|
| P07 búsqueda #566 | `mvn -B -Denv=install -pl afirma-ui-core-jse-keystores -am -Dtest=CertificateSearchFilterTest,OmittedRowSelectionTest -Dsurefire.failIfNoSpecifiedTests=false test` | 0 | PASA | 2+1 tests; filtro local |
| P07 resultado/origen/PIN | `mvn -B -Denv=install -pl afirma-simple -Dtest=DocumentSignOutcomeTest …` | 0 | PASA | 4 tests; local vs sede; cancelación sin éxito |
| P08 FlatLaf opt-in | `… -Dtest=LookAndFeelManagerThemeCommandTest` | 0 | PASA | opt-in off por defecto; sin flatlaf en CP → no aplica |
| P08 a11y suite | `make test-accessibility` | 0 | OMITIDO | pytest ausente en host |
| P09 cotejo JAR/DEB | `bash scripts/p09-cotejo-jar-deb.sh` | ≠0 si digests difieren | FALLA (digest) / path OK | digests distintos vs DEB histórico 1.9.1; la ruta interna `/usr/lib/Autofirma/autofirma.jar` se confirma, pero **no** es PASA de digest |
| P09 makepkg | `cd packaging/arch && makepkg -f` (tras copiar JAR) | 0 | PASA | paquete local; no AUR |
| P10 sede sintética | `bash scripts/p10-synthetic-sede-selftest.sh` | 0 | PASA | portal + `interop-selftest` |
| P10 cliente instalado | — | — | OMITIDO | no se instaló DEB/PKG en sistema para T18 estricto |
| P14 SAF | [P14-SAF-CATALOG.md](P14-SAF-CATALOG.md) + `DocumentSignOutcomeTest` | 0 | PASA | catálogo mínimo |
| DSS Trivy | run `47823161380` | failure | FALLA externo | D7 pendiente |

### Atribución P15 (oleada)

| Aporte | PR-origen CTT | Notas |
|--------|---------------|-------|
| Búsqueda selector | #566 | filtro local en `CertificateSearchFilter` / campo UI |
| FlatLaf piloto | #568 | `-Dautofirma.flatlaf=true`; no promovido |
| Empaquetado Arch | — | PKGBUILD comunitario Alexendros |

### Declaración de hito H3

Quedan demostrados en laboratorio: (1) recorrido de firma con búsqueda/revisión/resultado por documento, (2) sede sintética con invocación y **devolución** validada en registro + interop-selftest, (3) Arch anunciado como PKGBUILD. **No** se afirma aceptación por sede pública. **No** se cierran D1–D10 ni P11/publicación.

## 5d. Evidencia oleada H4 · Candidato congelado (P11)

Fecha: 2026-12-08. Dossier: [H4-CANDIDATE.md](H4-CANDIDATE.md). Artefactos locales: `dist/h4-candidate/` (gitignored). Comando: `bash scripts/h4-freeze-and-pregates.sh` → 0.

### Identidad del candidato

| Campo | Valor |
|-------|-------|
| Candidata | `1.9.2-sdd-h4` |
| Tag | `v1.9.2-sdd-h4` @ `9a70143d95544fc251094c846562a87b23abfd0a` |
| JAR SHA-256 (lab local) | `70d523ec6ff38571150ea905a4be05b333d563a953a794339f08159fa6e068e3` |
| DEB SHA-256 (lab local) | `d26c212c1091be6535cf2c68a38e72d858c940ff92c5454bad1f2a00fb600697` |
| PKG SHA-256 (lab local) | `cea70727123ea7c1fecbbb191f65d942cb182aefb0abb87321a6832eb8c298b9` |
| SBOM SHA-256 (lab local) | `516ab35189d1b1a343f21bf8c10ec0bd7a9bb7e1ac544bf901b3322ae63aa75f` |
| Draft remoto | tag empujado; Release [47969647910](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47969647910) — verificar `isDraft=true` al terminar |

### Matriz D1–D10 (historial H4 · supersedida por §5f)

Los digests `70d523ec…` / `d26c212c…` / `cea70727…` / `516ab351…` salieron de un freeze local sobre árbol sucio en `59e52bdc1`. **No** corresponden al tag h4.1 ni a `HEAD` `095ad55e8`. Historial; la matriz vigente está en §5f.

| Puerta | Estado H4 | Evidencia / motivo |
|--------|-----------|---------------------|
| D1 Identidad | OMITIDO | Tag h4 ≠ punta; draft pendiente |
| D2 Construcción | OMITIDO | Dual build lab sobre árbol sucio; sin draft |
| D3 Firma válida | OMITIDO | Lab H2/F2; no sobre activos de candidata |
| D4 Identidad/consentimiento | OMITIDO | Modelo/tests; sin huella en uso de clave |
| D5 Integración | OMITIDO | Handler OS omitido |
| D6 Paquetes | OMITIDO | Install/update/coexistencia omitidos |
| D7 Seguridad | FALLA | Trivy DSS `47823161380`; SC contener |
| D8 Accesibilidad | OMITIDO | Suite + Orca ausentes en H4 |
| D9 Operación | OMITIDO | T20 omitido |
| D10 Distribución | OMITIDO | Sin draft; promote prohibido |

### Draft remoto

Ejecutado tras sí del operador: `git push origin v1.9.2-sdd-h4`. Workflow Release en curso. Al completar: `gh release view v1.9.2-sdd-h4 --json isDraft` debe ser `true`.

### Decisión H4

**Retener / no promover.** Referencias: este §5d + [H4-CANDIDATE.md](H4-CANDIDATE.md). Cero promote (`T-REL-192-PUB` sigue pendiente). Cerrar D7/D8/D10 antes de candidata publicable.

Constancia: mantenedor Alexendros · 2026-12-08 · tag firmado; decisión documental de retener borrador.

## 5e. Evidencia oleada H4.1 · Remediación Release

| Campo | Valor |
|-------|-------|
| Run fallido | [47969647910](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47969647910) · `StrictSslChecksTest.permissiveAppliesOnlyToThatRequestAndWarns` |
| Fix lab | JDK 8 · `StrictSslChecksTest` PASA · `make validate` PASA |
| Tag h4.1 | `v1.9.2-sdd-h4.1` @ `44cb728c330821f4713439449c9476d55596de2e` (firmado SSH) |
| D1–D10 | ver matriz vigente §5f (sin «PASA (parcial)») |
| Decisión | **Retener / no promover** |

## 5f. Evidencia oleada H5 / H5.2 · Puertas bloqueantes y cierre

Fecha: 2026-12-08. Host: Omarchy / x86_64. Sin promote.

| Campo | Valor |
|-------|-------|
| Punta documentada | `095ad55e8866ff7967ab7f0deb4c7f82387bd71e` |
| Tag candidato | `v1.9.2-sdd-h4.1` @ `44cb728c3` (**4 commits detrás** de la punta) |
| Release h4.1 | [47973365054](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973365054) **cancelled** — timeout 90 min en `Build all release modules with tests`; `make validate` había pasado en ese run; **sin** GitHub Release / assets |
| Digests lab `70d523ec…` etc. | Freeze en árbol sucio `59e52bdc1` → **no** ligados a `095ad55e8` ni a h4.1 |
| Decisión | **Retener / no promover** |

### Matriz D1–D10 vigente (post honesty-pass · SDD §9)

Solo PASA / FALLA / OMITIDO / NO APLICA. OMITIDO deja la puerta aplicable pendiente. Un ensayo de laboratorio sobre un SHA distinto no acredita la candidata.

| Puerta | Estado | Evidencia / motivo |
|--------|--------|---------------------|
| D1 Identidad | **OMITIDO** | Tag h4.1 no apunta a la punta; sin draft CI; Maven `1.9.2` / legible `1_9_1` documentados |
| D2 Construcción | **OMITIDO** | Empaquetado Release no completó; dual build lab no es de este SHA ni de dos entornos limpios |
| D3 Firma válida | **OMITIDO** | Lab H2/F2 existe; no hay corpus sobre activos descargables de candidata ni validador independiente T09/T10 completo |
| D4 Identidad/consentimiento | **OMITIDO** | Modelo + fila omitida + cancelación en test; el uso de la clave no comprueba huella (`stillAuthorized` sin llamadores de producto) |
| D5 Integración | **OMITIDO** | Sede sintética + prefix; handler OS / cliente instalado / AutoScript v3–v4.1 omitidos |
| D6 Paquetes | **OMITIDO** | DEB+PKGBUILD de lab; T16 install/update/coexistencia/uninstall omitidos. AppImage/RPM/Flatpak **NO APLICA** al primer perfil |
| D7 Seguridad | **OMITIDO** | Imagen DSS Trivy **verde** en [47973488717](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/actions/runs/47973488717); SpongyCastle **CONTENER** abierto; `make security-material` fuera de `validate`/CI push |
| D8 Accesibilidad | **OMITIDO** | Suite de cadenas en fuentes puede pasar; Orca humano y piloto omitidos ([F7-ACCESIBILIDAD.md](../F7-ACCESIBILIDAD.md)) |
| D9 Operación | **OMITIDO** | Catálogo P14 + cancelación en test; T20 rendimiento omitido |
| D10 Distribución | **OMITIDO** | Release cancelado; sin bytes draft; T23 retirada no ensayada; promote prohibido |

Constancia: honesty-pass alinea el vocabulario con el SDD. H5.2 cierra el tablero con **retener**. Nuevo candidato Release solo tras sí explícito.
