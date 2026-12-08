#!/bin/sh
# Launcher PKGBUILD (P09) — mismo contrato que el DEB F6.
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
  JAVA_BIN=java
fi
exec "$JAVA_BIN" -Djdk.tls.maxHandshakeMessageSize=65536 -jar /usr/lib/Autofirma/autofirma.jar "$@"
