FROM docker.io/maven:3.9.11-amazoncorretto-21-alpine AS base

FROM base AS builder
COPY ./src ./src
COPY ./pom.xml ./pom.xml
RUN mvn clean package -DskipTests -Dspring.profiles.active=production

FROM base AS runner

RUN addgroup --system --gid 1005 zabix \
    && adduser --system --uid 1005 zabix

COPY --from=builder --chmod=500 --chown=1005:1005 target/*.jar app.jar

USER 1005:1005
ARG ZABIX_CARD_SERVICE_PORT=8443
ENV PORT=$ZABIX_CARD_SERVICE_PORT

ENTRYPOINT ["java", "-jar", "/app.jar", "--spring.profiles.active=production"]