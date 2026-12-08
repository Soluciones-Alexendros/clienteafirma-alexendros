# P14 · Catálogo mínimo SAF / recuperación (H3)

**Fecha:** 2026-12-08  
**Alcance:** 3–5 códigos accionables del recorrido P07/P10; sin corpus de rendimiento ni retirada de candidata.

| Código / condición | Qué ve la ciudadana | Acción sugerida | Ensayo H3 |
|--------------------|---------------------|-----------------|-----------|
| Cancelación PIN / `AOCancelledOperationException` | Operación cancelada | Volver a firmar; no hay salida de éxito | `DocumentSignOutcomeTest.pinCancelProducesEmptySuccessList` → PASA |
| Alias/huella no coinciden tras revisión | Nueva revisión exigida | Reseleccionar certificado | `ExplicitCertificateReview.stillAuthorized` → PASA |
| Operación local sin reentrega | No reenvío automático | Repetir firma local | `SigningOperationOrigin.LOCAL.allowsRedeelivery() == false` |
| Solicitud sede sin devolución | Portal muestra FALLA de registro | Pulsar «Registrar devolución» / reintentar protocolo | sede sintética `validateBtn` |
| DSS / validador ausente | Informe OMITIDO/FALLA | Usar `make interop-selftest` o DSS local | D7 pendiente (Trivy schedule) |

## Ensayo de cancelación (cero éxitos)

```bash
mvn -B -Denv=install -pl afirma-simple -Dtest=DocumentSignOutcomeTest -Dsurefire.failIfNoSpecifiedTests=false test
```

Esperado: `successCount() == 0` tras cancelación PIN simulada.
