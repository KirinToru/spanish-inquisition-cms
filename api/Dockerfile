# Stage 1: Build the Spring Boot fat JAR using Gradle wrapper
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /workspace

# Copy build definitions first to maximize Docker layer cache reuse
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY config config
COPY sic-common/build.gradle sic-common/
COPY sic-auth/build.gradle sic-auth/
COPY sic-core/build.gradle sic-core/
COPY sic-app/build.gradle sic-app/

RUN chmod +x gradlew && ./gradlew :sic-app:dependencies --no-daemon

# Copy module sources and package executable Spring Boot JAR
COPY sic-common/src sic-common/src
COPY sic-auth/src sic-auth/src
COPY sic-core/src sic-core/src
COPY sic-app/src sic-app/src

RUN ./gradlew :sic-app:bootJar -x test --no-daemon \
    && FAT_JAR="$(ls sic-app/build/libs/*.jar | grep -v -- '-plain.jar' | head -n 1)" \
    && cp "$FAT_JAR" /workspace/app.jar

# Stage 2: Minimal non-root JRE runtime image
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY --from=builder --chown=appuser:appgroup /workspace/app.jar /app/app.jar

USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
    CMD wget -q -O /dev/null http://localhost:8080/ping || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
