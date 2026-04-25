# --- Build stage ---------------------------------------------------------
FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace

# Copy build scripts first to leverage Docker layer caching for deps.
COPY settings.gradle build.gradle gradle.properties ./
RUN gradle --no-daemon dependencies > /dev/null 2>&1 || true

# Copy sources and build the executable jar.
COPY src ./src
RUN gradle --no-daemon clean bootJar -x test

# --- Runtime stage -------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app \
 && mkdir -p /var/app/uploads \
 && chown -R app:app /var/app
USER app

COPY --from=build /workspace/build/libs/app.jar /app/app.jar

EXPOSE 8080
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
