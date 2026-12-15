FROM gradle:9.5.1-jdk21 AS build

WORKDIR /app

COPY . .

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ./gradlew clean installDist --no-daemon

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/install/backend/ ./

EXPOSE 8080

CMD ["./bin/backend"]
