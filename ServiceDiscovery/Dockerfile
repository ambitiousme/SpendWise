# syntax=docker/dockerfile:1
# ---------------------------------------------------------------------------
# Generic multi-stage Dockerfile for Spring Boot microservices.
# Copy this into the root of EACH service repo (auth-service, notification-service,
# gateway-service, service-registry, expense-service) - no per-service edits needed
# as long as they're all standard Maven Spring Boot apps.
# ---------------------------------------------------------------------------

# ---- Build stage -----------------------------------------------------------
# Pin to a specific digest in real production use (not just a tag) for full
# reproducibility. Using eclipse-temurin (official, actively maintained) over
# the old openjdk images, which are deprecated/unmaintained.
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

# Copy pom.xml first and download dependencies separately from source copy.
# This lets Docker cache the (slow) dependency-resolution layer and only
# re-run it when pom.xml actually changes, not on every source edit.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage -----------------------------------------------------------
# JRE (not JDK) image - smaller attack surface, smaller image, no compiler needed.
FROM eclipse-temurin:17-jre-alpine AS runtime

# Run as a non-root, unprivileged user. Note: OpenShift ignores the USER directive
# by default and assigns a random high UID unless the SCC is relaxed - this is
# just defense-in-depth for other environments (plain Docker/EC2/other k8s).
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

WORKDIR /app

# Copy only the built jar from the build stage - keeps final image lean and
# excludes build tools, source, and Maven cache from the shipped image.
COPY --from=build --chown=spring:spring /build/target/*.jar app.jar

# Documents intended port; does not actually publish it (that's done at `docker run`
# / k8s Service level). Keep in sync with the Service manifest's targetPort.
EXPOSE 8761

# Sensible container-aware JVM defaults:
#  - UseContainerSupport: JVM respects cgroup memory/CPU limits instead of
#    reading host-level resources (important on shared k8s nodes)
#  - MaxRAMPercentage: cap heap as a % of container memory limit rather than
#    a fixed -Xmx, so this Dockerfile doesn't need per-service tuning
#  - JAVA_OPTS is externally overridable via env var without rebuilding the image
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# exec form + sh -c so JAVA_OPTS expands, and PID 1 is java (not a wrapper shell) -
# ensures SIGTERM from Kubernetes reaches the JVM directly for graceful shutdown.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]