# ---------- сборка приложения ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
# сначала только файлы сборки — для кеширования слоёв
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew
# затем исходники и сборка исполняемого jar
COPY src ./src
RUN ./gradlew bootJar --no-daemon

# ---------- запуск ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
