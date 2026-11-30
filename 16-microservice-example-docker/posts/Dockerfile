# Build stage: Maven auf glibc-Basis
# (protoc-Plugins des Builds sind glibc-Binaries und laufen nicht unter musl/Alpine)
FROM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests \
 && cp target/*.jar /app/app.jar
# maven baut in /app/target/, das JAR selbst ist plattformunabhängig

# JRE stage: jlink muss mit einem JDK für dieselbe libc laufen wie das Runtime-Image (musl)
FROM eclipse-temurin:21.0.13.1_2-jdk-alpine-3.24 AS jre
# minimale JRE nur mit den benötigten Modulen
# (Ausgangspunkt: jdeps --print-module-deps, ergänzt um Module, die Spring per Reflection lädt)
RUN jlink \
      --add-modules java.base,java.desktop,java.instrument,java.logging,java.management,java.naming,java.net.http,java.prefs,java.rmi,java.scripting,java.security.jgss,java.sql,java.transaction.xa,java.xml,jdk.crypto.ec,jdk.management,jdk.unsupported \
      --strip-debug --no-man-pages --no-header-files --compress=zip-6 \
      --output /jre

# Runtime stage: Alpine + eigene JRE, kein JDK, kein Maven
FROM alpine:3.24.4
RUN addgroup -S -g 1001 app \
 && adduser -S -D -H -u 1001 -G app -s /sbin/nologin app
COPY --from=jre /jre /opt/jre
# Dateien gehören root: Anwendung kann den Code lesen, aber nicht verändern
COPY --from=build /app/app.jar /app/app.jar
WORKDIR /app
USER 1001:1001
EXPOSE 8080
# wget stammt aus BusyBox (Alpine), keine zusätzlichen Pakete nötig
HEALTHCHECK --interval=10s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["/opt/jre/bin/java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
