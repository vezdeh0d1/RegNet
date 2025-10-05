# --- build ---
FROM gradle:8.12.1-jdk21 AS build
WORKDIR /app
USER root

RUN apt-get update \
 && apt-get install -y --no-install-recommends ca-certificates ca-certificates-java \
 && update-ca-certificates \
 && rm -rf /var/lib/apt/lists/*

COPY . .

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ls -la gradlew && head -n1 gradlew && ./gradlew -v

RUN ./gradlew --no-daemon clean bootJar

# --- runtime ---
FROM openjdk:21-slim
WORKDIR /
RUN apt-get update \
 && apt-get install -y --no-install-recommends ca-certificates ca-certificates-java \
 && update-ca-certificates \
 && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/build/libs/*.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java","--add-opens=java.base/java.time=ALL-UNNAMED","-jar","/app.jar"]
