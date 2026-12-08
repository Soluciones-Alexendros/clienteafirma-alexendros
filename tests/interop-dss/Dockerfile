# syntax=docker/dockerfile:1
# Validador propio de firmas sobre EU DSS (OT Fase 2 · T3b · A4).
# Bases fijadas por digest; usuario no root; el contenedor corre con --read-only + --tmpfs /tmp.

# ---- build ----
FROM maven:3.9.9-eclipse-temurin-17@sha256:f58d59b6273e785ac0a4477f6e9b5ba1d7731c75b906c0f7b34076f1851318cc AS build

WORKDIR /src
COPY pom.xml ./
# Capa de dependencias separada para aprovechar la cache del builder.
RUN mvn -B -q -DskipTests dependency:go-offline || true
COPY src ./src
RUN mvn -B -q -DskipTests package && \
    cp target/interop-dss-validator.jar /src/app.jar

# ---- runtime ----
# linux/amd64. La base anterior (sha256:5c658c46…) traía libfontenc 1.1.9-r0 (CVE-2026-109908).
FROM eclipse-temurin:17-jre-alpine@sha256:0e5c2d4d99462c0f26e29af1c22e20ff766934fceac545ffe65d1a73dd0d723c

LABEL org.opencontainers.image.title="interop-dss-validator" \
      org.opencontainers.image.description="Validador de firmas con EU DSS para el gate de interoperabilidad (clienteafirma-alexendros)" \
      org.opencontainers.image.source="https://github.com/Soluciones-Alexendros/clienteafirma-alexendros" \
      org.opencontainers.image.licenses="GPL-2.0-or-later"

# Usuario sin privilegios. Se suben los paquetes con corrección publicada:
# libfontenc >= 1.1.10-r0 (CVE-2026-109908), openssl 3.5.9-r2 (CVE-2026-124709),
# busybox >= 1.37.0-r32 (CVE-2026-140044: busybox / busybox-binsh / ssl_client).
RUN set -eu \
 && apk add --no-cache --upgrade \
      libfontenc libcrypto3 libssl3 openssl \
      busybox busybox-binsh ssl_client \
 && fontenc="$(apk info -e -v libfontenc | sed 's/^libfontenc-//')" \
 && case "$fontenc" in \
      1.1.[0-9]|1.1.[0-9]-*) echo "libfontenc ${fontenc} sigue por debajo de 1.1.10" >&2; exit 1 ;; \
    esac \
 && ssl="$(apk info -e -v libssl3 | sed 's/^libssl3-//')" \
 && case "$ssl" in \
      3.5.9-r0|3.5.9-r1) echo "libssl3 ${ssl} sigue por debajo de 3.5.9-r2" >&2; exit 1 ;; \
    esac \
 && bb="$(apk info -e -v busybox | sed 's/^busybox-//')" \
 && if [ "$(apk version -t "$bb" "1.37.0-r32")" = "<" ]; then \
      echo "busybox ${bb} sigue por debajo de 1.37.0-r32" >&2; exit 1; \
    fi \
 && addgroup -S -g 10001 app && adduser -S -u 10001 -G app -H -s /sbin/nologin app

WORKDIR /app
COPY --from=build --chown=10001:10001 /src/app.jar /app/app.jar

USER 10001:10001
EXPOSE 8080

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Djava.io.tmpdir=/tmp -Dfile.encoding=UTF-8"

# El contenedor se espera con sistema de ficheros de solo lectura: /tmp es tmpfs.
HEALTHCHECK --interval=10s --timeout=3s --start-period=10s --retries=6 \
    CMD wget -q -O- http://127.0.0.1:8080/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
