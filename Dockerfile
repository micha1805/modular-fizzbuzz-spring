# syntax=docker/dockerfile:1

# JDK stage compiles with the Maven wrapper. The JRE stages only keep the
# exploded Spring Boot layers, so dependency jars stay cached when classes change.
FROM eclipse-temurin:21-jdk-alpine-3.22 AS build

WORKDIR /src

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -DskipTests dependency:go-offline

COPY src src
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine-3.22 AS extract

WORKDIR /builder
COPY --from=build /src/target/modular-fizzbuzz-spring-*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre-alpine-3.22 AS runtime

WORKDIR /application

RUN addgroup -S -g 1001 app \
    && adduser -S -u 1001 -G app -h /application -s /sbin/nologin app

# Least-changed layer first. A class-only change does not rewrite dependencies.
COPY --from=extract --link --chown=1001:1001 /builder/extracted/dependencies/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/spring-boot-loader/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/snapshot-dependencies/ ./
COPY --from=extract --link --chown=1001:1001 /builder/extracted/application/ ./

USER 1001:1001

# Hobby containers are small. MaxRAMPercentage follows the cgroup limit;
# Serial GC avoids the extra heap G1 reserves on a few hundred megabytes.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError -XX:MaxMetaspaceSize=128m -Djava.security.egd=file:/dev/urandom"

# The process listens on $PORT (8080 when unset). Railway injects PORT.
EXPOSE 8080

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
