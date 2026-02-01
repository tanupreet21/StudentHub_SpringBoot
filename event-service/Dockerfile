# ------
# Build Stage
# ------
FROM gradle:8.10.2-jdk21 AS builder

WORKDIR /home/gradle/src

COPY --chown=gradle:gradle . /home/gradle/src


RUN ./gradlew :event-service:clean :event-service:bootJar -x test

# ------
# Package Stage
# ------

FROM eclipse-temurin:21-jre
WORKDIR /app


COPY --from=builder /home/gradle/src/event-service/build/libs/*.jar app.jar


EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]