# Manifiesto de corte — primer lote SDD

**Fecha de cálculo:** 2026-12-08  
**Contrato:** [docs/SDD.md](../SDD.md)  
**Candidato:** `pendiente` (sin tag nuevo en esta oleada)

Ninguna puerta D1–D10 obtiene PASA por este manifiesto. Los estados «Hecho» de F0–F10 son históricos y no sustituyen evidencia de candidata.

## 1. Referencias recalculadas en esta sesión

| Referencia | Valor observado | Comando / fuente |
|------------|-----------------|------------------|
| `HEAD` | `d5b68ec6841c2c6d2c1945dd677a9cbf641d0097` | `git rev-parse HEAD` |
| Corte de auditoría del SDD | `93aa30a5c695ab26216a129bfccfd62f37256350` | citado en SDD §2 |
| Relación HEAD ↔ corte | `93aa30a` es antepasado de `HEAD`; `1` commit posterior (`d5b68ec68 docs: alinear programa…`) | `git merge-base --is-ancestor` + `git rev-list --count` |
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

Formato Arch: **por seleccionar** (P01/P09). Perfil anunciado: Debian/Ubuntu x86-64 + DEB; Arch x86-64 + formato pendiente.

| Sistema | Arquitectura | Formato | Navegador | JDK runtime | Flujo | Estado |
|---------|--------------|---------|-----------|-------------|-------|--------|
| Debian/Ubuntu | x86-64 | DEB | Firefox | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Debian/Ubuntu | x86-64 | DEB | Chromium | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Debian/Ubuntu | x86-64 | DEB | Firefox | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO |
| Debian/Ubuntu | x86-64 | DEB | Chromium | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO |
| Arch | x86-64 | por seleccionar | Firefox | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Arch | x86-64 | por seleccionar | Chromium | 21 (propuesto) / 8 build | Escritorio local | OMITIDO |
| Arch | x86-64 | por seleccionar | Firefox | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO |
| Arch | x86-64 | por seleccionar | Chromium | 21 (propuesto) / 8 build | Portal → cliente | OMITIDO |

Fuera de lo anunciado en esta candidata: ARM64, macOS, Windows, RPM, Flatpak, AppImage, Edge, DNIe, PKCS#11, servicios remotos.

## 4. Hallazgos de caracterización (esta oleada)

| ID | Hallazgo | Estado |
|----|----------|--------|
| P03-WS-V3 | `AfirmaWebSocketServerManager` construye el WebSocket v3 con `new AfirmaWebSocketServer(port, sessionId)` sin propagar `ProtocolVersion` negociada | FALLA (caracterización; arreglo diferido) |
| P03-STATIC | `ProtocolInvocationLauncher.requestedProtocolVersion` es campo estático compartido | FALLA (caracterización; estado por sesión lógica diferido) |
| P02-INDEX | `CertificateSelectionPanel.getSelectedCertificateAlias` indexaba `certificateBeans` con el índice de la lista visible tras omitir filas | corregido en esta oleada (ver §5) |
| P05-REV0 | `ValidatePdfSignature` usaba `signNames.get(0)` como revisión firmada más reciente | corregido o preservado según test (ver §5) |
| P06-PEM | Detector trataba menciones de encabezado PEM en código de lectura como secreto | corregido en esta oleada (ver §5) |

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
| Identidad revisada = firmante de salida (T02 parcial + T03 mínimo) | `SelectedCertificateIdentityTest` (4) + `OmittedRowSelectionTest` (1); modelo huella SHA-256 DER + almacén hasta autorización | **demostrado** |
| Dos sesiones sintéticas no mezclan fragmentos | `FragmentIsolationTest` (2): regresión de aislamiento por `idSession` vía `ChannelFragmentBuffers` | **demostrado** |
| PDF 2–3 firmantes / campos permutados → revisión máxima | `PdfMultiSignerRevisionTest` (1) firma real sintética + `PdfLatestRevisionSelectionTest` (helper) | **demostrado** |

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
| P02 identidad/huella | **corregido** (`SelectedCertificateIdentity`) |
| P04 descubrimiento | **iniciado** (fixtures + unificación de rutas; DNIe físico OMITIDO) |
| P05 PDF real | **corregido** (test con firmas sintéticas) |
| P06 SpongyCastle | inventariado; decisión contener; no PASA D7 |
| DSS imagen | FALLA externo Trivy en run `47823161380` → D7 pendiente |

### Declaración de hito H2

Los **tres invariantes** de [SDD.md](../SDD.md) §7 / plan H2 quedan **demostrados** con los ensayos de la tabla anterior. El candidato de publicación y las puertas D1–D10 **no** se cierran en esta oleada.
