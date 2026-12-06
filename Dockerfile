# syntax=docker/dockerfile:1

# Runtime image only. The boot jar is built once, outside this file:
#   ./mvnw -B package && docker build -t modular-fizzbuzz-spring .
# CI downloads the jar the Package job uploaded and passes its SHA-256 as JAR_SHA256.
FROM eclipse-temurin:21-jre-alpine-3.22 AS extract

WORKDIR /builder

ARG JAR_SHA256=

COPY target/modular-fizzbuzz-spring-*.jar application.jar

RUN set -eu; \
    actual="$(sha256sum application.jar | awk '{print $1}')"; \
    echo "boot jar sha256 ${actual}"; \
    if [ -n "${JAR_SHA256}" ] && [ "${actual}" != "${JAR_SHA256}" ]; then \
      echo "boot jar checksum does not match JAR_SHA256"; \
      echo "expected ${JAR_SHA256}"; \
      echo "actual   ${actual}"; \
      exit 1; \
    fi; \
    java -Djarmode=tools -jar application.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre-alpine-3.22 AS runtime

WORKDIR /application

RUN addgroup -S -g 1001 app \
    && adduser -S -u 1001 -G app -h /application -s /sbin/nologin app

# Least-changed layer first. A class-only change does not rewrite dependencies.
COPY --from=extract --link --chown=1001:1001 /builder/extracted/dependencies/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/spring-boot-loader/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/snapshot-dependencies/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/application/ ./

# Record the packaged jar's checksum. Unset for a plain local build.
ARG JAR_SHA256=unspecified
LABEL com.github.micha1805.artifact.sha256="${JAR_SHA256}"

USER 1001:1001

# Hobby containers are small. MaxRAMPercentage follows the cgroup limit;
# Serial GC avoids the extra heap G1 reserves on a few hundred megabytes.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError -XX:MaxMetaspaceSize=128m -Djava.security.egd=file:/dev/urandom"

# The process listens on $PORT (8080 when unset). Railway injects PORT.
EXPOSE 8080

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
