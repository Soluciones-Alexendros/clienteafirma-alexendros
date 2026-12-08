# F7 — Accesibilidad (EN 301 549 / WCAG)

**Referencia escritorio:** EN 301 549 (no WCAG como estándar primario de Swing).
**Referencia HTML de invocación:** WCAG 2.2 AA.

## Localización de mensajes (flujos de firma)

Ya presentes en upstream 1.9.1 (`simpleafirmamessages_*`):

| Locale | Fichero |
|--------|---------|
| ES | `simpleafirmamessages_es_ES.properties` |
| CA | `simpleafirmamessages_ca_ES.properties` |
| EU | `simpleafirmamessages_eu_ES.properties` |
| GL | `simpleafirmamessages_gl_ES.properties` |
| VA | `simpleafirmamessages_va_ES.properties` |
| EN | `simpleafirmamessages_en_US.properties` |

Preparados para Weblate: copiar este directorio como componente; no se ha montado instancia Weblate en este ciclo.

## Auditoría de los tres flujos (checklist)

| Flujo | Teclado | Lector (Orca/NVDA) | Estado 2026-09-24 |
|-------|---------|--------------------|-------------------|
| 1. Elegir certificado | Pendiente sesión GUI | Pendiente | Código: `AccessibleName/Description` en `JList` + nombre en botón abrir almacén |
| 2. Introducir PIN | Pendiente | Pendiente | Código: `AccessibleName` en `JPasswordField` + descripción del panel (`JSEUIManager`) |
| 3. Confirmar firma | Pendiente | Pendiente | Código: nombre/descripción en diálogo y checkbox «no volver a mostrar» |

### Checklist Orca imprimible (sesión física)

1. Arrancar Orca + Autofirma con el JAR del fork (`a11y/signing-flows` o release).
2. Flujo certificado: Tab entra en la lista; Orca anuncia «Lista de certificados»; flechas cambian ítem; Enter selecciona.
3. Flujo PIN: foco en campo; anuncio del texto de prompt; Tab a Aceptar/Cancelar.
4. Flujo confirmar: anuncio del título; checkbox anunciado; Aceptar/Cancelar alcanzables.
5. Registrar fallos en la issue [#180](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/180); no bloquear build.

### Hoja de la sesión (#180)

La sesión se hace con el JAR de `master`, no con la rama `a11y/signing-flows`.

```bash
mvn -B -Denv=install -pl afirma-simple -am package -DskipTests
java -jar afirma-simple/target/autofirma.jar
```

| Campo | Valor |
|---|---|
| Fecha | |
| Quién | |
| Certificado: Orca anuncia la lista y las flechas cambian de ítem | |
| PIN: Orca anuncia el campo y se llega a Aceptar y Cancelar | |
| Confirmar: Orca anuncia el título, la casilla y los botones | |
| Fallos | |

La issue sigue abierta hasta que esa tabla tenga fecha, persona y resultado.

## Criterio de salida F7 (este ciclo)

- [x] Informe con fallos/pendientes fechados
- [x] Locales ES/CA/EU/GL/VA/EN documentados
- [x] Página de invocación mínima con base WCAG
- [ ] Correcciones de teclado/lector en los 3 flujos — **aplazadas a sesión GUI** (no bloquean build)

Cuando se complete la sesión Orca, actualizar esta tabla y abrir issues/PRs (F10).

## H3 · Acta Orca y piloto FlatLaf (P08)

**Fecha de plantilla:** 2026-12-08  
**Atribución FlatLaf:** CTT [#568](https://github.com/ctt-gob-es/clienteafirma/pull/568) (piloto; no promovido).  
**Default LaF:** sistema / Nimbus vía `LookAndFeelManager` (sin FlatLaf).

### Piloto FlatLaf (opt-in)

```bash
# Requiere flatlaf en el classpath (no es dependencia Maven obligatoria en H3):
java -Dautofirma.flatlaf=true -cp "autofirma.jar:flatlaf-3.x.jar" es.gob.afirma.standalone.SimpleAfirma
```

| Criterio | Estado H3 |
|----------|-----------|
| Opt-in `-Dautofirma.flatlaf=true` | Implementado (reflexión `FlatLightLaf`) |
| Tema por defecto = sistema/Nimbus | Conservado |
| Comparación documentada antes de promover | Pendiente piloto de 5 personas |

### UIDefaults del recorrido (P08)

Claves centralizadas en `LookAndFeelManager.applySigningUiDefaults()`:

- `autofirma.signing.focusColor`
- `autofirma.signing.panelBackground`
- `autofirma.signing.secondaryBackground`

### Suite automatizable

```bash
make test-accessibility
```

| Ensayo | Resultado esperado en H3 |
|--------|--------------------------|
| `make test-accessibility` | PASA si pytest/suite disponible; si faltan tools → OMITIDO inequívoco |
| Sesión humana Orca (3 flujos) | **OMITIDO** hasta rellenar la hoja #180 (D8 no PASA solo por H3) |

### Evidencia H5 (suite automatizable · 2026-12-08)

| Campo | Valor |
|-------|-------|
| Host | Omarchy / x86_64 |
| Comando | `make test-accessibility` |
| Entorno | Python 3.15.2 · pytest 9.2.0 |
| Resultado | **PASA** (3/3: certificado, PIN, diálogo confirmación) |
| Orca humano | **OMITIDO** (sin sesión en H5; no acredita D8 completo) |

### Acta de sesión humana (rellenar)

| Campo | Valor |
|-------|-------|
| Fecha | OMITIDO (sin operador en oleada H5) |
| Quién | — |
| Plataforma | Omarchy / x86_64 |
| Flujo local + portal | — |
| Resultado | OMITIDO — no acredita D8 humano |
