# ---- Build Stage ----
FROM gradle:8.10.2-jdk21 AS builder
WORKDIR /home/gradle/src

COPY --chown=gradle:gradle . .


RUN sed -i 's/\r$//' ./gradlew && chmod +x ./gradlew


RUN if [ -f gradle.properties ]; then sed -i '/^org\.gradle\.java\.home/d' gradle.properties; fi

RUN if [ -f goal-tracking-service/gradle.properties ]; then sed -i '/^org\.gradle\.java\.home/d' goal-tracking-service/gradle.properties; fi


RUN ./gradlew :goal-tracking-service:clean :goal-tracking-service:bootJar \
    -Dorg.gradle.java.home=/opt/java/openjdk \
    --no-daemon --stacktrace --info

# ---- Run Stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /home/gradle/src/goal-tracking-service/build/libs/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]

