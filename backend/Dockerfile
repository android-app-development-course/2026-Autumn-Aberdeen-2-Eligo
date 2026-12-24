FROM gradle:8.14-jdk17 AS build

WORKDIR /workspace

# First copy only build scripts to maximize dependency-cache reuse
COPY gradlew gradlew.bat gradle.properties settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle

# Resolve dependencies (Dockerfile 标准语法，兼容性更好)
RUN gradle dependencies --no-daemon --console=plain > /dev/null

COPY src ./src

# Build the boot jar
RUN gradle bootJar --no-daemon --console=plain -x test \
    && cp build/libs/*.jar /workspace/app.jar

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-jammy

# OCI labels
LABEL org.opencontainers.image.title="eligo-server" \
      org.opencontainers.image.description="Eligo backend API (Spring Boot)" \
      org.opencontainers.image.source="https://github.com/eligo/eligo-server"

# Run as a non-root user
RUN groupadd --system --gid 10001 eligo \
    && useradd --system --uid 10001 --gid eligo --home-dir /app eligo

WORKDIR /app

# Prepare the file-storage directory so the named volume inherits ownership
RUN mkdir -p /data/eligo-files \
    && chown -R eligo:eligo /data/eligo-files

COPY --from=build /workspace/app.jar ./app.jar

ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080

USER eligo

HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=10 \
    CMD curl -fsS http://localhost:8080/actuator/health/readiness || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
