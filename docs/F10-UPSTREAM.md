# F10 — Reintegración upstream

### Propósito de este documento

- **Objetivos:** Seguir qué mejoras del fork se ofrecen (o se preparan) al repositorio oficial del CTT.
- **Estructura:** Política → tabla viva → criterio de salida.
- **Contenido a integrar según contexto:** El merge del Estado **no** es criterio de cierre de fase.

## Política

Cada mejora **genérica** de F4–F8 se ofrece como PR a [ctt-gob-es/clienteafirma](https://github.com/ctt-gob-es/clienteafirma) (u otros repos CTT afectados).

**Canónico comunitario:** [Soluciones-Alexendros/clienteafirma-alexendros](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros).

## Tabla viva

| ID | Cambio | Destino | Estado | Notas |
|----|--------|---------|--------|-------|
| AF2026-0 | Manifiesto / programa corregido (docs) | Monorepo comunitario | Hecho | Antes en meta Autofirma-2026; absorbido |
| AF2026-1 | Inventario F4 (SpongyCastle / iText / TLS dummy) | clienteafirma CTT | **Cerrado** — [#572](https://github.com/ctt-gob-es/clienteafirma/issues/572) cerrada como hecha el 2026-09-30 | BC ya en el fork; PR CTT #573 cerrada sin merge |
| AF2026-2 | Vectores F2 + script CI | Monorepo comunitario | **Hecho** | Ofrecer a CTT cuando proceda |
| AF2026-3 | Endurecimiento SSL por preferencia | Fork + posible CTT | Hecho el defecto; falta la casilla | En el fork vale verdadero por defecto ([#92](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/92)). La casilla es [#181](https://github.com/Soluciones-Alexendros/clienteafirma-alexendros/issues/181) |
| AF2026-4 | Parches PAdES → openpdf-afirma | ctt-gob-es/openpdf-afirma | Coordinar | No duplicar fork |
| AF2026-5 | Accesibilidad EN 301 549 (3 flujos) | Fork + posible CTT | En integración | Nombres accesibles; Orca pendiente |
| AF2026-6 | Integr@ iText 2.2 HTTP blocker | ctt-gob-es/integra | **Candidato a issue** | Sustituir repo HTTP / coordenada iText |
| AF2026-7 | SecureXmlBuilder en sinks XXE (hash/OOXML/triphase) | Fork | **Hecho** — [#4](https://github.com/Alexendros/clienteafirma/pull/4) @ `fee3debe1` | Sin PR a CTT en esta tanda; SEC-007/008 |
| AF2026-8 | Borrador «Plan/clienteafirma fase2» | ctt-gob-es/clienteafirma | **Abierto, no fusionar** — [#590](https://github.com/ctt-gob-es/clienteafirma/pull/590) | Draft sin cuerpo; 122 commits / 460 ficheros desde el fork; punta `4d7d02d` (2026-11-08) desfasada de `master` comunitario `93aa30a`. Recomendación: mantener borrador y ofrecer PRs temáticos. Detalle: [informe-programa-2026-12-07.md](informe-programa-2026-12-07.md) §4 |

## Primer aporte

Issue en el CTT: https://github.com/ctt-gob-es/clienteafirma/issues/572 (cerrada como hecha el 2026-09-30; el PR #573 no se fusionó)  
Detalle técnico: `docs/F4-INVENTARIO-CRIPTO.md` y `docs/F9-INTEGRA-FIRE.md`.

## Criterio de salida

- [x] Tabla pública de seguimiento
- [x] Al menos un aporte **preparado** (issue AF2026-1 / AF2026-6)
- [x] Issue en el CTT, ya cerrada: https://github.com/ctt-gob-es/clienteafirma/issues/572

Actualizar esta tabla en cada fase.
