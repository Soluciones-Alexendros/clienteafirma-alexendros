# Empaquetado Linux (F6)

- Staging DEB: `stage-deb/`
- Artefacto DEB: `autofirma-2026_1.9.2_all.deb` (si hay dpkg-deb)
- Artefacto RPM: `autofirma-2026-1.9.2-1.noarch.rpm` (si hay rpmbuild). El spec de `afirma-simple-installer` no se usa: pide icono, JAR del configurador y sources.tar.gz.
- Protocolo: `MimeType=x-scheme-handler/afirma`
- Portal de prueba: `packaging/portal-prueba/index.html`
- DNIe: `scripts/dnie-hardware-check.sh` (requiere tarjeta + OpenSC / jmulticard)
