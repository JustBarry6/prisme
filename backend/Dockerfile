# Build stage: compile and extract the Spring Boot layers
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests -Dspotless.check.skip=true \
    && java -Djarmode=tools -jar target/*.jar extract --layers --launcher --destination extracted

# Runtime stage: JRE only, non-root user, layers ordered from least to most frequently changing
FROM eclipse-temurin:21-jre-alpine
# Fixed numeric ids, so the container never runs as root
ARG APP_UID=10001
RUN addgroup -S -g ${APP_UID} app && adduser -S -u ${APP_UID} -G app app \
    && mkdir -p /data/documents && chown app:app /data/documents
WORKDIR /app
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./
USER ${APP_UID}
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
