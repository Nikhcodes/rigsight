# ── Build stage ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

# Download dependencies first (layer-cached separately from source)
RUN apk add --no-cache maven && \
    mvn dependency:go-offline -q

# Build – skip tests (run them in CI, not at image build time)
RUN mvn package -DskipTests -q

# ── Runtime stage ─────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Non-root user for security
RUN addgroup -S rigsight && adduser -S rigsight -G rigsight
USER rigsight

COPY --from=build /workspace/target/rigsight-*.jar app.jar

EXPOSE 8080

# JVM tuning for containers:
#   -XX:+UseContainerSupport  – respects cgroup CPU/memory limits
#   -XX:MaxRAMPercentage=75   – leaves headroom for OS + off-heap
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
