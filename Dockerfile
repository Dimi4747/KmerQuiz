FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY config config
COPY src src

RUN chmod +x ./mvnw && ./mvnw --batch-mode clean verify

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 kmerquiz \
    && useradd --system --uid 10001 --gid kmerquiz --no-create-home \
        --shell /usr/sbin/nologin kmerquiz \
    && mkdir -p /app/logs \
    && chown -R kmerquiz:kmerquiz /app

COPY --from=build --chown=kmerquiz:kmerquiz /app/target/kmerquiz-*.jar /app/app.jar

ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS=""

EXPOSE 8009

USER kmerquiz

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl --fail --silent http://127.0.0.1:8009/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE -jar /app/app.jar"]
