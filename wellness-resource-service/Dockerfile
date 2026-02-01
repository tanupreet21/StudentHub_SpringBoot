# ------
# Build Stage
# ------
FROM gradle:8-jdk21 AS builder

COPY --chown=gradle:gradle . /home/gradle/src

WORKDIR /home/gradle/src

RUN chmod +x ./gradlew

RUN ./gradlew build -x test

# ------
# Package Stage
# ------
FROM eclipse-temurin:21-jdk

RUN mkdir /app

COPY --from=builder /home/gradle/src/build/libs/*.jar /app/wellness-resource-service.jar

ENV POSTGRES_USER=admin \
    POSTGRES_PWD=password

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "/app/wellness-resource-service.jar"]
